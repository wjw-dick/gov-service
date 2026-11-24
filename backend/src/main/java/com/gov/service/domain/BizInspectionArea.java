package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_inspection_area")
public class BizInspectionArea extends TenantEntity {
    private String areaName;
    private Integer status;
    private LocalDateTime createdAt;
}
