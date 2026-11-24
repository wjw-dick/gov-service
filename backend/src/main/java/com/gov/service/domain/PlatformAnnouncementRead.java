package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("platform_announcement_read")
public class PlatformAnnouncementRead implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long announcementId;
    private Long tenantId;
    private LocalDateTime readAt;
}
