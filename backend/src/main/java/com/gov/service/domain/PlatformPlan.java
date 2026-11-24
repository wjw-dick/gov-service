package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("platform_plan")
public class PlatformPlan implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String planCode;
    private String planName;
    private BigDecimal pricePerSeat;
    private BigDecimal pricePerGb;
    private Integer periodMonths;
    private Integer seatLimit;
    private Integer orgLimit;
    private Integer storageQuotaGb;
    private Integer smsQuota;
    private Integer apiQuota;
    private Integer trialDays;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
