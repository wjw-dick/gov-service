package com.gov.service.support;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CodeService {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 统一单据编号：前缀 + 时间戳（秒级）+ 3 位随机数。
     * 时间戳保证跨重启、跨节点不重复，随机数降低同秒并发碰撞概率。
     */
    public String next(String prefix) {
        String stamp = LocalDateTime.now().format(STAMP);
        int random = ThreadLocalRandom.current().nextInt(100, 1000);
        return prefix + stamp + random;
    }
}
