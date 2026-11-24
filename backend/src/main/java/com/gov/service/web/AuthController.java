package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.security.AuthService;
import com.gov.service.security.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@RequestBody @jakarta.validation.Valid LoginRequest request,
                                             HttpServletRequest servletRequest) {
        return Result.ok(authService.tenantLogin(request.getTenantCode(), request.getUsername(),
                request.getPassword(), servletRequest));
    }

    @PostMapping("/platform/auth/login")
    public Result<Map<String, Object>> platformLogin(@RequestBody @jakarta.validation.Valid LoginRequest request,
                                                     HttpServletRequest servletRequest) {
        return Result.ok(authService.platformLogin(request.getUsername(), request.getPassword(), servletRequest));
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            tokenService.remove(authorization.substring(7));
        }
        return Result.ok();
    }

    @GetMapping("/auth/me")
    public Result<Map<String, Object>> me() {
        LoginUser user = UserContext.get();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user", user);
        if (user != null && "TENANT".equals(user.getUserType())) {
            result.put("menus", authService.menus(user, "PC"));
        }
        return Result.ok(result);
    }

    @GetMapping("/auth/menus")
    public Result<List<Map<String, Object>>> menus(@RequestParam(defaultValue = "PC") String endType) {
        return Result.ok(authService.menus(UserContext.get(), endType));
    }

    @Data
    public static class LoginRequest {
        private String tenantCode;
        @NotBlank(message = "请输入用户名")
        private String username;
        @NotBlank(message = "请输入密码")
        private String password;
        private String otpCode;
    }
}
