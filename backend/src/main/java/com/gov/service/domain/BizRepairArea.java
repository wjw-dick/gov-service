package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_repair_area")
public class BizRepairArea extends TenantEntity {
    private Long parentId;
    private String areaName;
    private String level;
    private Integer sort;
    private Integer status;
    private LocalDateTime createdAt;
}
