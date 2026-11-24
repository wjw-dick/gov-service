package com.gov.service.support;

import com.gov.service.domain.SysNotify;
import com.gov.service.mapper.SysNotifyMapper;
import org.springframework.stereotype.Service;

@Service
public class NotifyService {
    private final SysNotifyMapper notifyMapper;

    public NotifyService(SysNotifyMapper notifyMapper) {
        this.notifyMapper = notifyMapper;
    }

    public void send(Long userId, String title, String content, String bizType, Long bizId) {
        if (userId == null) {
            return;
        }
        SysNotify notify = new SysNotify();
        notify.setUserId(userId);
        notify.setTitle(title);
        notify.setContent(content);
        notify.setBizType(bizType);
        notify.setBizId(bizId);
        notify.setChannel("IN_APP");
        notify.setReadFlag(0);
        notifyMapper.insert(notify);
    }
}
