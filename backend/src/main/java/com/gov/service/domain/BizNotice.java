package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.gov.service.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_notice")
public class BizNotice extends BaseEntity {
    private String noticeNo;
    private String title;
    private String content;
    private String attachments;
    private String scope;
    private LocalDateTime publishAt;
    private LocalDateTime revokeAt;
    private String status;
    private LocalDateTime publishedAt;
    private LocalDateTime revokedAt;
    private String createdByName;
}
