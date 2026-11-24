package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_repair_staff")
public class BizRepairStaff extends TenantEntity {
    private Long userId;
    private String userName;
    private Long teamId;
    private Long areaId;
    private Integer status;
    private LocalDateTime createdAt;
}
