package com.gov.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApprovalService {
    private final BizApprovalInstanceMapper instanceMapper;
    private final BizApprovalTaskMapper taskMapper;
    private final BizHouseholdApplicationMapper householdMapper;
    private final BizVehicleApplicationMapper vehicleMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper workOrderLogMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final NotifyService notifyService;
    private final CodeService codeService;

    public ApprovalService(BizApprovalInstanceMapper instanceMapper,
                           BizApprovalTaskMapper taskMapper,
                           BizHouseholdApplicationMapper householdMapper,
                           BizVehicleApplicationMapper vehicleMapper,
                           WorkOrderMapper workOrderMapper,
                           WorkOrderLogMapper workOrderLogMapper,
                           SysUserMapper sysUserMapper,
                           SysRoleMapper sysRoleMapper,
                           SysUserRoleMapper sysUserRoleMapper,
                           NotifyService notifyService,
                           CodeService codeService) {
        this.instanceMapper = instanceMapper;
        this.taskMapper = taskMapper;
        this.householdMapper = householdMapper;
        this.vehicleMapper = vehicleMapper;
        this.workOrderMapper = workOrderMapper;
        this.workOrderLogMapper = workOrderLogMapper;
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.notifyService = notifyService;
        this.codeService = codeService;
    }

    public void create(String bizType, Long bizId, Long workOrderId, String title, Long approverId,
                       String approverName, String applicantName) {
        BizApprovalInstance instance = new BizApprovalInstance();
        instance.setBizType(bizType);
        instance.setBizId(bizId);
        instance.setWorkOrderId(workOrderId);
        instance.setTitle(title);
        instance.setStatus("PENDING");
        instance.setApproverId(approverId);
        instance.setApproverName(approverName);
        instanceMapper.insert(instance);

        BizApprovalTask task = new BizApprovalTask();
        task.setInstanceId(instance.getId());
        task.setBizType(bizType);
        task.setBizId(bizId);
        task.setTitle(title);
        task.setApplicantName(applicantName);
        task.setApproverId(approverId);
        task.setApproverName(approverName);
        task.setStatus("PENDING");
        taskMapper.insert(task);
        notifyService.send(approverId, "新的审批待办", title, bizType, bizId);
    }

    public List<Map<String, Object>> myTasks(String bizType) {
        LoginUser user = UserContext.get();
        LambdaQueryWrapper<BizApprovalTask> wrapper = new LambdaQueryWrapper<BizApprovalTask>()
                .eq(BizApprovalTask::getStatus, "PENDING")
                .orderByDesc(BizApprovalTask::getCreatedAt);
        if (bizType != null) {
            wrapper.eq(BizApprovalTask::getBizType, bizType);
        }
        if (!isAdmin(user)) {
            wrapper.eq(BizApprovalTask::getApproverId, user.getUserId());
        }
        List<BizApprovalTask> tasks = taskMapper.selectList(wrapper);
        return tasks.stream().map(t -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", t.getId());
            map.put("instanceId", t.getInstanceId());
            map.put("bizType", t.getBizType());
            map.put("bizId", t.getBizId());
            map.put("title", t.getTitle());
            map.put("applicantName", t.getApplicantName());
            map.put("createdAt", t.getCreatedAt());
            if ("HOUSEHOLD".equals(t.getBizType())) {
                map.put("detail", householdMapper.selectById(t.getBizId()));
            } else if ("VEHICLE".equals(t.getBizType())) {
                map.put("detail", vehicleMapper.selectById(t.getBizId()));
            } else if ("TELECOM".equals(t.getBizType())) {
                map.put("detail", workOrderMapper.selectById(t.getBizId()));
            }
            return map;
        }).toList();
    }

    @Transactional
    public void approve(Long taskId, boolean approved, String remark) {
        LoginUser user = UserContext.get();
        BizApprovalTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "审批任务不存在");
        }
        if (!"PENDING".equals(task.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "该审批已处理");
        }
        if (!isAdmin(user) && !user.getUserId().equals(task.getApproverId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "不是您的审批任务");
        }
        task.setStatus(approved ? "APPROVED" : "REJECTED");
        task.setRemark(remark);
        task.setActedAt(LocalDateTime.now());
        taskMapper.updateById(task);

        BizApprovalInstance instance = instanceMapper.selectById(task.getInstanceId());
        if (instance != null) {
            instance.setStatus(approved ? "APPROVED" : "REJECTED");
            instanceMapper.updateById(instance);
        }

        String title = task.getTitle();
        if ("HOUSEHOLD".equals(task.getBizType())) {
            BizHouseholdApplication app = householdMapper.selectById(task.getBizId());
            if (app != null) {
                app.setStatus(approved ? "APPROVED" : "REJECTED");
                app.setApproverId(user.getUserId());
                app.setApproverName(user.getRealName());
                app.setApproveRemark(remark);
                app.setApprovedAt(LocalDateTime.now());
                householdMapper.updateById(app);
                notifyService.send(app.getUserId(), "户籍申请审批结果", title + (approved ? " 已通过" : " 已驳回"),
                        "HOUSEHOLD", app.getId());
            }
        } else if ("TELECOM".equals(task.getBizType())) {
            WorkOrder order = workOrderMapper.selectById(task.getBizId());
            if (order != null) {
                String from = order.getStatus();
                order.setStatus(approved ? "PENDING_DISPATCH" : "REJECTED");
                workOrderMapper.updateById(order);
                writeLog(order.getId(), "APPROVE", from, order.getStatus(), remark);
                notifyService.send(order.getApplicantId(), "通信申请审批结果",
                        title + (approved ? " 已通过" : " 已驳回"), "TELECOM", order.getId());
            }
        } else if ("VEHICLE".equals(task.getBizType())) {
            BizVehicleApplication app = vehicleMapper.selectById(task.getBizId());
            if (app != null) {
                app.setStatus(approved ? "APPROVED" : "REJECTED");
                app.setApproverId(user.getUserId());
                app.setApproveRemark(remark);
                app.setApprovedAt(LocalDateTime.now());
                vehicleMapper.updateById(app);
                WorkOrder order = app.getWorkOrderId() == null ? null : workOrderMapper.selectById(app.getWorkOrderId());
                if (order != null) {
                    String from = order.getStatus();
                    order.setStatus(approved ? "PENDING_DISPATCH" : "REJECTED");
                    workOrderMapper.updateById(order);
                    writeLog(order.getId(), "APPROVE", from, order.getStatus(), remark);
                }
                notifyService.send(app.getUserId(), "用车申请审批结果",
                        title + (approved ? " 已通过" : " 已驳回"), "VEHICLE", app.getId());
            }
        }
    }

    public Map<String, Object> findApprover(String roleCode, Long orgId) {
        List<SysRole> roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, roleCode).eq(SysRole::getStatus, 1));
        if (roles.isEmpty()) {
            throw new BizException("未配置审批角色：" + roleCode);
        }
        List<Long> roleIds = roles.stream().map(SysRole::getId).toList();
        List<Long> userIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .in(SysUserRole::getRoleId, roleIds))
                .stream().map(SysUserRole::getUserId).distinct().toList();
        if (userIds.isEmpty()) {
            throw new BizException("未配置审批人员，请联系管理员");
        }
        List<SysUser> users = sysUserMapper.selectBatchIds(userIds).stream()
                .filter(u -> u.getStatus() != null && u.getStatus() == 1).toList();
        SysUser pick = users.stream()
                .filter(u -> orgId != null && orgId.equals(u.getOrgId()))
                .findFirst()
                .orElse(users.isEmpty() ? null : users.get(0));
        if (pick == null) {
            throw new BizException("未找到可用审批人员");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", pick.getId());
        result.put("name", pick.getRealName());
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

    private boolean isAdmin(LoginUser user) {
        return user != null && user.getRoleCodes() != null && user.getRoleCodes().contains("TENANT_ADMIN");
    }
}
