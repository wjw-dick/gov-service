package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_household_application")
public class BizHouseholdApplication extends TenantEntity {
    private String applicationNo;
    private Long itemId;
    private String itemName;
    private Long userId;
    private String userName;
    private String content;
    private String attachments;
    private String status;
    private Long approverId;
    private String approverName;
    private String approveRemark;
    private LocalDateTime approvedAt;
    private Integer borrowFlag;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
