package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_dish")
public class BizDish extends TenantEntity {
    private Long canteenId;
    private Long categoryId;
    private String dishName;
    private String spec;
    private BigDecimal price;
    private String image;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
