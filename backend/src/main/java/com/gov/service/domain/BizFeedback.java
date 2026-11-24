package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_feedback")
public class BizFeedback extends TenantEntity {
    private String feedbackNo;
    private Long userId;
    private String userName;
    private String category;
    private String content;
    private String attachments;
    private String status;
    private String deptName;
    private String routeRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
