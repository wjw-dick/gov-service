package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notify")
public class SysNotify extends TenantEntity {
    private Long userId;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private String channel;
    private Integer readFlag;
    private LocalDateTime createdAt;
}
