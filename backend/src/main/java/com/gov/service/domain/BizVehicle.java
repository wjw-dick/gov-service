package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_vehicle")
public class BizVehicle extends TenantEntity {
    private String plateNo;
    private String brandModel;
    private Integer seats;
    private String status;
    private Long driverId;
    private String driverName;
    private String location;
    private LocalDateTime statusLockAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
