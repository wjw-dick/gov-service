package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("platform_tenant")
public class PlatformTenant implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantCode;
    private String tenantName;
    private String industry;
    private String contactName;
    private String contactPhone;
    private Long planId;
    private String status;
    private LocalDateTime trialEndAt;
    private LocalDateTime expireAt;
    private Integer seatLimit;
    private Integer orgLimit;
    private Integer storageQuotaGb;
    private Integer smsQuota;
    private Integer apiQuota;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
