package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_vehicle_application")
public class BizVehicleApplication extends TenantEntity {
    private String applicationNo;
    private Long workOrderId;
    private Long userId;
    private String userName;
    private String deptName;
    private String startPoint;
    private String endPoint;
    private LocalDateTime startTime;
    private BigDecimal durationHours;
    private Integer passengerCount;
    private Integer crossDay;
    private String reason;
    private String passengers;
    private String status;
    private Long approverId;
    private String approveRemark;
    private LocalDateTime approvedAt;
    private Long vehicleId;
    private String vehiclePlate;
    private Long driverId;
    private String driverName;
    private LocalDateTime dispatchedAt;
    private LocalDateTime pickupAt;
    private LocalDateTime departAt;
    private LocalDateTime returnAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private Integer evaluationScore;
}
