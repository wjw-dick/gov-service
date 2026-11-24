package com.gov.service.web;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizInspectionApplication;
import com.gov.service.domain.BizVehicleApplication;
import com.gov.service.domain.WorkOrder;
import com.gov.service.mapper.BizInspectionApplicationMapper;
import com.gov.service.mapper.BizVehicleApplicationMapper;
import com.gov.service.workorder.WorkOrderService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/workorders")
public class WorkOrderController {
    private final WorkOrderService workOrderService;
    private final BizVehicleApplicationMapper vehicleApplicationMapper;
    private final BizInspectionApplicationMapper inspectionApplicationMapper;

    public WorkOrderController(WorkOrderService workOrderService,
                               BizVehicleApplicationMapper vehicleApplicationMapper,
                               BizInspectionApplicationMapper inspectionApplicationMapper) {
        this.workOrderService = workOrderService;
        this.vehicleApplicationMapper = vehicleApplicationMapper;
        this.inspectionApplicationMapper = inspectionApplicationMapper;
    }

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String businessType,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String source,
                          @RequestParam(required = false) Long areaId,
                          @RequestParam(required = false) String mine,
                          @RequestParam(required = false) String assigned) {
        return Result.ok(workOrderService.page(page, size, businessType, status, keyword, source, areaId, mine, assigned));
    }

    @GetMapping("/monitor")
    @RequirePerm("workorder:monitor")
    public Result<?> monitor(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String businessType,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String source,
                             @RequestParam(required = false) Long areaId) {
        return Result.ok(workOrderService.page(page, size, businessType, status, keyword, source, areaId, null, null));
    }

    @GetMapping("/summary")
    public Result<?> summary() {
        return Result.ok(workOrderService.summary());
    }

    @GetMapping("/hours")
    public Result<?> hours() {
        return Result.ok(workOrderService.hourStats(null, null));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        WorkOrder order = workOrderService.detail(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("order", order);
        result.put("logs", workOrderService.logs(id));
        if ("VEHICLE".equals(order.getBusinessType())) {
            result.put("vehicleApplication", vehicleApplicationMapper.selectOne(
                    new LambdaQueryWrapper<BizVehicleApplication>().eq(BizVehicleApplication::getWorkOrderId, id)));
        }
        if ("INSPECTION".equals(order.getBusinessType())) {
            result.put("inspectionApplication", inspectionApplicationMapper.selectOne(
                    new LambdaQueryWrapper<BizInspectionApplication>().eq(BizInspectionApplication::getWorkOrderId, id)));
        }
        return Result.ok(result);
    }

    @PostMapping("/{id}/dispatch")
    public Result<Void> dispatch(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        workOrderService.dispatch(id, longValue(body.get("assigneeId")), longValue(body.get("teamId")),
                stringValue(body.get("remark")));
        return Result.ok();
    }

    @PostMapping("/batch-dispatch")
    public Result<?> batchDispatch(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Number> rawIds = (List<Number>) body.get("ids");
        List<Long> ids = rawIds == null ? List.of() : rawIds.stream().map(Number::longValue).toList();
        return Result.ok(workOrderService.batchDispatch(ids, longValue(body.get("assigneeId")),
                longValue(body.get("teamId")), stringValue(body.get("remark"))));
    }

    @PostMapping("/{id}/transfer")
    public Result<Void> transfer(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long assigneeId = longValue(body.get("assigneeId"));
        if (assigneeId == null) {
            return Result.fail(40000, "请选择转单人员");
        }
        workOrderService.transfer(id, assigneeId, stringValue(body.get("remark")));
        return Result.ok();
    }

    @PostMapping("/{id}/suspend")
    public Result<Void> suspend(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        workOrderService.suspend(id, stringValue(body.get("reason")));
        return Result.ok();
    }

    @PostMapping("/{id}/resume")
    public Result<Void> resume(@PathVariable Long id) {
        workOrderService.resume(id);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BigDecimal hours = body.get("workHours") == null ? null : new BigDecimal(String.valueOf(body.get("workHours")));
        workOrderService.complete(id, stringValue(body.get("result")), hours);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        workOrderService.cancel(id, stringValue(body.get("reason")));
        return Result.ok();
    }

    @PostMapping("/{id}/evaluate")
    public Result<Void> evaluate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        int score = ((Number) body.getOrDefault("score", 5)).intValue();
        workOrderService.evaluate(id, score, stringValue(body.get("content")));
        return Result.ok();
    }

    private Long longValue(Object value) {
        if (value == null || "".equals(value)) {
            return null;
        }
        return ((Number) value).longValue();
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
