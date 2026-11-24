package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_canteen_evaluation")
public class BizCanteenEvaluation extends TenantEntity {
    private Long orderId;
    private Integer score;
    private String content;
    private LocalDateTime createdAt;
}
