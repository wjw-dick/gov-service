package com.gov.service.vehicle;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import com.gov.service.support.ApprovalService;
import com.gov.service.support.AuditService;
import com.gov.service.support.CodeService;
import com.gov.service.support.NotifyService;
import com.gov.service.workorder.WorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VehicleService {
    private final BizVehicleMapper vehicleMapper;
    private final BizVehicleApplicationMapper applicationMapper;
    private final BizVehiclePlanMapper planMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper workOrderLogMapper;
    private final SysUserMapper sysUserMapper;
    private final WorkOrderService workOrderService;
    private final ApprovalService approvalService;
    private final CodeService codeService;
    private final NotifyService notifyService;
    private final AuditService auditService;

    public VehicleService(BizVehicleMapper vehicleMapper, BizVehicleApplicationMapper applicationMapper,
                          BizVehiclePlanMapper planMapper, WorkOrderMapper workOrderMapper,
                          WorkOrderLogMapper workOrderLogMapper, SysUserMapper sysUserMapper,
                          WorkOrderService workOrderService, ApprovalService approvalService,
                          CodeService codeService, NotifyService notifyService, AuditService auditService) {
        this.vehicleMapper = vehicleMapper;
        this.applicationMapper = applicationMapper;
        this.planMapper = planMapper;
        this.workOrderMapper = workOrderMapper;
        this.workOrderLogMapper = workOrderLogMapper;
        this.sysUserMapper = sysUserMapper;
        this.workOrderService = workOrderService;
        this.approvalService = approvalService;
        this.codeService = codeService;
        this.notifyService = notifyService;
        this.auditService = auditService;
    }

    public List<BizVehicle> vehicles(String status) {
        return vehicleMapper.selectList(new LambdaQueryWrapper<BizVehicle>()
                .eq(StringUtils.hasText(status), BizVehicle::getStatus, status)
                .orderByAsc(BizVehicle::getId));
    }

    public Long saveVehicle(BizVehicle vehicle) {
        if (!StringUtils.hasText(vehicle.getPlateNo())) {
            throw new BizException("车牌号不能为空");
        }
        if (vehicle.getId() == null) {
            vehicle.setStatus(StringUtils.hasText(vehicle.getStatus()) ? vehicle.getStatus() : "IN_STOCK");
            vehicleMapper.insert(vehicle);
        } else {
            vehicleMapper.updateById(vehicle);
        }
        auditService.success("公务用车", "保存车辆", vehicle.getPlateNo());
        return vehicle.getId();
    }

    public void deleteVehicle(Long id) {
        vehicleMapper.deleteById(id);
    }

    @Transactional
    public BizVehicleApplication apply(Map<String, Object> body) {
        LoginUser user = UserContext.get();
        BizVehicleApplication application = new BizVehicleApplication();
        application.setApplicationNo(codeService.next("YC"));
        application.setUserId(user.getUserId());
        application.setUserName(user.getRealName());
        application.setDeptName(user.getDeptName());
        application.setStartPoint(str(body.get("startPoint")));
        application.setEndPoint(str(body.get("endPoint")));
        Object startTimeValue = body.get("startTime");
        if (startTimeValue == null || !StringUtils.hasText(String.valueOf(startTimeValue))) {
            throw new BizException("请选择用车时间");
        }
        try {
            application.setStartTime(LocalDateTime.parse(String.valueOf(startTimeValue).replace(" ", "T")));
        } catch (Exception e) {
            throw new BizException("用车时间格式不正确");
        }
        application.setDurationHours(body.get("durationHours") == null ? null
                : new java.math.BigDecimal(String.valueOf(body.get("durationHours"))));
        application.setPassengerCount(intValue(body.get("passengerCount"), 1));
        application.setCrossDay(intValue(body.get("crossDay"), 0));
        application.setReason(str(body.get("reason")));
        application.setPassengers(str(body.get("passengers")));
        application.setStatus("PENDING_APPROVAL");
        if (application.getPassengerCount() == null || application.getPassengerCount() <= 0) {
            throw new BizException("乘车人数必须大于 0");
        }

        WorkOrder order = new WorkOrder();
        order.setBusinessType("VEHICLE");
        order.setTitle(application.getStartPoint() + " → " + application.getEndPoint());
        order.setDescription(application.getReason());
        order.setAddress(application.getStartPoint());
        order.setApplicantPhone(str(body.get("applicantPhone")));
        workOrderService.create(order, "PENDING_APPROVAL");

        application.setWorkOrderId(order.getId());
        applicationMapper.insert(application);

        Map<String, Object> approver = approvalService.findApprover("DEPT_LEADER", user.getOrgId());
        application.setApproverId((Long) approver.get("id"));
        applicationMapper.updateById(application);
        approvalService.create("VEHICLE", application.getId(), order.getId(),
                "用车申请-" + user.getRealName(), (Long) approver.get("id"),
                String.valueOf(approver.get("name")), user.getRealName());
        return application;
    }

    public List<BizVehicleApplication> myApplications() {
        LoginUser user = UserContext.get();
        List<BizVehicleApplication> list = applicationMapper.selectList(new LambdaQueryWrapper<BizVehicleApplication>()
                .eq(BizVehicleApplication::getUserId, user.getUserId())
                .orderByDesc(BizVehicleApplication::getCreatedAt));
        for (BizVehicleApplication application : list) {
            if (application.getWorkOrderId() != null) {
                WorkOrder order = workOrderMapper.selectById(application.getWorkOrderId());
                if (order != null) {
                    application.setEvaluationScore(order.getEvaluationScore());
                }
            }
        }
        return list;
    }

    public PageResult<BizVehicleApplication> page(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<BizVehicleApplication> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizVehicleApplication::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizVehicleApplication::getApplicationNo, keyword)
                    .or().like(BizVehicleApplication::getUserName, keyword)
                    .or().like(BizVehicleApplication::getEndPoint, keyword));
        }
        wrapper.orderByDesc(BizVehicleApplication::getCreatedAt);
        Page<BizVehicleApplication> result = applicationMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public List<Map<String, Object>> approvals() {
        return approvalService.myTasks("VEHICLE");
    }

    public void approve(Long taskId, boolean approved, String remark) {
        approvalService.approve(taskId, approved, remark);
        auditService.success("公务用车", approved ? "审批通过" : "审批驳回", String.valueOf(taskId));
    }

    @Transactional
    public void dispatch(Long applicationId, Long vehicleId, Long driverId, String remark) {
        BizVehicleApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用车申请不存在");
        }
        if (!List.of("APPROVED", "PENDING_DISPATCH").contains(application.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "仅审批通过的申请可调度");
        }
        if (application.getPassengerCount() == null || application.getPassengerCount() <= 0) {
            throw new BizException("缺少乘车人信息，不得下发调度");
        }
        BizVehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            throw new BizException("车辆不存在");
        }
        int updated = vehicleMapper.update(null, new LambdaUpdateWrapper<BizVehicle>()
                .set(BizVehicle::getStatus, "IN_USE")
                .set(BizVehicle::getStatusLockAt, LocalDateTime.now())
                .eq(BizVehicle::getId, vehicleId)
                .eq(BizVehicle::getStatus, "IN_STOCK"));
        if (updated == 0) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "车辆已被占用或不可用，请选择其他车辆");
        }
        SysUser driver = driverId == null ? null : sysUserMapper.selectById(driverId);
        String driverName = driver == null ? vehicle.getDriverName() : driver.getRealName();

        application.setStatus("DISPATCHED");
        application.setVehicleId(vehicleId);
        application.setVehiclePlate(vehicle.getPlateNo());
        application.setDriverId(driverId == null ? vehicle.getDriverId() : driverId);
        application.setDriverName(driverName);
        application.setDispatchedAt(LocalDateTime.now());
        applicationMapper.updateById(application);

        BizVehiclePlan plan = new BizVehiclePlan();
        plan.setApplicationId(applicationId);
        plan.setVehicleId(vehicleId);
        plan.setDriverId(application.getDriverId());
        plan.setPlanStart(application.getStartTime());
        plan.setPlanEnd(application.getStartTime() == null ? null
                : application.getStartTime().plusHours(application.getDurationHours() == null
                ? 2 : application.getDurationHours().longValue()));
        plan.setStatus("DISPATCHED");
        planMapper.insert(plan);

        WorkOrder order = application.getWorkOrderId() == null ? null : workOrderMapper.selectById(application.getWorkOrderId());
        if (order != null) {
            String from = order.getStatus();
            order.setStatus("DISPATCHED");
            order.setAssigneeId(application.getDriverId());
            order.setAssigneeName(driverName);
            workOrderMapper.updateById(order);
            writeLog(order.getId(), "DISPATCH", from, "DISPATCHED", remark);
        }
        notifyService.send(application.getUserId(), "用车调度通知",
                "车辆 " + vehicle.getPlateNo() + "，司机 " + driverName, "VEHICLE", applicationId);
        if (application.getDriverId() != null) {
            notifyService.send(application.getDriverId(), "新的用车计划",
                    application.getStartPoint() + " → " + application.getEndPoint(), "VEHICLE", applicationId);
        }
    }

    public List<Map<String, Object>> plans() {
        LoginUser user = UserContext.get();
        LambdaQueryWrapper<BizVehiclePlan> wrapper = new LambdaQueryWrapper<BizVehiclePlan>()
                .orderByDesc(BizVehiclePlan::getCreatedAt);
        if (!user.getRoleCodes().contains("TENANT_ADMIN") && !user.getRoleCodes().contains("DISPATCHER")
                && !user.getRoleCodes().contains("VEHICLE_MANAGER")) {
            wrapper.eq(BizVehiclePlan::getDriverId, user.getUserId());
        }
        return planMapper.selectList(wrapper).stream().map(plan -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", plan.getId());
            map.put("applicationId", plan.getApplicationId());
            map.put("vehicleId", plan.getVehicleId());
            map.put("driverId", plan.getDriverId());
            map.put("planStart", plan.getPlanStart());
            map.put("planEnd", plan.getPlanEnd());
            map.put("status", plan.getStatus());
            BizVehicle vehicle = plan.getVehicleId() == null ? null : vehicleMapper.selectById(plan.getVehicleId());
            map.put("plateNo", vehicle == null ? null : vehicle.getPlateNo());
            BizVehicleApplication application = applicationMapper.selectById(plan.getApplicationId());
            if (application != null) {
                map.put("applicationNo", application.getApplicationNo());
                map.put("startPoint", application.getStartPoint());
                map.put("endPoint", application.getEndPoint());
                map.put("userName", application.getUserName());
                map.put("passengerCount", application.getPassengerCount());
            }
            return map;
        }).toList();
    }

    @Transactional
    public void driverAction(Long applicationId, String action) {
        BizVehicleApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用车申请不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        switch (action) {
            case "PICKUP" -> {
                application.setPickupAt(now);
                updatePlan(applicationId, "DISPATCHED");
                applicationMapper.updateById(application);
            }
            case "DEPART" -> {
                application.setDepartAt(now);
                application.setStatus("IN_USE");
                applicationMapper.updateById(application);
                updatePlan(applicationId, "IN_USE");
                updateWorkOrder(application.getWorkOrderId(), "PROCESSING", "出车");
            }
            case "RETURN" -> {
                application.setReturnAt(now);
                application.setStatus("RETURNED");
                applicationMapper.updateById(application);
                updatePlan(applicationId, "RETURNED");
                if (application.getVehicleId() != null) {
                    vehicleMapper.update(null, new LambdaUpdateWrapper<BizVehicle>()
                            .set(BizVehicle::getStatus, "IN_STOCK")
                            .set(BizVehicle::getStatusLockAt, null)
                            .eq(BizVehicle::getId, application.getVehicleId()));
                }
                updateWorkOrder(application.getWorkOrderId(), "COMPLETED", "还车");
            }
            default -> throw new BizException("未知操作");
        }
    }

    private void updatePlan(Long applicationId, String status) {
        planMapper.update(null, new LambdaUpdateWrapper<BizVehiclePlan>()
                .set(BizVehiclePlan::getStatus, status)
                .eq(BizVehiclePlan::getApplicationId, applicationId));
    }

    private void updateWorkOrder(Long orderId, String status, String remark) {
        if (orderId == null) {
            return;
        }
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        String from = order.getStatus();
        order.setStatus(status);
        workOrderMapper.updateById(order);
        writeLog(orderId, "DRIVER_" + status, from, status, remark);
        if ("COMPLETED".equals(status)) {
            notifyService.send(order.getApplicantId(), "用车已完成", "请对本次用车服务进行评价", "VEHICLE", orderId);
        }
    }

    public Map<String, Object> stats() {
        List<BizVehicleApplication> applications = applicationMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Long> byDept = new LinkedHashMap<>();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        Map<String, Long> byDriver = new LinkedHashMap<>();
        for (BizVehicleApplication app : applications) {
            byDept.merge(app.getDeptName() == null ? "未填写" : app.getDeptName(), 1L, Long::sum);
            byStatus.merge(app.getStatus(), 1L, Long::sum);
            if (app.getDriverName() != null) {
                byDriver.merge(app.getDriverName(), 1L, Long::sum);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", applications.size());
        result.put("byDept", byDept);
        result.put("byStatus", byStatus);
        result.put("byDriver", byDriver);
        result.put("records", applications);
        return result;
    }

    private void writeLog(Long orderId, String action, String from, String to, String remark) {
        WorkOrderLog log = new WorkOrderLog();
        log.setWorkOrderId(orderId);
        log.setAction(action);
        log.setFromStatus(from);
        log.setToStatus(to);
        log.setOperatorId(UserContext.getUserId());
        log.setOperatorName(UserContext.getRealName());
        log.setRemark(remark);
        workOrderLogMapper.insert(log);
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private int intValue(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean bool) {
            return bool ? 1 : 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
