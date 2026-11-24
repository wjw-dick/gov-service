package com.gov.service.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.config.TenantContext;
import com.gov.service.domain.BizNotice;
import com.gov.service.domain.BizNoticeRead;
import com.gov.service.domain.PlatformTenant;
import com.gov.service.mapper.BizNoticeMapper;
import com.gov.service.mapper.BizNoticeReadMapper;
import com.gov.service.mapper.PlatformTenantMapper;
import com.gov.service.support.AuditService;
import com.gov.service.support.CodeService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NoticeService {
    private final BizNoticeMapper noticeMapper;
    private final BizNoticeReadMapper readMapper;
    private final PlatformTenantMapper tenantMapper;
    private final CodeService codeService;
    private final AuditService auditService;

    public NoticeService(BizNoticeMapper noticeMapper, BizNoticeReadMapper readMapper,
                         PlatformTenantMapper tenantMapper,
                         CodeService codeService, AuditService auditService) {
        this.noticeMapper = noticeMapper;
        this.readMapper = readMapper;
        this.tenantMapper = tenantMapper;
        this.codeService = codeService;
        this.auditService = auditService;
    }

    public PageResult<BizNotice> page(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<BizNotice> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizNotice::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizNotice::getTitle, keyword).or().like(BizNotice::getNoticeNo, keyword));
        }
        wrapper.orderByDesc(BizNotice::getCreatedAt);
        Page<BizNotice> result = noticeMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public Long save(BizNotice notice) {
        if (!StringUtils.hasText(notice.getTitle())) {
            throw new BizException("公告标题不能为空");
        }
        LoginUser user = UserContext.get();
        notice.setCreatedByName(user == null ? null : user.getRealName());
        if (notice.getId() == null) {
            notice.setNoticeNo(codeService.next("GG"));
            notice.setStatus(resolveStatus(notice));
            if ("PUBLISHED".equals(notice.getStatus())) {
                notice.setPublishedAt(LocalDateTime.now());
                notice.setPublishAt(notice.getPublishAt() == null ? LocalDateTime.now() : notice.getPublishAt());
            }
            noticeMapper.insert(notice);
        } else {
            BizNotice db = noticeMapper.selectById(notice.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "公告不存在");
            }
            db.setTitle(notice.getTitle());
            db.setContent(notice.getContent());
            db.setAttachments(notice.getAttachments());
            db.setScope(notice.getScope());
            db.setPublishAt(notice.getPublishAt());
            db.setRevokeAt(notice.getRevokeAt());
            db.setStatus(resolveStatus(notice));
            if ("PUBLISHED".equals(db.getStatus()) && db.getPublishedAt() == null) {
                db.setPublishedAt(LocalDateTime.now());
            }
            noticeMapper.updateById(db);
        }
        auditService.success("通知公告", "保存公告", notice.getTitle());
        return notice.getId();
    }

    private String resolveStatus(BizNotice notice) {
        if (StringUtils.hasText(notice.getStatus())) {
            if (List.of("DRAFT", "SCHEDULED", "PUBLISHED", "REVOKED").contains(notice.getStatus())) {
                return notice.getStatus();
            }
        }
        if (notice.getPublishAt() != null && notice.getPublishAt().isAfter(LocalDateTime.now())) {
            return "SCHEDULED";
        }
        return "PUBLISHED";
    }

    public void publishNow(Long id) {
        BizNotice notice = require(id);
        notice.setStatus("PUBLISHED");
        notice.setPublishedAt(LocalDateTime.now());
        notice.setPublishAt(LocalDateTime.now());
        noticeMapper.updateById(notice);
        auditService.success("通知公告", "立即发布", notice.getTitle());
    }

    public void revokeNow(Long id) {
        BizNotice notice = require(id);
        notice.setStatus("REVOKED");
        notice.setRevokedAt(LocalDateTime.now());
        noticeMapper.updateById(notice);
        auditService.success("通知公告", "立即撤销", notice.getTitle());
    }

    public void delete(Long id) {
        BizNotice notice = require(id);
        if ("PUBLISHED".equals(notice.getStatus())) {
            throw new BizException("已发布公告请先撤销再删除");
        }
        noticeMapper.deleteById(id);
        auditService.success("通知公告", "删除公告", notice.getTitle());
    }

    public PageResult<BizNotice> appPage(int page, int size, String keyword) {
        LambdaQueryWrapper<BizNotice> wrapper = new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "PUBLISHED")
                .le(BizNotice::getPublishAt, LocalDateTime.now())
                .and(w -> w.isNull(BizNotice::getRevokeAt).or().gt(BizNotice::getRevokeAt, LocalDateTime.now()));
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizNotice::getTitle, keyword).or().like(BizNotice::getContent, keyword));
        }
        wrapper.orderByDesc(BizNotice::getPublishAt);
        Page<BizNotice> result = noticeMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public Map<String, Object> detail(Long id) {
        BizNotice notice = require(id);
        LoginUser user = UserContext.get();
        boolean read = false;
        if (user != null) {
            read = readMapper.selectCount(new LambdaQueryWrapper<BizNoticeRead>()
                    .eq(BizNoticeRead::getNoticeId, id)
                    .eq(BizNoticeRead::getUserId, user.getUserId())) > 0;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("notice", notice);
        result.put("read", read);
        return result;
    }

    public void markRead(Long id) {
        LoginUser user = UserContext.get();
        if (user == null) {
            return;
        }
        Long exists = readMapper.selectCount(new LambdaQueryWrapper<BizNoticeRead>()
                .eq(BizNoticeRead::getNoticeId, id)
                .eq(BizNoticeRead::getUserId, user.getUserId()));
        if (exists == 0) {
            BizNoticeRead read = new BizNoticeRead();
            read.setNoticeId(id);
            read.setUserId(user.getUserId());
            read.setReadAt(LocalDateTime.now());
            readMapper.insert(read);
        }
    }

    public long readCount(Long id) {
        return readMapper.selectCount(new LambdaQueryWrapper<BizNoticeRead>()
                .eq(BizNoticeRead::getNoticeId, id));
    }

    @Scheduled(cron = "0 * * * * ?")
    public void publishDue() {
        List<PlatformTenant> tenants = tenantMapper.selectList(new LambdaQueryWrapper<PlatformTenant>()
                .in(PlatformTenant::getStatus, List.of("ACTIVE", "TRIAL", "OVERDUE")));
        for (PlatformTenant tenant : tenants) {
            try {
                TenantContext.set(tenant.getId());
                processDue();
            } catch (Exception ignored) {
                // 单租户失败不影响其他租户
            } finally {
                TenantContext.clear();
            }
        }
    }

    private void processDue() {
        LocalDateTime now = LocalDateTime.now();
        List<BizNotice> due = noticeMapper.selectList(new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "SCHEDULED")
                .le(BizNotice::getPublishAt, now));
        for (BizNotice notice : due) {
            notice.setStatus("PUBLISHED");
            notice.setPublishedAt(now);
            noticeMapper.updateById(notice);
        }
        List<BizNotice> expire = noticeMapper.selectList(new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "PUBLISHED")
                .isNotNull(BizNotice::getRevokeAt)
                .le(BizNotice::getRevokeAt, now));
        for (BizNotice notice : expire) {
            notice.setStatus("REVOKED");
            notice.setRevokedAt(now);
            noticeMapper.updateById(notice);
        }
    }

    @Scheduled(cron = "0 */5 * * * ?")
    public void fallbackScan() {
        publishDue();
    }

    private BizNotice require(Long id) {
        BizNotice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        return notice;
    }
}
