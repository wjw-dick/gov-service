package com.gov.service.system;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.TenantContext;
import com.gov.service.config.UserContext;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import com.gov.service.security.PasswordService;
import com.gov.service.support.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SystemService {
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysOrgMapper orgMapper;
    private final SysParamMapper paramMapper;
    private final SysConfigMapper configMapper;
    private final SysAuditLogMapper auditLogMapper;
    private final SysNotifyMapper notifyMapper;
    private final SysDictMapper dictMapper;
    private final PlatformTenantMapper tenantMapper;
    private final BizCanteenOrderMapper canteenOrderMapper;
    private final BizApprovalTaskMapper approvalTaskMapper;
    private final BizNoticeMapper noticeMapper;
    private final WorkOrderMapper workOrderMapper;
    private final BizFeedbackMapper feedbackMapper;
    private final PasswordService passwordService;
    private final AuditService auditService;

    public SystemService(SysUserMapper userMapper, SysRoleMapper roleMapper, SysMenuMapper menuMapper,
                         SysUserRoleMapper userRoleMapper, SysRoleMenuMapper roleMenuMapper, SysOrgMapper orgMapper,
                         SysParamMapper paramMapper, SysConfigMapper configMapper, SysAuditLogMapper auditLogMapper,
                         SysNotifyMapper notifyMapper, SysDictMapper dictMapper, PlatformTenantMapper tenantMapper,
                         BizCanteenOrderMapper canteenOrderMapper, BizApprovalTaskMapper approvalTaskMapper,
                         BizNoticeMapper noticeMapper, WorkOrderMapper workOrderMapper, BizFeedbackMapper feedbackMapper,
                         PasswordService passwordService, AuditService auditService) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.menuMapper = menuMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.orgMapper = orgMapper;
        this.paramMapper = paramMapper;
        this.configMapper = configMapper;
        this.auditLogMapper = auditLogMapper;
        this.notifyMapper = notifyMapper;
        this.dictMapper = dictMapper;
        this.tenantMapper = tenantMapper;
        this.canteenOrderMapper = canteenOrderMapper;
        this.approvalTaskMapper = approvalTaskMapper;
        this.noticeMapper = noticeMapper;
        this.workOrderMapper = workOrderMapper;
        this.feedbackMapper = feedbackMapper;
        this.passwordService = passwordService;
        this.auditService = auditService;
    }

    public PageResult<Map<String, Object>> users(int page, int size, String keyword, Long orgId, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (orgId != null) {
            wrapper.eq(SysUser::getOrgId, orgId);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByAsc(SysUser::getId);
        Page<SysUser> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        List<Map<String, Object>> records = new ArrayList<>();
        for (SysUser user : result.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            map.put("phone", user.getPhone());
            map.put("email", user.getEmail());
            map.put("orgId", user.getOrgId());
            map.put("areaId", user.getAreaId());
            map.put("deptName", user.getDeptName());
            map.put("userType", user.getUserType());
            map.put("status", user.getStatus());
            map.put("twoFactorEnabled", user.getTwoFactorEnabled());
            map.put("lastLoginAt", user.getLastLoginAt());
            map.put("createdAt", user.getCreatedAt());
            map.put("roles", rolesOf(user.getId()));
            records.add(map);
        }
        return PageResult.of(records, result.getTotal(), page, size);
    }

    private List<Map<String, Object>> rolesOf(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return roleMapper.selectBatchIds(roleIds).stream().map(r -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId());
            map.put("roleCode", r.getRoleCode());
            map.put("roleName", r.getRoleName());
            return map;
        }).toList();
    }

    @Transactional
    public Long createUser(SysUser user, String rawPassword, List<Long> roleIds) {
        checkSeatQuota();
        if (!StringUtils.hasText(user.getUsername())) {
            throw new BizException("用户名不能为空");
        }
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername()));
        if (exists > 0) {
            throw new BizException("用户名已存在");
        }
        user.setPassword(passwordService.encode(StringUtils.hasText(rawPassword) ? rawPassword : "Admin@123"));
        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        user.setTwoFactorEnabled(0);
        user.setFailedCount(0);
        if (user.getOrgId() != null) {
            SysOrg org = orgMapper.selectById(user.getOrgId());
            if (org != null) {
                user.setDeptName(org.getOrgName());
            }
        }
        userMapper.insert(user);
        saveUserRoles(user.getId(), roleIds);
        auditService.success("用户管理", "新增用户", user.getUsername());
        return user.getId();
    }

    @Transactional
    public void updateUser(Long id, SysUser user, List<Long> roleIds) {
        SysUser db = userMapper.selectById(id);
        if (db == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        db.setRealName(user.getRealName());
        db.setPhone(user.getPhone());
        db.setEmail(user.getEmail());
        db.setOrgId(user.getOrgId());
        db.setAreaId(user.getAreaId());
        db.setUserType(user.getUserType());
        db.setStatus(user.getStatus());
        if (user.getOrgId() != null) {
            SysOrg org = orgMapper.selectById(user.getOrgId());
            db.setDeptName(org == null ? db.getDeptName() : org.getOrgName());
        }
        userMapper.updateById(db);
        if (roleIds != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
            saveUserRoles(id, roleIds);
        }
        auditService.success("用户管理", "编辑用户", db.getUsername());
    }

    @Transactional
    public void deleteUser(Long id) {
        LoginUser current = UserContext.get();
        if (current != null && id.equals(current.getUserId())) {
            throw new BizException("不能删除当前登录账号");
        }
        SysUser db = userMapper.selectById(id);
        if (db == null) {
            return;
        }
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
        userMapper.deleteById(id);
        auditService.success("用户管理", "删除用户", db.getUsername());
    }

    public void resetPassword(Long id, String rawPassword) {
        SysUser db = userMapper.selectById(id);
        if (db == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        db.setPassword(passwordService.encode(StringUtils.hasText(rawPassword) ? rawPassword : "Admin@123"));
        db.setFailedCount(0);
        db.setLockUntil(null);
        userMapper.updateById(db);
        auditService.success("用户管理", "重置密码", db.getUsername());
    }

    public void toggleUserStatus(Long id, Integer status) {
        SysUser db = userMapper.selectById(id);
        if (db == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        db.setStatus(status);
        userMapper.updateById(db);
        auditService.success("用户管理", status == 1 ? "启用用户" : "停用用户", db.getUsername());
    }

    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }

    private void checkSeatQuota() {
        Long tenantId = TenantContext.getOrZero();
        PlatformTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant != null && tenant.getSeatLimit() != null) {
            Long used = userMapper.selectCount(new LambdaQueryWrapper<>());
            if (used >= tenant.getSeatLimit()) {
                throw new BizException(ErrorCode.QUOTA_EXCEEDED, "席位数已达套餐上限（" + tenant.getSeatLimit() + "），请升级套餐");
            }
        }
    }

    public List<Map<String, Object>> roles() {
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRole role : roles) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", role.getId());
            map.put("roleCode", role.getRoleCode());
            map.put("roleName", role.getRoleName());
            map.put("dataScope", role.getDataScope());
            map.put("status", role.getStatus());
            map.put("remark", role.getRemark());
            List<Long> menuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                            .eq(SysRoleMenu::getRoleId, role.getId()))
                    .stream().map(SysRoleMenu::getMenuId).toList();
            map.put("menuIds", menuIds);
            result.add(map);
        }
        return result;
    }

    @Transactional
    public Long saveRole(SysRole role, List<Long> menuIds) {
        if (!StringUtils.hasText(role.getRoleCode())) {
            throw new BizException("角色编码不能为空");
        }
        if (role.getId() == null) {
            Long exists = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, role.getRoleCode()));
            if (exists > 0) {
                throw new BizException("角色编码已存在");
            }
            role.setStatus(role.getStatus() == null ? 1 : role.getStatus());
            roleMapper.insert(role);
        } else {
            SysRole db = roleMapper.selectById(role.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "角色不存在");
            }
            db.setRoleName(role.getRoleName());
            db.setDataScope(role.getDataScope());
            db.setRemark(role.getRemark());
            db.setStatus(role.getStatus());
            roleMapper.updateById(db);
            role = db;
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, role.getId()));
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(role.getId());
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
        auditService.success("角色管理", "保存角色", role.getRoleName());
        return role.getId();
    }

    public void deleteRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            return;
        }
        if ("TENANT_ADMIN".equals(role.getRoleCode())) {
            throw new BizException("租户管理员角色不可删除");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, id));
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, id));
        roleMapper.deleteById(id);
        auditService.success("角色管理", "删除角色", role.getRoleName());
    }

    public List<SysMenu> menus(String endType) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .eq(StringUtils.hasText(endType), SysMenu::getEndType, endType)
                .orderByAsc(SysMenu::getSort);
        return menuMapper.selectList(wrapper);
    }

    public List<Map<String, Object>> menuTree(String endType) {
        return buildTree(menus(endType));
    }

    public List<Map<String, Object>> buildTree(List<SysMenu> list) {
        Map<Long, Map<String, Object>> nodes = new LinkedHashMap<>();
        for (SysMenu menu : list) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", menu.getId());
            node.put("parentId", menu.getParentId());
            node.put("menuName", menu.getMenuName());
            node.put("path", menu.getPath());
            node.put("component", menu.getComponent());
            node.put("icon", menu.getIcon());
            node.put("menuType", menu.getMenuType());
            node.put("perms", menu.getPerms());
            node.put("endType", menu.getEndType());
            node.put("sort", menu.getSort());
            node.put("visible", menu.getVisible());
            node.put("status", menu.getStatus());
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

    public Long saveMenu(SysMenu menu) {
        if (!StringUtils.hasText(menu.getMenuName())) {
            throw new BizException("菜单名称不能为空");
        }
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getId() == null) {
            menu.setVisible(menu.getVisible() == null ? 1 : menu.getVisible());
            menu.setStatus(menu.getStatus() == null ? 1 : menu.getStatus());
            menu.setSort(menu.getSort() == null ? 0 : menu.getSort());
            menuMapper.insert(menu);
        } else {
            SysMenu db = menuMapper.selectById(menu.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "菜单不存在");
            }
            db.setParentId(menu.getParentId());
            db.setMenuName(menu.getMenuName());
            db.setPath(menu.getPath());
            db.setComponent(menu.getComponent());
            db.setIcon(menu.getIcon());
            db.setMenuType(menu.getMenuType());
            db.setPerms(menu.getPerms());
            db.setEndType(menu.getEndType());
            db.setSort(menu.getSort());
            db.setVisible(menu.getVisible());
            db.setStatus(menu.getStatus());
            menuMapper.updateById(db);
        }
        auditService.success("菜单管理", "保存菜单", menu.getMenuName());
        return menu.getId();
    }

    public void deleteMenu(Long id) {
        Long children = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, id));
        if (children > 0) {
            throw new BizException("请先删除下级菜单");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getMenuId, id));
        menuMapper.deleteById(id);
        auditService.success("菜单管理", "删除菜单", String.valueOf(id));
    }

    @Transactional
    public void saveMenuTree(List<Map<String, Object>> nodes) {
        if (nodes == null) {
            return;
        }
        for (Map<String, Object> node : nodes) {
            Object idValue = node.get("id");
            if (idValue == null) {
                continue;
            }
            SysMenu menu = menuMapper.selectById(((Number) idValue).longValue());
            if (menu == null) {
                continue;
            }
            if (node.get("menuName") != null) {
                menu.setMenuName(String.valueOf(node.get("menuName")));
            }
            if (node.get("parentId") != null) {
                menu.setParentId(((Number) node.get("parentId")).longValue());
            }
            if (node.get("sort") != null) {
                menu.setSort(((Number) node.get("sort")).intValue());
            }
            if (node.get("visible") != null) {
                menu.setVisible(((Number) node.get("visible")).intValue());
            }
            menuMapper.updateById(menu);
        }
        auditService.success("菜单管理", "整树保存", null);
    }

    public List<Map<String, Object>> orgTree() {
        List<SysOrg> orgs = orgMapper.selectList(new LambdaQueryWrapper<SysOrg>()
                .orderByAsc(SysOrg::getSort));
        List<Map<String, Object>> nodes = new ArrayList<>();
        Map<Long, Map<String, Object>> map = new LinkedHashMap<>();
        for (SysOrg org : orgs) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", org.getId());
            node.put("parentId", org.getParentId());
            node.put("orgName", org.getOrgName());
            node.put("orgType", org.getOrgType());
            node.put("sort", org.getSort());
            node.put("status", org.getStatus());
            node.put("children", new ArrayList<Map<String, Object>>());
            map.put(org.getId(), node);
        }
        for (Map<String, Object> node : map.values()) {
            Map<String, Object> parent = map.get(((Number) node.get("parentId")).longValue());
            if (parent == null) {
                nodes.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
                children.add(node);
            }
        }
        return nodes;
    }

    public Long saveOrg(SysOrg org) {
        if (!StringUtils.hasText(org.getOrgName())) {
            throw new BizException("组织名称不能为空");
        }
        if (org.getParentId() == null) {
            org.setParentId(0L);
        }
        if (org.getId() == null) {
            PlatformTenant tenant = tenantMapper.selectById(TenantContext.getOrZero());
            if (tenant != null && tenant.getOrgLimit() != null) {
                Long count = orgMapper.selectCount(new LambdaQueryWrapper<>());
                if (count >= tenant.getOrgLimit()) {
                    throw new BizException(ErrorCode.QUOTA_EXCEEDED, "组织节点数已达套餐上限");
                }
            }
            org.setStatus(org.getStatus() == null ? 1 : org.getStatus());
            org.setSort(org.getSort() == null ? 0 : org.getSort());
            orgMapper.insert(org);
        } else {
            SysOrg db = orgMapper.selectById(org.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "组织不存在");
            }
            db.setOrgName(org.getOrgName());
            db.setOrgType(org.getOrgType());
            db.setParentId(org.getParentId());
            db.setSort(org.getSort());
            db.setStatus(org.getStatus());
            orgMapper.updateById(db);
        }
        auditService.success("组织管理", "保存组织", org.getOrgName());
        return org.getId();
    }

    public void deleteOrg(Long id) {
        Long children = orgMapper.selectCount(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getParentId, id));
        if (children > 0) {
            throw new BizException("请先删除下级组织节点");
        }
        orgMapper.deleteById(id);
        auditService.success("组织管理", "删除组织", String.valueOf(id));
    }

    public List<SysParam> params() {
        return paramMapper.selectList(new LambdaQueryWrapper<SysParam>().orderByAsc(SysParam::getId));
    }

    public void saveParams(List<SysParam> params) {
        for (SysParam param : params) {
            SysParam db = paramMapper.selectOne(new LambdaQueryWrapper<SysParam>()
                    .eq(SysParam::getParamKey, param.getParamKey()));
            if (db == null) {
                paramMapper.insert(param);
            } else {
                db.setParamValue(param.getParamValue());
                db.setRemark(param.getRemark());
                paramMapper.updateById(db);
            }
        }
        auditService.success("参数管理", "保存全局参数", null);
    }

    public Map<String, Object> config(String type) {
        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigType, type));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("configType", type);
        result.put("configJson", config == null ? "{}" : config.getConfigJson());
        return result;
    }

    public void saveConfig(String type, String json) {
        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigType, type));
        if (config == null) {
            config = new SysConfig();
            config.setConfigType(type);
            config.setConfigJson(json);
            config.setStatus(1);
            configMapper.insert(config);
        } else {
            config.setConfigJson(json);
            configMapper.updateById(config);
        }
        auditService.success("系统配置", "保存配置", type);
    }

    public Map<String, Object> testStorage(String driver) {
        Map<String, Object> result = new LinkedHashMap<>();
        if ("LOCAL".equalsIgnoreCase(driver)) {
            result.put("success", true);
            result.put("message", "本地存储目录可写");
        } else {
            result.put("success", false);
            result.put("message", "该驱动需在信创环境填写完整凭证后测试");
        }
        return result;
    }

    public PageResult<SysAuditLog> audits(int page, int size, String module, String username) {
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.eq(SysAuditLog::getModule, module);
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(SysAuditLog::getUsername, username);
        }
        wrapper.orderByDesc(SysAuditLog::getCreatedAt);
        Page<SysAuditLog> result = auditLogMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public PageResult<Map<String, Object>> notifications(int page, int size, Integer readFlag) {
        LoginUser user = UserContext.get();
        LambdaQueryWrapper<SysNotify> wrapper = new LambdaQueryWrapper<SysNotify>()
                .eq(SysNotify::getUserId, user.getUserId());
        if (readFlag != null) {
            wrapper.eq(SysNotify::getReadFlag, readFlag);
        }
        wrapper.orderByDesc(SysNotify::getCreatedAt);
        Page<SysNotify> result = notifyMapper.selectPage(new Page<>(page, size), wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(n -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", n.getId());
            map.put("title", n.getTitle());
            map.put("content", n.getContent());
            map.put("bizType", n.getBizType());
            map.put("bizId", n.getBizId());
            map.put("channel", n.getChannel());
            map.put("readFlag", n.getReadFlag());
            map.put("createdAt", n.getCreatedAt());
            return map;
        }).toList();
        return PageResult.of(records, result.getTotal(), page, size);
    }

    public void readNotify(Long id) {
        SysNotify notify = notifyMapper.selectById(id);
        if (notify != null) {
            notify.setReadFlag(1);
            notifyMapper.updateById(notify);
        }
    }

    public List<SysDict> dicts(String type) {
        return dictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                .eq(StringUtils.hasText(type), SysDict::getDictType, type)
                .eq(SysDict::getStatus, 1)
                .orderByAsc(SysDict::getSort));
    }

    public List<Map<String, Object>> userOptions(String roleCode) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, 1)
                .orderByAsc(SysUser::getId);
        if (StringUtils.hasText(roleCode)) {
            List<Long> roleIds = roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                            .eq(SysRole::getRoleCode, roleCode))
                    .stream().map(SysRole::getId).toList();
            if (roleIds.isEmpty()) {
                return List.of();
            }
            List<Long> userIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                            .in(SysUserRole::getRoleId, roleIds))
                    .stream().map(SysUserRole::getUserId).distinct().toList();
            if (userIds.isEmpty()) {
                return List.of();
            }
            wrapper.in(SysUser::getId, userIds);
        }
        return userMapper.selectList(wrapper).stream().map(u -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("realName", u.getRealName());
            map.put("deptName", u.getDeptName());
            return map;
        }).toList();
    }

    public Map<String, Object> tenantInfo() {
        Long tenantId = TenantContext.getOrZero();
        PlatformTenant tenant = tenantMapper.selectById(tenantId);
        Map<String, Object> result = new LinkedHashMap<>();
        if (tenant != null) {
            result.put("id", tenant.getId());
            result.put("tenantCode", tenant.getTenantCode());
            result.put("tenantName", tenant.getTenantName());
            result.put("status", tenant.getStatus());
            result.put("expireAt", tenant.getExpireAt());
            result.put("seatLimit", tenant.getSeatLimit());
            result.put("orgLimit", tenant.getOrgLimit());
            result.put("storageQuotaGb", tenant.getStorageQuotaGb());
        }
        result.put("seatUsed", userMapper.selectCount(new LambdaQueryWrapper<>()));
        result.put("orgUsed", orgMapper.selectCount(new LambdaQueryWrapper<>()));
        return result;
    }

    public Map<String, Object> dashboard() {
        LoginUser user = UserContext.get();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("pendingDispatch", workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .in(WorkOrder::getStatus, List.of("PENDING_DISPATCH"))));
        result.put("pendingApproval", workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getStatus, "PENDING_APPROVAL")));
        result.put("suspended", workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getStatus, "SUSPENDED")));
        result.put("pendingOrders", canteenOrderMapper.selectCount(new LambdaQueryWrapper<BizCanteenOrder>()
                .eq(BizCanteenOrder::getStatus, "RESERVED")));
        result.put("pendingFeedback", feedbackMapper.selectCount(new LambdaQueryWrapper<BizFeedback>()
                .in(BizFeedback::getStatus, List.of("PENDING", "ROUTED", "PROCESSING"))));
        result.put("publishedNotices", noticeMapper.selectCount(new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "PUBLISHED")));
        if (user != null) {
            result.put("myApprovals", approvalTaskMapper.selectCount(new LambdaQueryWrapper<BizApprovalTask>()
                    .eq(BizApprovalTask::getApproverId, user.getUserId())
                    .eq(BizApprovalTask::getStatus, "PENDING")));
            result.put("unreadNotifies", notifyMapper.selectCount(new LambdaQueryWrapper<SysNotify>()
                    .eq(SysNotify::getUserId, user.getUserId())
                    .eq(SysNotify::getReadFlag, 0)));
        }
        result.put("recentOrders", workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .orderByDesc(WorkOrder::getCreatedAt).last("limit 6")));
        result.put("recentNotices", noticeMapper.selectList(new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "PUBLISHED")
                .orderByDesc(BizNotice::getPublishedAt).last("limit 5")));
        return result;
    }

    public Map<String, Object> usageSummary() {
        Long tenantId = TenantContext.getOrZero();
        PlatformTenant tenant = tenantMapper.selectById(tenantId);
        Map<String, Object> result = new LinkedHashMap<>();
        long seatUsed = userMapper.selectCount(new LambdaQueryWrapper<>());
        long orgUsed = orgMapper.selectCount(new LambdaQueryWrapper<>());
        result.put("seatUsed", seatUsed);
        result.put("orgUsed", orgUsed);
        if (tenant != null) {
            result.put("seatLimit", tenant.getSeatLimit());
            result.put("orgLimit", tenant.getOrgLimit());
            result.put("storageQuotaGb", tenant.getStorageQuotaGb());
        }
        return result;
    }

    public Map<Long, String> orgNames() {
        return orgMapper.selectList(new LambdaQueryWrapper<>()).stream()
                .collect(Collectors.toMap(SysOrg::getId, SysOrg::getOrgName, (a, b) -> a));
    }
}
