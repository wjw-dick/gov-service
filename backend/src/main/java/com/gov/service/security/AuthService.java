package com.gov.service.security;

import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.config.LoginUser;
import com.gov.service.config.TenantContext;
import com.gov.service.domain.PlatformAdmin;
import com.gov.service.domain.PlatformTenant;
import com.gov.service.domain.SysAuditLog;
import com.gov.service.domain.SysMenu;
import com.gov.service.domain.SysRole;
import com.gov.service.domain.SysRoleMenu;
import com.gov.service.domain.SysUser;
import com.gov.service.domain.SysUserRole;
import com.gov.service.mapper.PlatformAdminMapper;
import com.gov.service.mapper.PlatformTenantMapper;
import com.gov.service.mapper.SysAuditLogMapper;
import com.gov.service.mapper.SysMenuMapper;
import com.gov.service.mapper.SysRoleMapper;
import com.gov.service.mapper.SysRoleMenuMapper;
import com.gov.service.mapper.SysUserMapper;
import com.gov.service.mapper.SysUserRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AuthService {
    private final PlatformAdminMapper platformAdminMapper;
    private final PlatformTenantMapper platformTenantMapper;
    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysAuditLogMapper auditLogMapper;
    private final PasswordService passwordService;
    private final TokenService tokenService;

    @Value("${app.security.login-fail-limit:5}")
    private int loginFailLimit;

    @Value("${app.security.lock-minutes:10}")
    private int lockMinutes;

    public AuthService(PlatformAdminMapper platformAdminMapper,
                       PlatformTenantMapper platformTenantMapper,
                       SysUserMapper sysUserMapper,
                       SysUserRoleMapper sysUserRoleMapper,
                       SysRoleMapper sysRoleMapper,
                       SysRoleMenuMapper sysRoleMenuMapper,
                       SysMenuMapper sysMenuMapper,
                       SysAuditLogMapper auditLogMapper,
                       PasswordService passwordService,
                       TokenService tokenService) {
        this.platformAdminMapper = platformAdminMapper;
        this.platformTenantMapper = platformTenantMapper;
        this.sysUserMapper = sysUserMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.sysMenuMapper = sysMenuMapper;
        this.auditLogMapper = auditLogMapper;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
    }

    public Map<String, Object> platformLogin(String username, String password, HttpServletRequest request) {
        PlatformAdmin admin = platformAdminMapper.selectOne(new LambdaQueryWrapper<PlatformAdmin>()
                .eq(PlatformAdmin::getUsername, username));
        if (admin == null || !passwordService.matches(password, admin.getPassword())) {
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        if (admin.getStatus() == null || admin.getStatus() != 1) {
            throw new BizException(ErrorCode.FORBIDDEN, "平台账号已停用");
        }
        if (admin.getLockUntil() != null && admin.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new BizException(ErrorCode.ACCOUNT_LOCKED);
        }
        LoginUser user = new LoginUser();
        user.setUserId(admin.getId());
        user.setUsername(admin.getUsername());
        user.setRealName(admin.getRealName());
        user.setUserType("PLATFORM");
        user.setRoleCodes(List.of(admin.getRoleCode()));
        user.setPerms(platformPerms(admin.getRoleCode()));
        admin.setLastLoginAt(LocalDateTime.now());
        admin.setFailedCount(0);
        platformAdminMapper.updateById(admin);
        String token = tokenService.createToken(user);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    public Map<String, Object> tenantLogin(String tenantCode, String username, String password, HttpServletRequest request) {
        String code = StringUtils.hasText(tenantCode) ? tenantCode : "yuanbenji";
        PlatformTenant tenant = platformTenantMapper.selectOne(new LambdaQueryWrapper<PlatformTenant>()
                .eq(PlatformTenant::getTenantCode, code));
        if (tenant == null) {
            throw new BizException(ErrorCode.LOGIN_FAILED, "单位编码不存在");
        }
        if ("SUSPENDED".equals(tenant.getStatus()) || "EXPIRED".equals(tenant.getStatus())) {
            throw new BizException(ErrorCode.TENANT_DISABLED);
        }
        TenantContext.set(tenant.getId());
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null || !passwordService.matches(password, user.getPassword())) {
            writeAudit(tenant.getId(), user == null ? null : user.getId(), username, "LOGIN", "FAIL", request, "账号或密码错误");
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCode.FORBIDDEN, "账号已停用，请联系管理员");
        }
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new BizException(ErrorCode.ACCOUNT_LOCKED);
        }
        if (user.getTwoFactorEnabled() != null && user.getTwoFactorEnabled() == 1) {
            throw new BizException(ErrorCode.OTP_REQUIRED, "该账号已启用双因素认证，请联系管理员配置验证码");
        }

        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, user.getId()))
                .stream().map(SysUserRole::getRoleId).toList();
        List<SysRole> roles = roleIds.isEmpty() ? List.of() : sysRoleMapper.selectBatchIds(roleIds);
        List<String> roleCodes = roles.stream().map(SysRole::getRoleCode).toList();
        Set<String> perms = new HashSet<>();
        if (!roleIds.isEmpty()) {
            List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                    .in(SysRoleMenu::getRoleId, roleIds));
            List<Long> menuIds = roleMenus.stream().map(SysRoleMenu::getMenuId).distinct().toList();
            if (!menuIds.isEmpty()) {
                sysMenuMapper.selectBatchIds(menuIds).stream()
                        .map(SysMenu::getPerms)
                        .filter(StringUtils::hasText)
                        .forEach(perms::add);
            }
        }
        if (roleCodes.contains("TENANT_ADMIN")) {
            perms.add("*");
        }
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setTenantId(tenant.getId());
        loginUser.setTenantCode(tenant.getTenantCode());
        loginUser.setTenantName(tenant.getTenantName());
        loginUser.setUserType("TENANT");
        loginUser.setRoleCodes(new ArrayList<>(roleCodes));
        loginUser.setPerms(perms);
        loginUser.setOrgId(user.getOrgId());
        loginUser.setAreaId(user.getAreaId());
        loginUser.setDeptName(user.getDeptName());

        user.setLastLoginAt(LocalDateTime.now());
        user.setFailedCount(0);
        sysUserMapper.updateById(user);
        writeAudit(tenant.getId(), user.getId(), user.getUsername(), "LOGIN", "SUCCESS", request, "登录成功");
        String token = tokenService.createToken(loginUser);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", loginUser);
        result.put("tenantName", tenant.getTenantName());
        result.put("tenantStatus", tenant.getStatus());
        result.put("menus", menus(loginUser, "PC"));
        return result;
    }

    public List<Map<String, Object>> menus(LoginUser user, String endType) {
        if (user == null || user.getTenantId() == null) {
            return List.of();
        }
        TenantContext.set(user.getTenantId());
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, user.getUserId()))
                .stream().map(SysUserRole::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> menuIds = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .in(SysRoleMenu::getRoleId, roleIds))
                .stream().map(SysRoleMenu::getMenuId).distinct().toList();
        if (menuIds.isEmpty()) {
            return List.of();
        }
        List<SysMenu> menus = sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .in(SysMenu::getId, menuIds)
                .eq(SysMenu::getEndType, endType)
                .eq(SysMenu::getStatus, 1)
                .orderByAsc(SysMenu::getSort));
        return buildTree(menus);
    }

    private List<Map<String, Object>> buildTree(List<SysMenu> menus) {
        Map<Long, Map<String, Object>> nodes = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", menu.getId());
            node.put("parentId", menu.getParentId());
            node.put("name", menu.getMenuName());
            node.put("path", menu.getPath());
            node.put("component", menu.getComponent());
            node.put("icon", menu.getIcon());
            node.put("menuType", menu.getMenuType());
            node.put("perms", menu.getPerms());
            node.put("sort", menu.getSort());
            node.put("children", new ArrayList<Map<String, Object>>());
            nodes.put(menu.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Map<String, Object> node : nodes.values()) {
            Long parentId = ((Number) node.get("parentId")).longValue();
            Map<String, Object> parent = nodes.get(parentId);
            if (parent == null) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
                children.add(node);
            }
        }
        return roots;
    }

    private void writeAudit(Long tenantId, Long userId, String username, String action, String result,
                            HttpServletRequest request, String detail) {
        try {
            SysAuditLog log = new SysAuditLog();
            log.setTenantId(tenantId);
            log.setUserId(userId);
            log.setUsername(username);
            log.setModule("认证");
            log.setAction(action);
            log.setResult(result);
            log.setIp(request == null ? null : request.getRemoteAddr());
            log.setDetail(detail);
            auditLogMapper.insert(log);
        } catch (Exception ignored) {
            // 审计失败不影响登录主流程
        }
    }

    private Set<String> platformPerms(String roleCode) {
        Set<String> perms = new HashSet<>();
        if ("PLATFORM_SUPER".equals(roleCode)) {
            perms.add("*");
        } else if ("PLATFORM_OPS".equals(roleCode)) {
            perms.addAll(List.of("platform:tenant:list", "platform:tenant:create", "platform:tenant:update",
                    "platform:plan:list", "platform:plan:create", "platform:plan:update", "platform:plan:delete",
                    "platform:notice:list", "platform:notice:create", "platform:notice:update", "platform:notice:delete",
                    "platform:audit:list"));
        } else if ("PLATFORM_FINANCE".equals(roleCode)) {
            perms.addAll(List.of("platform:bill:list", "platform:bill:pay", "platform:bill:export",
                    "platform:audit:list", "platform:tenant:list"));
        }
        return perms;
    }
}
