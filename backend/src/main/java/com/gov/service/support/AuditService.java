package com.gov.service.support;

import com.gov.service.config.TenantContext;
import com.gov.service.config.UserContext;
import com.gov.service.domain.SysAuditLog;
import com.gov.service.mapper.SysAuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {
    private final SysAuditLogMapper auditLogMapper;

    public AuditService(SysAuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    public void log(String module, String action, String target, String result, String detail) {
        try {
            SysAuditLog log = new SysAuditLog();
            log.setTenantId(TenantContext.getOrZero());
            log.setUserId(UserContext.getUserId());
            log.setUsername(UserContext.getUsername());
            log.setModule(module);
            log.setAction(action);
            log.setTarget(target);
            log.setResult(result == null ? "SUCCESS" : result);
            log.setDetail(detail);
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                log.setIp(request.getRemoteAddr());
            }
            auditLogMapper.insert(log);
        } catch (Exception ignored) {
            // 审计失败不影响业务
        }
    }

    public void success(String module, String action, String target) {
        log(module, action, target, "SUCCESS", null);
    }
}
