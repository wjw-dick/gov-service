package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_repair_team")
public class BizRepairTeam extends TenantEntity {
    private String teamName;
    private String centerName;
    private Integer status;
    private LocalDateTime createdAt;
}
