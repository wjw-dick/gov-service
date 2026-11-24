package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.PlatformAdmin;
import com.gov.service.domain.PlatformAnnouncement;
import com.gov.service.domain.PlatformBill;
import com.gov.service.domain.PlatformPlan;
import com.gov.service.platform.PlatformService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/platform")
public class PlatformController {
    private final PlatformService platformService;

    public PlatformController(PlatformService platformService) {
        this.platformService = platformService;
    }

    @GetMapping("/dashboard")
    @RequirePerm("platform:tenant:list")
    public Result<?> dashboard() {
        return Result.ok(platformService.dashboard());
    }

    @GetMapping("/tenants")
    @RequirePerm("platform:tenant:list")
    public Result<?> tenants(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String status) {
        return Result.ok(platformService.tenants(page, size, keyword, status));
    }

    @GetMapping("/tenants/{id}")
    @RequirePerm("platform:tenant:list")
    public Result<?> tenant(@PathVariable Long id) {
        return Result.ok(platformService.tenantDetail(id));
    }

    @PostMapping("/tenants")
    @RequirePerm("platform:tenant:create")
    public Result<Long> createTenant(@RequestBody Map<String, Object> body) {
        Long id = platformService.createTenant(body);
        platformService.audit(id, "开通租户", "SUCCESS", "单位编码：" + body.get("tenantCode"));
        return Result.ok(id);
    }

    @PutMapping("/tenants/{id}")
    @RequirePerm("platform:tenant:update")
    public Result<Void> updateTenant(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        platformService.updateTenant(id, body);
        platformService.audit(id, "编辑租户", "SUCCESS", null);
        return Result.ok();
    }

    @PutMapping("/tenants/{id}/status")
    @RequirePerm("platform:tenant:update")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String status = String.valueOf(body.get("status"));
        platformService.changeStatus(id, status, body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        platformService.audit(id, "变更租户状态：" + status, "SUCCESS", null);
        return Result.ok();
    }

    @PostMapping("/tenants/{id}/renew")
    @RequirePerm("platform:tenant:update")
    public Result<Void> renew(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        int months = body.get("months") == null ? 12 : ((Number) body.get("months")).intValue();
        platformService.renew(id, months);
        platformService.audit(id, "租户续期", "SUCCESS", months + " 个月");
        return Result.ok();
    }

    @DeleteMapping("/tenants/{id}")
    @RequirePerm("platform:tenant:update")
    public Result<Void> deleteTenant(@PathVariable Long id) {
        platformService.changeStatus(id, "EXPIRED", "租户归档");
        platformService.audit(id, "归档租户", "SUCCESS", "数据保留 90 天");
        return Result.ok();
    }

    @GetMapping("/plans")
    @RequirePerm("platform:plan:list")
    public Result<?> plans() {
        return Result.ok(platformService.plans());
    }

    @PostMapping("/plans")
    @RequirePerm("platform:plan:create")
    public Result<Long> createPlan(@RequestBody PlatformPlan plan) {
        Long id = platformService.savePlan(plan);
        platformService.audit(null, "新增套餐", "SUCCESS", plan.getPlanName());
        return Result.ok(id);
    }

    @PutMapping("/plans/{id}")
    @RequirePerm("platform:plan:update")
    public Result<Long> updatePlan(@PathVariable Long id, @RequestBody PlatformPlan plan) {
        plan.setId(id);
        Long result = platformService.savePlan(plan);
        platformService.audit(null, "编辑套餐", "SUCCESS", plan.getPlanName());
        return Result.ok(result);
    }

    @DeleteMapping("/plans/{id}")
    @RequirePerm("platform:plan:delete")
    public Result<Void> deletePlan(@PathVariable Long id) {
        platformService.deletePlan(id);
        platformService.audit(null, "删除套餐", "SUCCESS", String.valueOf(id));
        return Result.ok();
    }

    @GetMapping("/bills")
    @RequirePerm("platform:bill:list")
    public Result<?> bills(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) Long tenantId,
                           @RequestParam(required = false) String status) {
        return Result.ok(platformService.bills(page, size, tenantId, status));
    }

    @PostMapping("/bills/generate")
    @RequirePerm("platform:bill:create")
    public Result<Integer> generateBills(@RequestBody Map<String, Object> body) {
        Long tenantId = ((Number) body.get("tenantId")).longValue();
        String period = String.valueOf(body.get("period"));
        int count = platformService.generateBills(tenantId, period);
        platformService.audit(tenantId, "生成账单", "SUCCESS", period);
        return Result.ok(count);
    }

    @PostMapping("/bills/{id}/pay")
    @RequirePerm("platform:bill:pay")
    public Result<Void> payBill(@PathVariable Long id) {
        platformService.payBill(id);
        return Result.ok();
    }

    @GetMapping("/bills/export")
    @RequirePerm("platform:bill:export")
    public ResponseEntity<byte[]> exportBills(@RequestParam(required = false) Long tenantId,
                                              @RequestParam(required = false) String status) {
        List<PlatformBill> bills = platformService.bills(1, 1000, tenantId, status).getRecords();
        StringBuilder csv = new StringBuilder("\uFEFF租户ID,账期,计费项,数量,单价,金额,状态\n");
        for (PlatformBill bill : bills) {
            csv.append(bill.getTenantId()).append(',')
                    .append(bill.getBillPeriod()).append(',')
                    .append(bill.getItemType()).append(',')
                    .append(bill.getQuantity()).append(',')
                    .append(bill.getUnitPrice()).append(',')
                    .append(bill.getAmount()).append(',')
                    .append(bill.getStatus()).append('\n');
        }
        return csvResponse(csv.toString(), "platform-bills.csv");
    }

    @GetMapping("/announcements")
    @RequirePerm("platform:notice:list")
    public Result<?> announcements() {
        return Result.ok(platformService.announcements());
    }

    @PostMapping("/announcements")
    @RequirePerm("platform:notice:create")
    public Result<Long> createAnnouncement(@RequestBody PlatformAnnouncement announcement) {
        return Result.ok(platformService.saveAnnouncement(announcement));
    }

    @PutMapping("/announcements/{id}")
    @RequirePerm("platform:notice:update")
    public Result<Long> updateAnnouncement(@PathVariable Long id, @RequestBody PlatformAnnouncement announcement) {
        announcement.setId(id);
        return Result.ok(platformService.saveAnnouncement(announcement));
    }

    @PostMapping("/announcements/{id}/publish")
    @RequirePerm("platform:notice:update")
    public Result<Void> publishAnnouncement(@PathVariable Long id) {
        platformService.publishAnnouncement(id);
        return Result.ok();
    }

    @DeleteMapping("/announcements/{id}")
    @RequirePerm("platform:notice:delete")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        platformService.deleteAnnouncement(id);
        return Result.ok();
    }

    @GetMapping("/audits")
    @RequirePerm("platform:audit:list")
    public Result<?> audits(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) Long tenantId) {
        return Result.ok(platformService.audits(page, size, tenantId));
    }

    @GetMapping("/accounts")
    @RequirePerm("platform:account:list")
    public Result<?> accounts() {
        return Result.ok(platformService.accounts());
    }

    @PostMapping("/accounts")
    @RequirePerm("platform:account:create")
    public Result<Long> createAccount(@RequestBody Map<String, Object> body) {
        PlatformAdmin admin = new PlatformAdmin();
        admin.setUsername(String.valueOf(body.get("username")));
        admin.setRealName(body.get("realName") == null ? null : String.valueOf(body.get("realName")));
        admin.setRoleCode(body.get("roleCode") == null ? "PLATFORM_OPS" : String.valueOf(body.get("roleCode")));
        String password = body.get("password") == null ? null : String.valueOf(body.get("password"));
        return Result.ok(platformService.saveAccount(admin, password, true));
    }

    @PutMapping("/accounts/{id}")
    @RequirePerm("platform:account:update")
    public Result<Long> updateAccount(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        PlatformAdmin admin = new PlatformAdmin();
        admin.setId(id);
        admin.setRealName(body.get("realName") == null ? null : String.valueOf(body.get("realName")));
        admin.setRoleCode(body.get("roleCode") == null ? "PLATFORM_OPS" : String.valueOf(body.get("roleCode")));
        admin.setStatus(body.get("status") == null ? 1 : ((Number) body.get("status")).intValue());
        String password = body.get("password") == null ? null : String.valueOf(body.get("password"));
        return Result.ok(platformService.saveAccount(admin, password, false));
    }

    @DeleteMapping("/accounts/{id}")
    @RequirePerm("platform:account:update")
    public Result<Void> deleteAccount(@PathVariable Long id) {
        platformService.deleteAccount(id);
        return Result.ok();
    }

    @GetMapping("/usage/{tenantId}")
    @RequirePerm("platform:tenant:list")
    public Result<?> usage(@PathVariable Long tenantId) {
        Map<String, Object> detail = platformService.tenantDetail(tenantId);
        Map<String, Object> usage = new LinkedHashMap<>();
        usage.put("seatUsed", detail.get("seatUsed"));
        usage.put("seatLimit", detail.get("seatLimit"));
        usage.put("orgUsed", detail.get("orgUsed"));
        usage.put("orgLimit", detail.get("orgLimit"));
        usage.put("storageMb", detail.get("storageMb"));
        usage.put("storageQuotaGb", detail.get("storageQuotaGb"));
        return Result.ok(usage);
    }

    private ResponseEntity<byte[]> csvResponse(String content, String filename) {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
