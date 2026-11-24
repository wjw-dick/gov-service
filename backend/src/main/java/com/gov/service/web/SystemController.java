package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.SysAuditLog;
import com.gov.service.domain.SysDict;
import com.gov.service.domain.SysMenu;
import com.gov.service.domain.SysOrg;
import com.gov.service.domain.SysParam;
import com.gov.service.domain.SysRole;
import com.gov.service.domain.SysUser;
import com.gov.service.system.SystemService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {
    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @GetMapping("/users")
    @RequirePerm("system:user:list")
    public Result<?> users(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Long orgId,
                           @RequestParam(required = false) Integer status) {
        return Result.ok(systemService.users(page, size, keyword, orgId, status));
    }

    @PostMapping("/users")
    @RequirePerm("system:user:create")
    public Result<Long> createUser(@RequestBody Map<String, Object> body) {
        SysUser user = toUser(body);
        String password = body.get("password") == null ? null : String.valueOf(body.get("password"));
        return Result.ok(systemService.createUser(user, password, roleIds(body)));
    }

    @PutMapping("/users/{id}")
    @RequirePerm("system:user:update")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        systemService.updateUser(id, toUser(body), roleIds(body));
        return Result.ok();
    }

    @DeleteMapping("/users/{id}")
    @RequirePerm("system:user:delete")
    public Result<Void> deleteUser(@PathVariable Long id) {
        systemService.deleteUser(id);
        return Result.ok();
    }

    @PostMapping("/users/{id}/reset-password")
    @RequirePerm("system:user:reset")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        String password = body == null ? null : (body.get("password") == null ? null : String.valueOf(body.get("password")));
        systemService.resetPassword(id, password);
        return Result.ok();
    }

    @PutMapping("/users/{id}/status")
    @RequirePerm("system:user:update")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        systemService.toggleUserStatus(id, ((Number) body.get("status")).intValue());
        return Result.ok();
    }

    @GetMapping("/roles")
    @RequirePerm("system:role:list")
    public Result<?> roles() {
        return Result.ok(systemService.roles());
    }

    @PostMapping("/roles")
    @RequirePerm("system:role:create")
    public Result<Long> createRole(@RequestBody Map<String, Object> body) {
        return Result.ok(systemService.saveRole(toRole(body), longList(body.get("menuIds"))));
    }

    @PutMapping("/roles/{id}")
    @RequirePerm("system:role:update")
    public Result<Long> updateRole(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        SysRole role = toRole(body);
        role.setId(id);
        return Result.ok(systemService.saveRole(role, longList(body.get("menuIds"))));
    }

    @DeleteMapping("/roles/{id}")
    @RequirePerm("system:role:delete")
    public Result<Void> deleteRole(@PathVariable Long id) {
        systemService.deleteRole(id);
        return Result.ok();
    }

    @GetMapping("/menus")
    @RequirePerm("system:menu:list")
    public Result<?> menus(@RequestParam(required = false) String endType,
                           @RequestParam(defaultValue = "false") boolean tree) {
        if (tree) {
            return Result.ok(systemService.menuTree(endType));
        }
        return Result.ok(systemService.menus(endType));
    }

    @PostMapping("/menus")
    @RequirePerm("system:menu:create")
    public Result<Long> createMenu(@RequestBody SysMenu menu) {
        return Result.ok(systemService.saveMenu(menu));
    }

    @PutMapping("/menus/{id}")
    @RequirePerm("system:menu:update")
    public Result<Long> updateMenu(@PathVariable Long id, @RequestBody SysMenu menu) {
        menu.setId(id);
        return Result.ok(systemService.saveMenu(menu));
    }

    @DeleteMapping("/menus/{id}")
    @RequirePerm("system:menu:delete")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        systemService.deleteMenu(id);
        return Result.ok();
    }

    @PostMapping("/menus/save-tree")
    @RequirePerm("system:menu:update")
    public Result<Void> saveMenuTree(@RequestBody List<Map<String, Object>> nodes) {
        systemService.saveMenuTree(nodes);
        return Result.ok();
    }

    @GetMapping("/orgs")
    @RequirePerm("system:org:list")
    public Result<?> orgs() {
        return Result.ok(systemService.orgTree());
    }

    @PostMapping("/orgs")
    @RequirePerm("system:org:create")
    public Result<Long> createOrg(@RequestBody SysOrg org) {
        return Result.ok(systemService.saveOrg(org));
    }

    @PutMapping("/orgs/{id}")
    @RequirePerm("system:org:update")
    public Result<Long> updateOrg(@PathVariable Long id, @RequestBody SysOrg org) {
        org.setId(id);
        return Result.ok(systemService.saveOrg(org));
    }

    @DeleteMapping("/orgs/{id}")
    @RequirePerm("system:org:delete")
    public Result<Void> deleteOrg(@PathVariable Long id) {
        systemService.deleteOrg(id);
        return Result.ok();
    }

    @GetMapping("/params")
    @RequirePerm("system:param:list")
    public Result<?> params() {
        return Result.ok(systemService.params());
    }

    @PutMapping("/params")
    @RequirePerm("system:param:update")
    public Result<Void> saveParams(@RequestBody List<SysParam> params) {
        systemService.saveParams(params);
        return Result.ok();
    }

    @GetMapping("/config/{type}")
    @RequirePerm("system:config:view")
    public Result<?> config(@PathVariable String type) {
        return Result.ok(systemService.config(type));
    }

    @PutMapping("/config/{type}")
    @RequirePerm("system:config:update")
    public Result<Void> saveConfig(@PathVariable String type, @RequestBody Map<String, Object> body) {
        systemService.saveConfig(type, String.valueOf(body.getOrDefault("configJson", "{}")));
        return Result.ok();
    }

    @PostMapping("/config/test")
    @RequirePerm("system:config:update")
    public Result<?> testConfig(@RequestBody Map<String, Object> body) {
        return Result.ok(systemService.testStorage(String.valueOf(body.getOrDefault("driver", "LOCAL"))));
    }

    @GetMapping("/audits")
    @RequirePerm("system:audit:list")
    public Result<?> audits(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String module,
                            @RequestParam(required = false) String username) {
        return Result.ok(systemService.audits(page, size, module, username));
    }

    @GetMapping("/notifications")
    public Result<?> notifications(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) Integer readFlag) {
        return Result.ok(systemService.notifications(page, size, readFlag));
    }

    @PutMapping("/notifications/{id}/read")
    public Result<Void> readNotify(@PathVariable Long id) {
        systemService.readNotify(id);
        return Result.ok();
    }

    @GetMapping("/dicts")
    public Result<?> dicts(@RequestParam(required = false) String type) {
        return Result.ok(systemService.dicts(type));
    }

    @GetMapping("/users/options")
    public Result<?> userOptions(@RequestParam(required = false) String roleCode) {
        return Result.ok(systemService.userOptions(roleCode));
    }

    @GetMapping("/tenant")
    public Result<?> tenant() {
        return Result.ok(systemService.tenantInfo());
    }

    @GetMapping("/dashboard")
    public Result<?> dashboard() {
        return Result.ok(systemService.dashboard());
    }

    @GetMapping("/usage")
    public Result<?> usage() {
        return Result.ok(systemService.usageSummary());
    }

    private SysUser toUser(Map<String, Object> body) {
        SysUser user = new SysUser();
        if (body.get("username") != null) {
            user.setUsername(String.valueOf(body.get("username")));
        }
        if (body.get("realName") != null) {
            user.setRealName(String.valueOf(body.get("realName")));
        }
        if (body.get("phone") != null) {
            user.setPhone(String.valueOf(body.get("phone")));
        }
        if (body.get("email") != null) {
            user.setEmail(String.valueOf(body.get("email")));
        }
        if (body.get("orgId") != null) {
            user.setOrgId(((Number) body.get("orgId")).longValue());
        }
        if (body.get("areaId") != null) {
            user.setAreaId(((Number) body.get("areaId")).longValue());
        }
        if (body.get("userType") != null) {
            user.setUserType(String.valueOf(body.get("userType")));
        }
        if (body.get("status") != null) {
            user.setStatus(((Number) body.get("status")).intValue());
        }
        if (body.get("twoFactorEnabled") != null) {
            user.setTwoFactorEnabled(((Number) body.get("twoFactorEnabled")).intValue());
        }
        return user;
    }

    private SysRole toRole(Map<String, Object> body) {
        SysRole role = new SysRole();
        if (body.get("roleCode") != null) {
            role.setRoleCode(String.valueOf(body.get("roleCode")));
        }
        if (body.get("roleName") != null) {
            role.setRoleName(String.valueOf(body.get("roleName")));
        }
        if (body.get("dataScope") != null) {
            role.setDataScope(String.valueOf(body.get("dataScope")));
        }
        if (body.get("remark") != null) {
            role.setRemark(String.valueOf(body.get("remark")));
        }
        if (body.get("status") != null) {
            role.setStatus(((Number) body.get("status")).intValue());
        }
        return role;
    }

    @SuppressWarnings("unchecked")
    private List<Long> roleIds(Map<String, Object> body) {
        return longList(body.get("roleIds"));
    }

    @SuppressWarnings("unchecked")
    private List<Long> longList(Object value) {
        if (value == null) {
            return null;
        }
        List<Long> result = new ArrayList<>();
        for (Object item : (List<Object>) value) {
            if (item instanceof Number number) {
                result.add(number.longValue());
            } else if (item != null) {
                result.add(Long.valueOf(String.valueOf(item)));
            }
        }
        return result;
    }
}
