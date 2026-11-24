package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizInspectionArea;
import com.gov.service.domain.BizInspectionStaff;
import com.gov.service.inspection.InspectionService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class InspectionController {
    private final InspectionService inspectionService;

    public InspectionController(InspectionService inspectionService) {
        this.inspectionService = inspectionService;
    }

    @GetMapping("/inspection/areas")
    @RequirePerm("inspection:area:manage")
    public Result<?> areas() {
        return Result.ok(inspectionService.areas());
    }

    @PostMapping("/inspection/areas")
    @RequirePerm("inspection:area:manage")
    public Result<Long> createArea(@RequestBody BizInspectionArea area) {
        area.setId(null);
        return Result.ok(inspectionService.saveArea(area));
    }

    @PutMapping("/inspection/areas/{id}")
    @RequirePerm("inspection:area:manage")
    public Result<Long> updateArea(@PathVariable Long id, @RequestBody BizInspectionArea area) {
        area.setId(id);
        return Result.ok(inspectionService.saveArea(area));
    }

    @DeleteMapping("/inspection/areas/{id}")
    @RequirePerm("inspection:area:manage")
    public Result<Void> deleteArea(@PathVariable Long id) {
        inspectionService.deleteArea(id);
        return Result.ok();
    }

    @GetMapping("/inspection/staff")
    @RequirePerm("inspection:staff:manage")
    public Result<?> staff() {
        return Result.ok(inspectionService.staff());
    }

    @PostMapping("/inspection/staff")
    @RequirePerm("inspection:staff:manage")
    public Result<Long> createStaff(@RequestBody BizInspectionStaff staff) {
        staff.setId(null);
        return Result.ok(inspectionService.saveStaff(staff));
    }

    @PutMapping("/inspection/staff/{id}")
    @RequirePerm("inspection:staff:manage")
    public Result<Long> updateStaff(@PathVariable Long id, @RequestBody BizInspectionStaff staff) {
        staff.setId(id);
        return Result.ok(inspectionService.saveStaff(staff));
    }

    @DeleteMapping("/inspection/staff/{id}")
    @RequirePerm("inspection:staff:manage")
    public Result<Void> deleteStaff(@PathVariable Long id) {
        inspectionService.deleteStaff(id);
        return Result.ok();
    }

    @GetMapping("/inspection/applications")
    @RequirePerm("inspection:apply:list")
    public Result<?> applications(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String keyword) {
        return Result.ok(inspectionService.page(page, size, status, keyword));
    }

    @PostMapping("/inspection/applications/{id}/assign")
    @RequirePerm("inspection:order")
    public Result<Void> assign(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        inspectionService.assign(id, ((Number) body.get("assigneeId")).longValue());
        return Result.ok();
    }

    @PostMapping("/inspection/applications/{id}/complete")
    @RequirePerm("inspection:order")
    public Result<Void> complete(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        inspectionService.complete(id, body.get("result") == null ? null : String.valueOf(body.get("result")));
        return Result.ok();
    }

    @GetMapping("/inspection/orders")
    @RequirePerm("inspection:order")
    public Result<?> orders() {
        return Result.ok(inspectionService.assignedOrders());
    }

    @GetMapping("/app/inspection/applications")
    public Result<?> myApplications() {
        return Result.ok(inspectionService.myApplications());
    }

    @PostMapping("/app/inspection/applications")
    public Result<?> apply(@RequestBody Map<String, Object> body) {
        return Result.ok(inspectionService.apply(body));
    }
}
