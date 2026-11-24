package com.gov.service.open;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.TenantContext;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
public class OpenApiService {
    private final OpenApiClientMapper clientMapper;
    private final OpenApiLogMapper logMapper;
    private final WorkOrderMapper workOrderMapper;
    private final SysOrgMapper orgMapper;
    private final BizNoticeMapper noticeMapper;
    private final StringRedisTemplate redisTemplate;

    public OpenApiService(OpenApiClientMapper clientMapper, OpenApiLogMapper logMapper,
                          WorkOrderMapper workOrderMapper, SysOrgMapper orgMapper,
                          BizNoticeMapper noticeMapper, StringRedisTemplate redisTemplate) {
        this.clientMapper = clientMapper;
        this.logMapper = logMapper;
        this.workOrderMapper = workOrderMapper;
        this.orgMapper = orgMapper;
        this.noticeMapper = noticeMapper;
        this.redisTemplate = redisTemplate;
    }

    public OpenApiClient authenticate(HttpServletRequest request) {
        String appKey = request.getHeader("X-App-Key");
        String timestamp = request.getHeader("X-Timestamp");
        String sign = request.getHeader("X-Sign");
        if (!StringUtils.hasText(appKey) || !StringUtils.hasText(timestamp) || !StringUtils.hasText(sign)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "缺少开放接口鉴权头");
        }
        OpenApiClient client = clientMapper.selectByAppKeyIgnoreTenant(appKey);
        if (client == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "appKey 无效");
        }
        long ts;
        try {
            ts = Long.parseLong(timestamp);
        } catch (NumberFormatException e) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "时间戳无效");
        }
        if (Math.abs(System.currentTimeMillis() - ts) > 5 * 60 * 1000L) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "请求已过期");
        }
        String expected = hmac(client.getAppSecret(), appKey + timestamp);
        if (!expected.equalsIgnoreCase(sign)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "签名校验失败");
        }
        if (!ipAllowed(request.getRemoteAddr(), client.getIpWhitelist())) {
            throw new BizException(ErrorCode.FORBIDDEN, "来源 IP 不在白名单");
        }
        String limitKey = "gov:open:rate:" + appKey + ":" + (System.currentTimeMillis() / 60000);
        Long count = redisTemplate.opsForValue().increment(limitKey);
        redisTemplate.expire(limitKey, 2, TimeUnit.MINUTES);
        if (count != null && client.getRateLimit() != null && count > client.getRateLimit()) {
            throw new BizException(ErrorCode.FORBIDDEN, "调用超出限流阈值");
        }
        TenantContext.set(client.getTenantId());
        return client;
    }

    public Map<String, Object> execute(HttpServletRequest request, String action,
                                       java.util.function.Supplier<Object> supplier) {
        long start = System.currentTimeMillis();
        OpenApiClient client = null;
        int code = 0;
        try {
            client = authenticate(request);
            Object data = supplier.get();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("code", 0);
            result.put("data", data);
            return result;
        } catch (BizException e) {
            code = e.getCode();
            throw e;
        } finally {
            if (client != null) {
                OpenApiLog log = new OpenApiLog();
                log.setTenantId(client.getTenantId());
                log.setAppKey(client.getAppKey());
                log.setPath(request.getRequestURI());
                log.setMethod(request.getMethod());
                log.setResultCode(code);
                log.setIp(request.getRemoteAddr());
                log.setDurationMs(System.currentTimeMillis() - start);
                try {
                    logMapper.insert(log);
                } catch (Exception ignored) {
                    // 日志失败不影响接口返回
                }
            }
        }
    }

    public List<SysOrg> orgs() {
        return orgMapper.selectList(new LambdaQueryWrapper<SysOrg>().orderByAsc(SysOrg::getSort));
    }

    public PageResult<WorkOrder> workOrders(int page, int size, String status) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(WorkOrder::getStatus, status);
        }
        wrapper.orderByDesc(WorkOrder::getCreatedAt);
        Page<WorkOrder> result = workOrderMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public List<BizNotice> notices(int size) {
        return noticeMapper.selectList(new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "PUBLISHED")
                .orderByDesc(BizNotice::getPublishedAt)
                .last("limit " + Math.min(size, 100)));
    }

    private boolean ipAllowed(String ip, String whitelist) {
        if (!StringUtils.hasText(whitelist) || "*".equals(whitelist)) {
            return true;
        }
        for (String rule : whitelist.split(",")) {
            String item = rule.trim();
            if (item.equals(ip)) {
                return true;
            }
            if (item.endsWith("/16")) {
                String prefix = item.substring(0, item.indexOf('/'));
                int dot = prefix.lastIndexOf('.');
                if (dot > 0 && ip.startsWith(prefix.substring(0, dot + 1))) {
                    return true;
                }
            }
        }
        return false;
    }

    private String hmac(String secret, String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new BizException("签名计算失败");
        }
    }
}
