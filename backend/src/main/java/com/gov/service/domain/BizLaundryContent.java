package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_laundry_content")
public class BizLaundryContent extends TenantEntity {
    private String title;
    private String category;
    private String price;
    private String description;
    private String images;
    private String status;
    private LocalDateTime publishedAt;
    private LocalDateTime revokedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
}
