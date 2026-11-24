package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_file")
public class SysFile extends TenantEntity {
    private String bizType;
    private String fileName;
    private String storageKey;
    private Long size;
    private String contentType;
    @TableField("is_sensitive")
    private Integer isSensitive;
    private Long uploadedBy;
    private LocalDateTime createdAt;
}
