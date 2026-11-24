package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_dish_category")
public class BizDishCategory extends TenantEntity {
    private Long canteenId;
    private String categoryName;
    private Integer sort;
    private Integer status;
    private LocalDateTime createdAt;
}
