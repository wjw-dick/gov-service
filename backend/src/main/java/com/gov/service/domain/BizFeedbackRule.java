package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_feedback_rule")
public class BizFeedbackRule extends TenantEntity {
    private String category;
    private String deptName;
    private LocalDateTime createdAt;
}
