package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("platform_audit")
public class PlatformAudit implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long platformUserId;
    private String username;
    private String action;
    private Long targetTenantId;
    private String result;
    private String ip;
    private String detail;
    private LocalDateTime createdAt;
}
