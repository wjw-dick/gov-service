package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_inspection_application")
public class BizInspectionApplication extends TenantEntity {
    private String applicationNo;
    private Long workOrderId;
    private Long userId;
    private String userName;
    private String applyType;
    private String plateNo;
    private String description;
    private String images;
    private Long areaId;
    private String status;
    private Long assigneeId;
    private String assigneeName;
    private String result;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private Integer evaluationScore;
}
