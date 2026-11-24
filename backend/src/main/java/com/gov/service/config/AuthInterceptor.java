package com.gov.service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.Result;
import com.gov.service.security.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final TokenService tokenService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(TokenService tokenService, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (isWhitelisted(path)) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            writeError(response, ErrorCode.UNAUTHORIZED);
            return false;
        }
        LoginUser user = tokenService.resolve(authorization.substring(7));
        if (user == null) {
            writeError(response, ErrorCode.UNAUTHORIZED);
            return false;
        }
        boolean platformPath = path.startsWith("/api/v1/platform");
        if ("PLATFORM".equals(user.getUserType())) {
            if (!platformPath && !path.startsWith("/api/v1/auth/")) {
                writeError(response, ErrorCode.FORBIDDEN);
                return false;
            }
        } else if (platformPath) {
            writeError(response, ErrorCode.FORBIDDEN);
            return false;
        }

        UserContext.set(user);
        if (user.getTenantId() != null) {
            TenantContext.set(user.getTenantId());
        }

        if (handler instanceof HandlerMethod handlerMethod) {
            RequirePerm requirePerm = handlerMethod.getMethodAnnotation(RequirePerm.class);
            if (requirePerm == null) {
                requirePerm = handlerMethod.getBeanType().getAnnotation(RequirePerm.class);
            }
            if (requirePerm != null && !hasPerm(user, requirePerm.value())) {
                writeError(response, ErrorCode.FORBIDDEN);
                return false;
            }
        }
        return true;
    }

    private boolean hasPerm(LoginUser user, String perm) {
        if (user.getPerms() != null && (user.getPerms().contains("*") || user.getPerms().contains(perm))) {
            return true;
        }
        return user.getRoleCodes() != null
                && (user.getRoleCodes().contains("TENANT_ADMIN") || user.getRoleCodes().contains("PLATFORM_SUPER"));
    }

    private boolean isWhitelisted(String path) {
        return path.equals("/api/v1/auth/login")
                || path.equals("/api/v1/platform/auth/login")
                || path.startsWith("/api/v1/files/view/")
                || path.startsWith("/open/api/v1/")
                || path.startsWith("/actuator/health")
                || path.equals("/error");
    }

    private void writeError(HttpServletResponse response, ErrorCode errorCode) throws Exception {
        response.setStatus(errorCode == ErrorCode.FORBIDDEN ? 403 : 401);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(errorCode.getCode(), errorCode.getMessage())));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
        TenantContext.clear();
    }
}
