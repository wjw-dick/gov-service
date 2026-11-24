package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizHouseholdApplication;
import com.gov.service.domain.BizHouseholdItem;
import com.gov.service.household.HouseholdService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HouseholdController {
    private final HouseholdService householdService;

    public HouseholdController(HouseholdService householdService) {
        this.householdService = householdService;
    }

    @GetMapping("/household/items")
    @RequirePerm("household:item:manage")
    public Result<?> items() {
        return Result.ok(householdService.items());
    }

    @PostMapping("/household/items")
    @RequirePerm("household:item:manage")
    public Result<Long> createItem(@RequestBody BizHouseholdItem item) {
        item.setId(null);
        return Result.ok(householdService.saveItem(item));
    }

    @PutMapping("/household/items/{id}")
    @RequirePerm("household:item:manage")
    public Result<Long> updateItem(@PathVariable Long id, @RequestBody BizHouseholdItem item) {
        item.setId(id);
        return Result.ok(householdService.saveItem(item));
    }

    @DeleteMapping("/household/items/{id}")
    @RequirePerm("household:item:manage")
    public Result<Void> deleteItem(@PathVariable Long id) {
        householdService.deleteItem(id);
        return Result.ok();
    }

    @GetMapping("/household/applications")
    @RequirePerm("household:apply:list")
    public Result<?> applications(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String keyword) {
        return Result.ok(householdService.page(page, size, status, keyword));
    }

    @GetMapping("/household/approvals")
    @RequirePerm("household:approve")
    public Result<?> approvals() {
        return Result.ok(householdService.approvals());
    }

    @PostMapping("/household/approvals/{taskId}")
    @RequirePerm("household:approve")
    public Result<Void> approve(@PathVariable Long taskId, @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.parseBoolean(String.valueOf(body.getOrDefault("approved", true)));
        householdService.approve(taskId, approved,
                body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return Result.ok();
    }

    @GetMapping("/household/stats")
    @RequirePerm("household:stats")
    public Result<?> stats() {
        return Result.ok(householdService.stats());
    }

    @PostMapping("/household/applications/{id}/return")
    @RequirePerm("household:apply:list")
    public Result<Void> returnApplication(@PathVariable Long id) {
        householdService.returnApplication(id);
        return Result.ok();
    }

    @GetMapping("/app/household/items")
    public Result<?> appItems() {
        return Result.ok(householdService.items().stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == 1).toList());
    }

    @PostMapping("/app/household/applications")
    public Result<Long> createApplication(@RequestBody BizHouseholdApplication application) {
        application.setId(null);
        return Result.ok(householdService.createApplication(application));
    }

    @GetMapping("/app/household/applications")
    public Result<?> myApplications() {
        return Result.ok(householdService.myApplications());
    }
}
