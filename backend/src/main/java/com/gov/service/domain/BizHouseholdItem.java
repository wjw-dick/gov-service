package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_household_item")
public class BizHouseholdItem extends TenantEntity {
    private String itemName;
    private Integer needAttachment;
    private String approverRole;
    private Integer status;
    private LocalDateTime createdAt;
}
