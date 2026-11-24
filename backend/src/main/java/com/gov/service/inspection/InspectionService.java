package com.gov.service.inspection;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.BizInspectionApplication;
import com.gov.service.domain.BizInspectionArea;
import com.gov.service.domain.BizInspectionStaff;
import com.gov.service.domain.SysUser;
import com.gov.service.domain.WorkOrder;
import com.gov.service.domain.WorkOrderLog;
import com.gov.service.mapper.*;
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
public class InspectionService {
    private final BizInspectionAreaMapper areaMapper;
    private final BizInspectionStaffMapper staffMapper;
    private final BizInspectionApplicationMapper applicationMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper logMapper;
    private final SysUserMapper sysUserMapper;
    private final WorkOrderService workOrderService;
    private final CodeService codeService;
    private final NotifyService notifyService;
    private final AuditService auditService;

    public InspectionService(BizInspectionAreaMapper areaMapper, BizInspectionStaffMapper staffMapper,
                             BizInspectionApplicationMapper applicationMapper, WorkOrderMapper workOrderMapper,
                             WorkOrderLogMapper logMapper, SysUserMapper sysUserMapper,
                             WorkOrderService workOrderService, CodeService codeService,
                             NotifyService notifyService, AuditService auditService) {
        this.areaMapper = areaMapper;
        this.staffMapper = staffMapper;
        this.applicationMapper = applicationMapper;
        this.workOrderMapper = workOrderMapper;
        this.logMapper = logMapper;
        this.sysUserMapper = sysUserMapper;
        this.workOrderService = workOrderService;
        this.codeService = codeService;
        this.notifyService = notifyService;
        this.auditService = auditService;
    }

    public List<BizInspectionArea> areas() {
        return areaMapper.selectList(new LambdaQueryWrapper<BizInspectionArea>().orderByAsc(BizInspectionArea::getId));
    }

    public Long saveArea(BizInspectionArea area) {
        if (area.getId() == null) {
            area.setStatus(1);
            areaMapper.insert(area);
        } else {
            areaMapper.updateById(area);
        }
        return area.getId();
    }

    public void deleteArea(Long id) {
        areaMapper.deleteById(id);
    }

    public List<Map<String, Object>> staff() {
        return staffMapper.selectList(new LambdaQueryWrapper<BizInspectionStaff>()
                        .orderByAsc(BizInspectionStaff::getId))
                .stream().map(staff -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", staff.getId());
                    map.put("userId", staff.getUserId());
                    map.put("userName", staff.getUserName());
                    map.put("areaId", staff.getAreaId());
                    map.put("status", staff.getStatus());
                    BizInspectionArea area = staff.getAreaId() == null ? null : areaMapper.selectById(staff.getAreaId());
                    map.put("areaName", area == null ? null : area.getAreaName());
                    return map;
                }).toList();
    }

    public Long saveStaff(BizInspectionStaff staff) {
        if (staff.getId() == null) {
            staff.setStatus(1);
            staffMapper.insert(staff);
        } else {
            staffMapper.updateById(staff);
        }
        return staff.getId();
    }

    public void deleteStaff(Long id) {
        staffMapper.deleteById(id);
    }

    @Transactional
    public Map<String, Object> apply(Map<String, Object> body) {
        LoginUser user = UserContext.get();
        String applyType = body.get("applyType") == null ? "INSPECTION" : String.valueOf(body.get("applyType"));
        String plateNo = body.get("plateNo") == null ? null : String.valueOf(body.get("plateNo"));
        BizInspectionApplication application = new BizInspectionApplication();
        application.setApplicationNo(codeService.next("WJ"));
        application.setUserId(user.getUserId());
        application.setUserName(user.getRealName());
        application.setApplyType(applyType);
        application.setPlateNo(plateNo);
        application.setDescription(body.get("description") == null ? null : String.valueOf(body.get("description")));
        application.setImages(body.get("images") == null ? null : String.valueOf(body.get("images")));
        application.setAreaId(body.get("areaId") == null ? null : ((Number) body.get("areaId")).longValue());
        application.setStatus("PENDING_DISPATCH");

        WorkOrder order = new WorkOrder();
        order.setBusinessType("INSPECTION");
        order.setTitle(("REPAIR".equals(applyType) ? "车辆维修-" : "车辆代检-") + (plateNo == null ? "" : plateNo));
        order.setDescription(application.getDescription());
        order.setImages(application.getImages());
        order.setAreaId(application.getAreaId());
        if (application.getAreaId() != null) {
            BizInspectionArea area = areaMapper.selectById(application.getAreaId());
            order.setAreaName(area == null ? null : area.getAreaName());
        }
        workOrderService.create(order, "PENDING_DISPATCH");
        application.setWorkOrderId(order.getId());
        applicationMapper.insert(application);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("application", application);
        result.put("workOrder", order);
        return result;
    }

    public List<BizInspectionApplication> myApplications() {
        LoginUser user = UserContext.get();
        List<BizInspectionApplication> list = applicationMapper.selectList(new LambdaQueryWrapper<BizInspectionApplication>()
                .eq(BizInspectionApplication::getUserId, user.getUserId())
                .orderByDesc(BizInspectionApplication::getCreatedAt));
        for (BizInspectionApplication application : list) {
            if (application.getWorkOrderId() != null) {
                WorkOrder order = workOrderMapper.selectById(application.getWorkOrderId());
                if (order != null) {
                    application.setEvaluationScore(order.getEvaluationScore());
                }
            }
        }
        return list;
    }

    public PageResult<BizInspectionApplication> page(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<BizInspectionApplication> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizInspectionApplication::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizInspectionApplication::getApplicationNo, keyword)
                    .or().like(BizInspectionApplication::getPlateNo, keyword)
                    .or().like(BizInspectionApplication::getUserName, keyword));
        }
        wrapper.orderByDesc(BizInspectionApplication::getCreatedAt);
        Page<BizInspectionApplication> result = applicationMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Transactional
    public void assign(Long applicationId, Long assigneeId) {
        BizInspectionApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "服务申请不存在");
        }
        if (!"PENDING_DISPATCH".equals(application.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "当前状态不允许指派");
        }
        SysUser assignee = sysUserMapper.selectById(assigneeId);
        if (assignee == null) {
            throw new BizException("服务人员不存在");
        }
        application.setAssigneeId(assigneeId);
        application.setAssigneeName(assignee.getRealName());
        application.setStatus("ASSIGNED");
        applicationMapper.updateById(application);

        if (application.getWorkOrderId() != null) {
            WorkOrder order = workOrderMapper.selectById(application.getWorkOrderId());
            if (order != null) {
                String from = order.getStatus();
                order.setStatus("DISPATCHED");
                order.setAssigneeId(assigneeId);
                order.setAssigneeName(assignee.getRealName());
                order.setAreaId(application.getAreaId());
                workOrderMapper.updateById(order);
                writeLog(order.getId(), "ASSIGN", from, "DISPATCHED", "指派服务人员");
            }
        }
        notifyService.send(assigneeId, "新的维修代检工单", application.getApplicationNo(), "INSPECTION", applicationId);
    }

    @Transactional
    public void complete(Long applicationId, String result) {
        BizInspectionApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "服务申请不存在");
        }
        if (!List.of("ASSIGNED", "PROCESSING").contains(application.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "当前状态不允许完成");
        }
        application.setStatus("COMPLETED");
        application.setResult(result);
        application.setCompletedAt(LocalDateTime.now());
        applicationMapper.updateById(application);
        if (application.getWorkOrderId() != null) {
            WorkOrder order = workOrderMapper.selectById(application.getWorkOrderId());
            if (order != null) {
                String from = order.getStatus();
                order.setStatus("COMPLETED");
                order.setCompleteResult(result);
                order.setCompletedAt(LocalDateTime.now());
                workOrderMapper.updateById(order);
                writeLog(order.getId(), "COMPLETE", from, "COMPLETED", result);
                notifyService.send(order.getApplicantId(), "维修代检已完成", application.getApplicationNo(),
                        "INSPECTION", applicationId);
            }
        }
        auditService.success("维修代检", "录入服务结果", application.getApplicationNo());
    }

    public List<BizInspectionApplication> assignedOrders() {
        LoginUser user = UserContext.get();
        return applicationMapper.selectList(new LambdaQueryWrapper<BizInspectionApplication>()
                .eq(BizInspectionApplication::getAssigneeId, user.getUserId())
                .orderByDesc(BizInspectionApplication::getCreatedAt));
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
        logMapper.insert(log);
    }
}
