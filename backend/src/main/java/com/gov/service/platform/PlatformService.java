package com.gov.service.platform;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.TenantContext;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import com.gov.service.security.PasswordService;
import com.gov.service.security.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PlatformService {
    private final PlatformTenantMapper tenantMapper;
    private final PlatformPlanMapper planMapper;
    private final PlatformAdminMapper adminMapper;
    private final PlatformBillMapper billMapper;
    private final PlatformAuditMapper auditMapper;
    private final PlatformAnnouncementMapper announcementMapper;
    private final PlatformAnnouncementReadMapper announcementReadMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysOrgMapper orgMapper;
    private final SysParamMapper paramMapper;
    private final SysConfigMapper configMapper;
    private final SysFileMapper fileMapper;
    private final PasswordService passwordService;
    private final TokenService tokenService;

    private static final List<String[]> DEFAULT_ROLES = List.of(
            new String[]{"TENANT_ADMIN", "租户管理员", "ALL"},
            new String[]{"REPAIR_CENTER", "报修中心", "ALL"},
            new String[]{"MAINTAINER", "维修人员", "ALL"},
            new String[]{"CANTEEN_ADMIN", "食堂管理员", "ALL"},
            new String[]{"DISPATCHER", "用车调度", "ALL"},
            new String[]{"VEHICLE_MANAGER", "车辆管理员", "ALL"},
            new String[]{"INSPECTION_MANAGER", "代检管理", "ALL"},
            new String[]{"APPROVER", "审批人员", "DEPT"},
            new String[]{"DEPT_LEADER", "部门领导", "DEPT"},
            new String[]{"PUBLISHER", "信息发布员", "ALL"},
            new String[]{"FEEDBACK_MANAGER", "归口管理", "ALL"},
            new String[]{"STAFF", "干警", "DEPT"},
            new String[]{"DRIVER", "驾驶员", "ALL"}
    );

    public PlatformService(PlatformTenantMapper tenantMapper, PlatformPlanMapper planMapper,
                           PlatformAdminMapper adminMapper, PlatformBillMapper billMapper,
                           PlatformAuditMapper auditMapper, PlatformAnnouncementMapper announcementMapper,
                           PlatformAnnouncementReadMapper announcementReadMapper, SysUserMapper userMapper,
                           SysRoleMapper roleMapper, SysMenuMapper menuMapper, SysRoleMenuMapper roleMenuMapper,
                           SysUserRoleMapper userRoleMapper,
                           SysOrgMapper orgMapper, SysParamMapper paramMapper, SysConfigMapper configMapper,
                           SysFileMapper fileMapper, PasswordService passwordService, TokenService tokenService) {
        this.tenantMapper = tenantMapper;
        this.planMapper = planMapper;
        this.adminMapper = adminMapper;
        this.billMapper = billMapper;
        this.auditMapper = auditMapper;
        this.announcementMapper = announcementMapper;
        this.announcementReadMapper = announcementReadMapper;
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.menuMapper = menuMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
        this.orgMapper = orgMapper;
        this.paramMapper = paramMapper;
        this.configMapper = configMapper;
        this.fileMapper = fileMapper;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
    }

    public PageResult<Map<String, Object>> tenants(int page, int size, String keyword, String status) {
        LambdaQueryWrapper<PlatformTenant> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(PlatformTenant::getTenantName, keyword)
                    .or().like(PlatformTenant::getTenantCode, keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(PlatformTenant::getStatus, status);
        }
        wrapper.orderByAsc(PlatformTenant::getId);
        Page<PlatformTenant> result = tenantMapper.selectPage(new Page<>(page, size), wrapper);
        List<Map<String, Object>> records = new ArrayList<>();
        for (PlatformTenant tenant : result.getRecords()) {
            records.add(tenantView(tenant));
        }
        return PageResult.of(records, result.getTotal(), page, size);
    }

    private Map<String, Object> tenantView(PlatformTenant tenant) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", tenant.getId());
        map.put("tenantCode", tenant.getTenantCode());
        map.put("tenantName", tenant.getTenantName());
        map.put("industry", tenant.getIndustry());
        map.put("contactName", tenant.getContactName());
        map.put("contactPhone", tenant.getContactPhone());
        map.put("planId", tenant.getPlanId());
        PlatformPlan plan = tenant.getPlanId() == null ? null : planMapper.selectById(tenant.getPlanId());
        map.put("planName", plan == null ? "-" : plan.getPlanName());
        map.put("status", tenant.getStatus());
        map.put("trialEndAt", tenant.getTrialEndAt());
        map.put("expireAt", tenant.getExpireAt());
        map.put("seatLimit", tenant.getSeatLimit());
        map.put("orgLimit", tenant.getOrgLimit());
        map.put("storageQuotaGb", tenant.getStorageQuotaGb());
        map.put("smsQuota", tenant.getSmsQuota());
        map.put("apiQuota", tenant.getApiQuota());
        map.put("remark", tenant.getRemark());
        map.put("createdAt", tenant.getCreatedAt());
        map.put("seatUsed", countTenant(tenant.getId(), userMapper));
        map.put("orgUsed", countTenant(tenant.getId(), orgMapper));
        map.put("storageMb", storageMb(tenant.getId()));
        return map;
    }

    private long countTenant(Long tenantId, com.baomidou.mybatisplus.core.mapper.BaseMapper<?> mapper) {
        Long previous = TenantContext.get();
        try {
            TenantContext.set(tenantId);
            return mapper.selectCount(new LambdaQueryWrapper<>());
        } finally {
            if (previous == null) {
                TenantContext.clear();
            } else {
                TenantContext.set(previous);
            }
        }
    }

    private long storageMb(Long tenantId) {
        Long previous = TenantContext.get();
        try {
            TenantContext.set(tenantId);
            List<SysFile> files = fileMapper.selectList(new LambdaQueryWrapper<>());
            long bytes = files.stream().mapToLong(f -> f.getSize() == null ? 0 : f.getSize()).sum();
            return bytes / 1024 / 1024;
        } finally {
            if (previous == null) {
                TenantContext.clear();
            } else {
                TenantContext.set(previous);
            }
        }
    }

    public Map<String, Object> tenantDetail(Long id) {
        PlatformTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "租户不存在");
        }
        return tenantView(tenant);
    }

    @Transactional
    public Long createTenant(Map<String, Object> body) {
        String tenantCode = str(body.get("tenantCode"));
        if (!StringUtils.hasText(tenantCode)) {
            throw new BizException("单位编码不能为空");
        }
        Long exists = tenantMapper.selectCount(new LambdaQueryWrapper<PlatformTenant>()
                .eq(PlatformTenant::getTenantCode, tenantCode));
        if (exists > 0) {
            throw new BizException("单位编码已存在");
        }
        PlatformPlan plan = null;
        if (body.get("planId") != null) {
            plan = planMapper.selectById(((Number) body.get("planId")).longValue());
        }
        PlatformTenant tenant = new PlatformTenant();
        tenant.setTenantCode(tenantCode);
        tenant.setTenantName(str(body.get("tenantName")));
        tenant.setIndustry(str(body.getOrDefault("industry", "机关")));
        tenant.setContactName(str(body.get("contactName")));
        tenant.setContactPhone(str(body.get("contactPhone")));
        tenant.setPlanId(plan == null ? null : plan.getId());
        tenant.setStatus("ACTIVE");
        tenant.setSeatLimit(intValue(body.get("seatLimit"), plan == null ? 100 : plan.getSeatLimit()));
        tenant.setOrgLimit(intValue(body.get("orgLimit"), plan == null ? 20 : plan.getOrgLimit()));
        tenant.setStorageQuotaGb(intValue(body.get("storageQuotaGb"), plan == null ? 20 : plan.getStorageQuotaGb()));
        tenant.setSmsQuota(intValue(body.get("smsQuota"), plan == null ? 10000 : plan.getSmsQuota()));
        tenant.setApiQuota(intValue(body.get("apiQuota"), plan == null ? 100000 : plan.getApiQuota()));
        tenant.setExpireAt(body.get("expireAt") == null ? LocalDateTime.now().plusYears(1)
                : LocalDateTime.parse(String.valueOf(body.get("expireAt")).replace(" ", "T")));
        tenantMapper.insert(tenant);
        initTenant(tenant, str(body.getOrDefault("adminUsername", "admin")),
                str(body.getOrDefault("adminPassword", "Admin@123")), str(body.getOrDefault("adminRealName", "租户管理员")));
        return tenant.getId();
    }

    private void initTenant(PlatformTenant tenant, String adminUsername, String adminPassword, String adminRealName) {
        Long templateId = 1L;
        Map<Long, Long> menuIdMap = cloneMenus(templateId, tenant.getId());
        copyRolesAndMenus(templateId, tenant.getId(), menuIdMap);

        Long previous = TenantContext.get();
        try {
            TenantContext.set(tenant.getId());
            SysOrg root = new SysOrg();
            root.setParentId(0L);
            root.setOrgName(tenant.getTenantName());
            root.setOrgType("ORG");
            root.setSort(1);
            root.setStatus(1);
            orgMapper.insert(root);
            insertOrg(root.getId(), "一区", "AREA", 1, tenant.getId());
            insertOrg(root.getId(), "二区", "AREA", 2, tenant.getId());
            insertOrg(root.getId(), "三区", "AREA", 3, tenant.getId());
            insertOrg(root.getId(), "办公室", "DEPT", 4, tenant.getId());
            insertOrg(root.getId(), "后勤保障部", "DEPT", 5, tenant.getId());

            SysUser admin = new SysUser();
            admin.setUsername(adminUsername);
            admin.setPassword(passwordService.encode(StringUtils.hasText(adminPassword) ? adminPassword : "Admin@123"));
            admin.setRealName(adminRealName);
            admin.setOrgId(root.getId());
            admin.setAreaId(root.getId());
            admin.setDeptName("办公室");
            admin.setUserType("ADMIN");
            admin.setStatus(1);
            admin.setTwoFactorEnabled(0);
            admin.setFailedCount(0);
            userMapper.insert(admin);

            SysRole adminRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, "TENANT_ADMIN"));
            if (adminRole != null) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(admin.getId());
                ur.setRoleId(adminRole.getId());
                userRoleMapper.insert(ur);
            }

            paramMapper.insert(param(tenant.getId(), "unit_name", tenant.getTenantName(), "单位名称"));
            paramMapper.insert(param(tenant.getId(), "repair_phone", "010-88880119", "紧急报修电话"));
            paramMapper.insert(param(tenant.getId(), "reservation_cancel_minutes", "120", "预约取消截止（分钟）"));
            paramMapper.insert(param(tenant.getId(), "work_hour_start_node", "DISPATCH", "工时起算节点"));
            paramMapper.insert(param(tenant.getId(), "two_factor_enabled", "0", "双因素开关"));
            configMapper.insert(config(tenant.getId(), "STORAGE", "{\"driver\":\"LOCAL\"}"));
            configMapper.insert(config(tenant.getId(), "SSO", "{\"protocol\":\"NONE\"}"));
            configMapper.insert(config(tenant.getId(), "MESSAGE", "{\"channels\":{\"IN_APP\":true}}"));
        } finally {
            if (previous == null) {
                TenantContext.clear();
            } else {
                TenantContext.set(previous);
            }
        }
    }

    private void insertOrg(Long parentId, String name, String type, int sort, Long tenantId) {
        SysOrg org = new SysOrg();
        org.setParentId(parentId);
        org.setOrgName(name);
        org.setOrgType(type);
        org.setSort(sort);
        org.setStatus(1);
        orgMapper.insert(org);
    }

    private SysParam param(Long tenantId, String key, String value, String remark) {
        SysParam param = new SysParam();
        param.setParamKey(key);
        param.setParamValue(value);
        param.setRemark(remark);
        return param;
    }

    private SysConfig config(Long tenantId, String type, String json) {
        SysConfig config = new SysConfig();
        config.setConfigType(type);
        config.setConfigJson(json);
        config.setStatus(1);
        return config;
    }

    private Map<Long, Long> cloneMenus(Long templateTenantId, Long newTenantId) {
        Long previous = TenantContext.get();
        Map<Long, Long> idMap = new HashMap<>();
        try {
            TenantContext.set(templateTenantId);
            List<SysMenu> templates = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .orderByAsc(SysMenu::getId));
            TenantContext.set(newTenantId);
            for (SysMenu template : templates) {
                SysMenu menu = new SysMenu();
                menu.setParentId(0L);
                menu.setMenuName(template.getMenuName());
                menu.setPath(template.getPath());
                menu.setComponent(template.getComponent());
                menu.setIcon(template.getIcon());
                menu.setMenuType(template.getMenuType());
                menu.setPerms(template.getPerms());
                menu.setEndType(template.getEndType());
                menu.setSort(template.getSort());
                menu.setVisible(template.getVisible());
                menu.setStatus(template.getStatus());
                menuMapper.insert(menu);
                idMap.put(template.getId(), menu.getId());
            }
            for (SysMenu template : templates) {
                Long newId = idMap.get(template.getId());
                Long newParent = idMap.getOrDefault(template.getParentId(), 0L);
                SysMenu db = menuMapper.selectById(newId);
                if (db != null) {
                    db.setParentId(newParent);
                    menuMapper.updateById(db);
                }
            }
        } finally {
            if (previous == null) {
                TenantContext.clear();
            } else {
                TenantContext.set(previous);
            }
        }
        return idMap;
    }

    private void copyRolesAndMenus(Long templateTenantId, Long newTenantId, Map<Long, Long> menuIdMap) {
        Long previous = TenantContext.get();
        try {
            TenantContext.set(templateTenantId);
            List<SysRole> templateRoles = roleMapper.selectList(new LambdaQueryWrapper<>());
            Map<Long, List<Long>> templateRoleMenus = new HashMap<>();
            for (SysRole role : templateRoles) {
                templateRoleMenus.put(role.getId(), roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                                .eq(SysRoleMenu::getRoleId, role.getId()))
                        .stream().map(SysRoleMenu::getMenuId).toList());
            }
            TenantContext.set(newTenantId);
            for (String[] def : DEFAULT_ROLES) {
                SysRole template = templateRoles.stream().filter(r -> r.getRoleCode().equals(def[0])).findFirst().orElse(null);
                if (template == null) {
                    continue;
                }
                SysRole role = new SysRole();
                role.setRoleCode(template.getRoleCode());
                role.setRoleName(template.getRoleName());
                role.setDataScope(template.getDataScope());
                role.setStatus(1);
                role.setRemark(template.getRemark());
                roleMapper.insert(role);
                for (Long menuId : templateRoleMenus.getOrDefault(template.getId(), List.of())) {
                    Long newMenuId = menuIdMap.get(menuId);
                    if (newMenuId == null) {
                        continue;
                    }
                    SysRoleMenu rm = new SysRoleMenu();
                    rm.setRoleId(role.getId());
                    rm.setMenuId(newMenuId);
                    roleMenuMapper.insert(rm);
                }
            }
        } finally {
            if (previous == null) {
                TenantContext.clear();
            } else {
                TenantContext.set(previous);
            }
        }
    }

    public void updateTenant(Long id, Map<String, Object> body) {
        PlatformTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "租户不存在");
        }
        if (body.get("tenantName") != null) {
            tenant.setTenantName(str(body.get("tenantName")));
        }
        if (body.get("contactName") != null) {
            tenant.setContactName(str(body.get("contactName")));
        }
        if (body.get("contactPhone") != null) {
            tenant.setContactPhone(str(body.get("contactPhone")));
        }
        if (body.get("seatLimit") != null) {
            tenant.setSeatLimit(((Number) body.get("seatLimit")).intValue());
        }
        if (body.get("orgLimit") != null) {
            tenant.setOrgLimit(((Number) body.get("orgLimit")).intValue());
        }
        if (body.get("storageQuotaGb") != null) {
            tenant.setStorageQuotaGb(((Number) body.get("storageQuotaGb")).intValue());
        }
        if (body.get("planId") != null) {
            tenant.setPlanId(((Number) body.get("planId")).longValue());
        }
        tenantMapper.updateById(tenant);
    }

    public void changeStatus(Long id, String status, String remark) {
        PlatformTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "租户不存在");
        }
        tenant.setStatus(status);
        if ("SUSPENDED".equals(status) || "EXPIRED".equals(status)) {
            tokenService.clearTenantSessions(id);
        }
        if (StringUtils.hasText(remark)) {
            tenant.setRemark(remark);
        }
        tenantMapper.updateById(tenant);
    }

    public void renew(Long id, int months) {
        PlatformTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "租户不存在");
        }
        LocalDateTime base = tenant.getExpireAt() == null || tenant.getExpireAt().isBefore(LocalDateTime.now())
                ? LocalDateTime.now() : tenant.getExpireAt();
        tenant.setExpireAt(base.plusMonths(months));
        tenant.setStatus("ACTIVE");
        tenantMapper.updateById(tenant);
    }

    public List<PlatformPlan> plans() {
        return planMapper.selectList(new LambdaQueryWrapper<PlatformPlan>().orderByAsc(PlatformPlan::getId));
    }

    public Long savePlan(PlatformPlan plan) {
        if (plan.getId() == null) {
            plan.setStatus(1);
            planMapper.insert(plan);
        } else {
            planMapper.updateById(plan);
        }
        return plan.getId();
    }

    public void deletePlan(Long id) {
        Long tenants = tenantMapper.selectCount(new LambdaQueryWrapper<PlatformTenant>()
                .eq(PlatformTenant::getPlanId, id));
        if (tenants > 0) {
            throw new BizException("该套餐已被租户使用，不能删除");
        }
        planMapper.deleteById(id);
    }

    public PageResult<PlatformBill> bills(int page, int size, Long tenantId, String status) {
        LambdaQueryWrapper<PlatformBill> wrapper = new LambdaQueryWrapper<>();
        if (tenantId != null) {
            wrapper.eq(PlatformBill::getTenantId, tenantId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(PlatformBill::getStatus, status);
        }
        wrapper.orderByDesc(PlatformBill::getCreatedAt);
        Page<PlatformBill> result = billMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Transactional
    public int generateBills(Long tenantId, String period) {
        PlatformTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw new BizException("租户不存在");
        }
        PlatformPlan plan = tenant.getPlanId() == null ? null : planMapper.selectById(tenant.getPlanId());
        if (plan == null) {
            throw new BizException("租户未配置套餐");
        }
        Long exists = billMapper.selectCount(new LambdaQueryWrapper<PlatformBill>()
                .eq(PlatformBill::getTenantId, tenantId).eq(PlatformBill::getBillPeriod, period));
        if (exists > 0) {
            throw new BizException("该账期账单已生成");
        }
        int seatUsed = (int) countTenant(tenantId, userMapper);
        long storageMb = storageMb(tenantId);
        BigDecimal storageGb = BigDecimal.valueOf(storageMb).divide(BigDecimal.valueOf(1024), 0, RoundingMode.UP);
        PlatformBill seatBill = new PlatformBill();
        seatBill.setTenantId(tenantId);
        seatBill.setBillPeriod(period);
        seatBill.setItemType("SEAT");
        seatBill.setQuantity(BigDecimal.valueOf(seatUsed));
        seatBill.setUnitPrice(plan.getPricePerSeat());
        seatBill.setAmount(plan.getPricePerSeat().multiply(BigDecimal.valueOf(seatUsed)));
        seatBill.setStatus("UNPAID");
        seatBill.setRemark("按席位计费");
        billMapper.insert(seatBill);

        if (storageGb.compareTo(BigDecimal.ZERO) > 0) {
            PlatformBill storageBill = new PlatformBill();
            storageBill.setTenantId(tenantId);
            storageBill.setBillPeriod(period);
            storageBill.setItemType("STORAGE");
            storageBill.setQuantity(storageGb);
            storageBill.setUnitPrice(plan.getPricePerGb());
            storageBill.setAmount(plan.getPricePerGb().multiply(storageGb));
            storageBill.setStatus("UNPAID");
            storageBill.setRemark("按存储 GB 计费");
            billMapper.insert(storageBill);
        }
        return storageGb.compareTo(BigDecimal.ZERO) > 0 ? 2 : 1;
    }

    public void payBill(Long id) {
        PlatformBill bill = billMapper.selectById(id);
        if (bill == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "账单不存在");
        }
        bill.setStatus("PAID");
        bill.setPaidAt(LocalDateTime.now());
        billMapper.updateById(bill);
    }

    public List<PlatformAnnouncement> announcements() {
        return announcementMapper.selectList(new LambdaQueryWrapper<PlatformAnnouncement>()
                .orderByDesc(PlatformAnnouncement::getCreatedAt));
    }

    public Long saveAnnouncement(PlatformAnnouncement announcement) {
        if (!StringUtils.hasText(announcement.getStatus())) {
            announcement.setStatus("DRAFT");
        }
        if (announcement.getId() == null) {
            announcementMapper.insert(announcement);
        } else {
            announcementMapper.updateById(announcement);
        }
        return announcement.getId();
    }

    public void publishAnnouncement(Long id) {
        PlatformAnnouncement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        announcement.setStatus("PUBLISHED");
        announcement.setPublishAt(LocalDateTime.now());
        announcementMapper.updateById(announcement);
    }

    public void deleteAnnouncement(Long id) {
        announcementMapper.deleteById(id);
    }

    public PageResult<PlatformAudit> audits(int page, int size, Long tenantId) {
        LambdaQueryWrapper<PlatformAudit> wrapper = new LambdaQueryWrapper<>();
        if (tenantId != null) {
            wrapper.eq(PlatformAudit::getTargetTenantId, tenantId);
        }
        wrapper.orderByDesc(PlatformAudit::getCreatedAt);
        Page<PlatformAudit> result = auditMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public List<PlatformAdmin> accounts() {
        return adminMapper.selectList(new LambdaQueryWrapper<PlatformAdmin>().orderByAsc(PlatformAdmin::getId));
    }

    public Long saveAccount(PlatformAdmin admin, String rawPassword, boolean isNew) {
        if (isNew) {
            Long exists = adminMapper.selectCount(new LambdaQueryWrapper<PlatformAdmin>()
                    .eq(PlatformAdmin::getUsername, admin.getUsername()));
            if (exists > 0) {
                throw new BizException("平台账号已存在");
            }
            admin.setPassword(passwordService.encode(StringUtils.hasText(rawPassword) ? rawPassword : "Admin@123"));
            admin.setStatus(1);
            admin.setFailedCount(0);
            adminMapper.insert(admin);
        } else {
            PlatformAdmin db = adminMapper.selectById(admin.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
            }
            db.setRealName(admin.getRealName());
            db.setRoleCode(admin.getRoleCode());
            db.setStatus(admin.getStatus());
            if (StringUtils.hasText(rawPassword)) {
                db.setPassword(passwordService.encode(rawPassword));
            }
            adminMapper.updateById(db);
        }
        return admin.getId();
    }

    public void deleteAccount(Long id) {
        PlatformAdmin admin = adminMapper.selectById(id);
        if (admin != null && "PLATFORM_SUPER".equals(admin.getRoleCode())) {
            throw new BizException("超级管理员不可删除");
        }
        adminMapper.deleteById(id);
    }

    public Map<String, Object> dashboard() {
        List<PlatformTenant> tenants = tenantMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenantCount", tenants.size());
        result.put("activeCount", tenants.stream().filter(t -> "ACTIVE".equals(t.getStatus())).count());
        result.put("trialCount", tenants.stream().filter(t -> "TRIAL".equals(t.getStatus())).count());
        result.put("suspendedCount", tenants.stream().filter(t -> "SUSPENDED".equals(t.getStatus()) || "EXPIRED".equals(t.getStatus())).count());
        result.put("expiringCount", tenants.stream().filter(t -> t.getExpireAt() != null
                && t.getExpireAt().isBefore(LocalDateTime.now().plusDays(30))).count());
        long seatUsed = tenants.stream().mapToLong(t -> countTenant(t.getId(), userMapper)).sum();
        result.put("seatUsed", seatUsed);
        result.put("billsUnpaid", billMapper.selectCount(new LambdaQueryWrapper<PlatformBill>()
                .eq(PlatformBill::getStatus, "UNPAID")));
        result.put("tenants", tenants);
        return result;
    }

    public void audit(Long targetTenantId, String action, String result, String detail) {
        PlatformAudit audit = new PlatformAudit();
        audit.setPlatformUserId(com.gov.service.config.UserContext.getUserId());
        audit.setUsername(com.gov.service.config.UserContext.getUsername());
        audit.setAction(action);
        audit.setTargetTenantId(targetTenantId);
        audit.setResult(result);
        audit.setDetail(detail);
        auditMapper.insert(audit);
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private int intValue(Object value, int defaultValue) {
        return value == null ? defaultValue : ((Number) value).intValue();
    }
}
