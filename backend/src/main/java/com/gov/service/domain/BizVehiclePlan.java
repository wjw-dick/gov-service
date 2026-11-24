package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_vehicle_plan")
public class BizVehiclePlan extends TenantEntity {
    private Long applicationId;
    private Long vehicleId;
    private Long driverId;
    private LocalDateTime planStart;
    private LocalDateTime planEnd;
    private String status;
    private LocalDateTime createdAt;
}
