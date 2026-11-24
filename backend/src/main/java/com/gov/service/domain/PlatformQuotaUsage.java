package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("platform_quota_usage")
public class PlatformQuotaUsage implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Integer seatUsed;
    private Integer orgUsed;
    private Long storageUsedMb;
    private Integer smsUsed;
    private Integer apiUsed;
    private java.time.LocalDate statDate;
    private LocalDateTime createdAt;
}
