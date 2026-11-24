package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("open_api_client")
public class OpenApiClient implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String appKey;
    private String appSecret;
    private String clientName;
    private String ipWhitelist;
    private Integer rateLimit;
    private Integer status;
    private LocalDateTime createdAt;
}
