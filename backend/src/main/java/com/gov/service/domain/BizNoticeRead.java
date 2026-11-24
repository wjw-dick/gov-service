package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_notice_read")
public class BizNoticeRead extends TenantEntity {
    private Long noticeId;
    private Long userId;
    private LocalDateTime readAt;
}
