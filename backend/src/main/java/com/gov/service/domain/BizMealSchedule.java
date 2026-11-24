package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_meal_schedule")
public class BizMealSchedule extends TenantEntity {
    private Long canteenId;
    private LocalDate scheduleDate;
    private String mealType;
    private String scene;
    private Integer capacity;
    private Integer booked;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
