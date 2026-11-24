package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_canteen")
public class BizCanteen extends TenantEntity {
    private String canteenName;
    private Long managerId;
    private String managerName;
    private String scope;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
