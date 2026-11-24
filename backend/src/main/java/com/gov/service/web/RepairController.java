package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizRepairArea;
import com.gov.service.domain.BizRepairStaff;
import com.gov.service.domain.BizRepairTeam;
import com.gov.service.domain.WorkOrder;
import com.gov.service.repair.RepairService;
import com.gov.service.workorder.WorkOrderService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class RepairController {
    private final RepairService repairService;
    private final WorkOrderService workOrderService;

    public RepairController(RepairService repairService, WorkOrderService workOrderService) {
        this.repairService = repairService;
        this.workOrderService = workOrderService;
    }

    @GetMapping("/repair/areas")
    @RequirePerm("repair:area:manage")
    public Result<?> areas() {
        return Result.ok(repairService.areaTree());
    }

    @PostMapping("/repair/areas")
    @RequirePerm("repair:area:manage")
    public Result<Long> createArea(@RequestBody BizRepairArea area) {
        area.setId(null);
        return Result.ok(repairService.saveArea(area));
    }

    @PutMapping("/repair/areas/{id}")
    @RequirePerm("repair:area:manage")
    public Result<Long> updateArea(@PathVariable Long id, @RequestBody BizRepairArea area) {
        area.setId(id);
        return Result.ok(repairService.saveArea(area));
    }

    @DeleteMapping("/repair/areas/{id}")
    @RequirePerm("repair:area:manage")
    public Result<Void> deleteArea(@PathVariable Long id) {
        repairService.deleteArea(id);
        return Result.ok();
    }

    @GetMapping("/repair/teams")
    @RequirePerm("repair:team:manage")
    public Result<?> teams() {
        return Result.ok(repairService.teams());
    }

    @PostMapping("/repair/teams")
    @RequirePerm("repair:team:manage")
    public Result<Long> createTeam(@RequestBody BizRepairTeam team) {
        team.setId(null);
        return Result.ok(repairService.saveTeam(team));
    }

    @PutMapping("/repair/teams/{id}")
    @RequirePerm("repair:team:manage")
    public Result<Long> updateTeam(@PathVariable Long id, @RequestBody BizRepairTeam team) {
        team.setId(id);
        return Result.ok(repairService.saveTeam(team));
    }

    @DeleteMapping("/repair/teams/{id}")
    @RequirePerm("repair:team:manage")
    public Result<Void> deleteTeam(@PathVariable Long id) {
        repairService.deleteTeam(id);
        return Result.ok();
    }

    @GetMapping("/repair/staff")
    @RequirePerm("repair:team:manage")
    public Result<?> staff() {
        return Result.ok(repairService.staff());
    }

    @PostMapping("/repair/staff")
    @RequirePerm("repair:team:manage")
    public Result<Long> createStaff(@RequestBody BizRepairStaff staff) {
        staff.setId(null);
        return Result.ok(repairService.saveStaff(staff));
    }

    @PutMapping("/repair/staff/{id}")
    @RequirePerm("repair:team:manage")
    public Result<Long> updateStaff(@PathVariable Long id, @RequestBody BizRepairStaff staff) {
        staff.setId(id);
        return Result.ok(repairService.saveStaff(staff));
    }

    @DeleteMapping("/repair/staff/{id}")
    @RequirePerm("repair:team:manage")
    public Result<Void> deleteStaff(@PathVariable Long id) {
        repairService.deleteStaff(id);
        return Result.ok();
    }

    @GetMapping("/repair/orders")
    @RequirePerm("repair:order:list")
    public Result<?> orders(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String mine,
                            @RequestParam(required = false) String assigned,
                            @RequestParam(required = false) Long areaId) {
        return Result.ok(workOrderService.page(page, size, "REPAIR", status, keyword, null, areaId, mine, assigned));
    }

    @GetMapping("/repair/monitor")
    @RequirePerm("repair:monitor")
    public Result<?> monitor(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String source,
                             @RequestParam(required = false) Long areaId) {
        return Result.ok(workOrderService.page(page, size, null, status, keyword, source, areaId, null, null));
    }

    @GetMapping("/repair/hours")
    @RequirePerm("repair:hours")
    public Result<?> hours() {
        return Result.ok(repairService.hours());
    }

    @PostMapping("/repair/supplement")
    @RequirePerm("repair:supplement")
    public Result<?> supplement(@RequestBody Map<String, Object> body) {
        WorkOrder order = toOrder(body);
        String source = body.get("source") == null ? "SUPPLEMENT" : String.valueOf(body.get("source"));
        return Result.ok(repairService.supplement(order, source));
    }

    @GetMapping("/repair/supplements")
    @RequirePerm("repair:supplement")
    public Result<?> supplements() {
        return Result.ok(repairService.mySupplements());
    }

    @PostMapping("/app/repair")
    public Result<?> apply(@RequestBody Map<String, Object> body) {
        return Result.ok(repairService.apply(toOrder(body)));
    }

    private WorkOrder toOrder(Map<String, Object> body) {
        WorkOrder order = new WorkOrder();
        if (body.get("title") != null) {
            order.setTitle(String.valueOf(body.get("title")));
        }
        if (body.get("description") != null) {
            order.setDescription(String.valueOf(body.get("description")));
        }
        if (body.get("areaId") != null) {
            order.setAreaId(((Number) body.get("areaId")).longValue());
        }
        if (body.get("areaName") != null) {
            order.setAreaName(String.valueOf(body.get("areaName")));
        }
        if (body.get("address") != null) {
            order.setAddress(String.valueOf(body.get("address")));
        }
        if (body.get("repairType") != null) {
            order.setRepairType(String.valueOf(body.get("repairType")));
        }
        if (body.get("images") != null) {
            order.setImages(String.valueOf(body.get("images")));
        }
        if (body.get("applicantName") != null) {
            order.setApplicantName(String.valueOf(body.get("applicantName")));
        }
        if (body.get("applicantPhone") != null) {
            order.setApplicantPhone(String.valueOf(body.get("applicantPhone")));
        }
        if (body.get("priority") != null) {
            order.setPriority(String.valueOf(body.get("priority")));
        }
        return order;
    }
}
