package com.gov.service.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gov.service.config.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class TokenService {
    private static final String SESSION_PREFIX = "gov:session:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expire-hours:8}")
    private long expireHours;

    private SecretKey key;

    public TokenService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(LoginUser user) {
        String jti = UUID.randomUUID().toString().replace("-", "");
        try {
            String json = objectMapper.writeValueAsString(user);
            redisTemplate.opsForValue().set(SESSION_PREFIX + jti, json, expireHours, TimeUnit.HOURS);
        } catch (Exception e) {
            throw new IllegalStateException("会话创建失败", e);
        }
        Date now = new Date();
        Date expiry = new Date(now.getTime() + TimeUnit.HOURS.toMillis(expireHours));
        return Jwts.builder()
                .id(jti)
                .subject(user.getUsername())
                .claim("uid", user.getUserId())
                .claim("tid", user.getTenantId())
                .claim("typ", user.getUserType())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public LoginUser resolve(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            String jti = claims.getId();
            String json = redisTemplate.opsForValue().get(SESSION_PREFIX + jti);
            if (json == null) {
                return null;
            }
            return objectMapper.readValue(json, LoginUser.class);
        } catch (Exception e) {
            return null;
        }
    }

    public void remove(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            redisTemplate.delete(SESSION_PREFIX + claims.getId());
        } catch (Exception ignored) {
            // token 已失效时无需处理
        }
    }

    public void clearTenantSessions(Long tenantId) {
        Set<String> keys = redisTemplate.keys(SESSION_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            try {
                String json = redisTemplate.opsForValue().get(key);
                if (json == null) {
                    continue;
                }
                LoginUser user = objectMapper.readValue(json, LoginUser.class);
                if (tenantId.equals(user.getTenantId())) {
                    redisTemplate.delete(key);
                }
            } catch (Exception ignored) {
                // 忽略解析失败的历史会话
            }
        }
    }
}
