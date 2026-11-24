package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_inspection_staff")
public class BizInspectionStaff extends TenantEntity {
    private Long userId;
    private String userName;
    private Long areaId;
    private Integer status;
    private LocalDateTime createdAt;
}
