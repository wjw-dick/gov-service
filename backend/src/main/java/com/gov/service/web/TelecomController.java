package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.telecom.TelecomService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class TelecomController {
    private final TelecomService telecomService;

    public TelecomController(TelecomService telecomService) {
        this.telecomService = telecomService;
    }

    @GetMapping("/telecom/applications")
    @RequirePerm("telecom:record")
    public Result<?> records(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) String keyword) {
        return Result.ok(telecomService.records(page, size, status, keyword));
    }

    @GetMapping("/telecom/approvals")
    @RequirePerm("telecom:approve")
    public Result<?> approvals() {
        return Result.ok(telecomService.approvals());
    }

    @PostMapping("/telecom/approvals/{taskId}")
    @RequirePerm("telecom:approve")
    public Result<Void> approve(@PathVariable Long taskId, @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.parseBoolean(String.valueOf(body.getOrDefault("approved", true)));
        telecomService.approve(taskId, approved,
                body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return Result.ok();
    }

    @GetMapping("/telecom/stats")
    @RequirePerm("telecom:stats")
    public Result<?> stats() {
        return Result.ok(telecomService.stats());
    }

    @PostMapping("/app/telecom/applications")
    public Result<?> apply(@RequestBody Map<String, Object> body) {
        return Result.ok(telecomService.apply(body));
    }

    @GetMapping("/app/telecom/applications")
    public Result<?> myApplications() {
        return Result.ok(telecomService.myApplications());
    }
}
