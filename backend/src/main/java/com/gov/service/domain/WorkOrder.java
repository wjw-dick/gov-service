package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.gov.service.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_order")
public class WorkOrder extends BaseEntity {
    private String workOrderNo;
    private String businessType;
    private String title;
    private String status;
    private String source;
    private String priority;
    private Long applicantId;
    private String applicantName;
    private String applicantPhone;
    private Long orgId;
    private Long areaId;
    private String areaName;
    private String address;
    private String description;
    private String images;
    private String repairType;
    private Long teamId;
    private Long assigneeId;
    private String assigneeName;
    private String extJson;
    private String suspendReason;
    private LocalDateTime suspendedAt;
    private LocalDateTime completedAt;
    private String completeResult;
    private BigDecimal workHours;
    private String cancelReason;
    private Integer evaluationScore;
    private String evaluationContent;
    private LocalDateTime evaluatedAt;
    @Version
    private Integer version;

    @TableField(exist = false)
    private String approveRemark;
}
