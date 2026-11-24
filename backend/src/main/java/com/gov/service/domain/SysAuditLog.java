package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_audit_log")
public class SysAuditLog extends TenantEntity {
    private Long userId;
    private String username;
    private String module;
    private String action;
    private String target;
    private String result;
    private String ip;
    private String detail;
    private LocalDateTime createdAt;
}
