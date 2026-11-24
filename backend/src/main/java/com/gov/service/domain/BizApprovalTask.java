package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_approval_task")
public class BizApprovalTask extends TenantEntity {
    private Long instanceId;
    private String bizType;
    private Long bizId;
    private String title;
    private String applicantName;
    private Long approverId;
    private String approverName;
    private String status;
    private String remark;
    private LocalDateTime actedAt;
    private LocalDateTime createdAt;
}
