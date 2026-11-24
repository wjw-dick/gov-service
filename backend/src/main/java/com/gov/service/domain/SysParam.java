package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_param")
public class SysParam extends TenantEntity {
    private String paramKey;
    private String paramValue;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
