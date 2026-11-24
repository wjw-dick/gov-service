package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_canteen_order")
public class BizCanteenOrder extends TenantEntity {
    private String orderNo;
    private Long scheduleId;
    private Long canteenId;
    private Long dishId;
    private String dishName;
    private Long userId;
    private String userName;
    private Integer quantity;
    private BigDecimal amount;
    private String status;
    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
