package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizVehicle;
import com.gov.service.vehicle.VehicleService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping("/vehicles")
    @RequirePerm("vehicle:manage")
    public Result<?> vehicles(@RequestParam(required = false) String status) {
        return Result.ok(vehicleService.vehicles(status));
    }

    @PostMapping("/vehicles")
    @RequirePerm("vehicle:manage")
    public Result<Long> createVehicle(@RequestBody BizVehicle vehicle) {
        vehicle.setId(null);
        return Result.ok(vehicleService.saveVehicle(vehicle));
    }

    @PutMapping("/vehicles/{id}")
    @RequirePerm("vehicle:manage")
    public Result<Long> updateVehicle(@PathVariable Long id, @RequestBody BizVehicle vehicle) {
        vehicle.setId(id);
        return Result.ok(vehicleService.saveVehicle(vehicle));
    }

    @DeleteMapping("/vehicles/{id}")
    @RequirePerm("vehicle:manage")
    public Result<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return Result.ok();
    }

    @GetMapping("/vehicle/applications")
    @RequirePerm("vehicle:apply:list")
    public Result<?> applications(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String keyword) {
        return Result.ok(vehicleService.page(page, size, status, keyword));
    }

    @GetMapping("/vehicle/approvals")
    @RequirePerm("vehicle:approve")
    public Result<?> approvals() {
        return Result.ok(vehicleService.approvals());
    }

    @PostMapping("/vehicle/approvals/{taskId}")
    @RequirePerm("vehicle:approve")
    public Result<Void> approve(@PathVariable Long taskId, @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.parseBoolean(String.valueOf(body.getOrDefault("approved", true)));
        vehicleService.approve(taskId, approved,
                body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return Result.ok();
    }

    @PostMapping("/vehicle/dispatch")
    @RequirePerm("vehicle:dispatch")
    public Result<Void> dispatch(@RequestBody Map<String, Object> body) {
        vehicleService.dispatch(((Number) body.get("applicationId")).longValue(),
                ((Number) body.get("vehicleId")).longValue(),
                body.get("driverId") == null ? null : ((Number) body.get("driverId")).longValue(),
                body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return Result.ok();
    }

    @GetMapping("/vehicle/plans")
    @RequirePerm("vehicle:plan")
    public Result<?> plans() {
        return Result.ok(vehicleService.plans());
    }

    @PostMapping("/vehicle/plans/{applicationId}/action")
    @RequirePerm("vehicle:plan")
    public Result<Void> driverAction(@PathVariable Long applicationId, @RequestBody Map<String, Object> body) {
        vehicleService.driverAction(applicationId, String.valueOf(body.get("action")));
        return Result.ok();
    }

    @GetMapping("/vehicle/stats")
    @RequirePerm("vehicle:stats")
    public Result<?> stats() {
        return Result.ok(vehicleService.stats());
    }

    @GetMapping("/app/vehicle/applications")
    public Result<?> myApplications() {
        return Result.ok(vehicleService.myApplications());
    }

    @PostMapping("/app/vehicle/applications")
    public Result<?> apply(@RequestBody Map<String, Object> body) {
        return Result.ok(vehicleService.apply(body));
    }
}
