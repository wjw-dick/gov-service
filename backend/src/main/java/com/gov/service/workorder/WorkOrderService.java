package com.gov.service.workorder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.SysUser;
import com.gov.service.domain.WorkOrder;
import com.gov.service.domain.WorkOrderLog;
import com.gov.service.mapper.SysUserMapper;
import com.gov.service.mapper.WorkOrderLogMapper;
import com.gov.service.mapper.WorkOrderMapper;
import com.gov.service.support.CodeService;
import com.gov.service.support.NotifyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkOrderService {
    public static final Map<String, String> NO_PREFIX = Map.of(
            "REPAIR", "BX", "TELECOM", "TX", "VEHICLE", "YC", "INSPECTION", "WJ");

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper logMapper;
    private final SysUserMapper sysUserMapper;
    private final CodeService codeService;
    private final NotifyService notifyService;

    public WorkOrderService(WorkOrderMapper workOrderMapper, WorkOrderLogMapper logMapper,
                            SysUserMapper sysUserMapper, CodeService codeService, NotifyService notifyService) {
        this.workOrderMapper = workOrderMapper;
        this.logMapper = logMapper;
        this.sysUserMapper = sysUserMapper;
        this.codeService = codeService;
        this.notifyService = notifyService;
    }

    public WorkOrder create(WorkOrder order, String initialStatus) {
        LoginUser user = UserContext.get();
        order.setWorkOrderNo(codeService.next(NO_PREFIX.getOrDefault(order.getBusinessType(), "GD")));
        order.setStatus(initialStatus == null ? "PENDING_DISPATCH" : initialStatus);
        if (order.getSource() == null) {
            order.setSource("APP");
        }
        if (order.getPriority() == null) {
            order.setPriority("NORMAL");
        }
        if (order.getBusinessType() == null) {
            throw new BizException("缺少业务类型");
        }
        if (!StringUtils.hasText(order.getTitle())) {
            throw new BizException("缺少工单标题");
        }
        if (user != null) {
            order.setApplicantId(user.getUserId());
            order.setApplicantName(user.getRealName());
            if (order.getOrgId() == null) {
                order.setOrgId(user.getOrgId());
            }
            if (order.getApplicantPhone() == null && StringUtils.hasText(user.getUsername())) {
                SysUser dbUser = sysUserMapper.selectById(user.getUserId());
                if (dbUser != null) {
                    order.setApplicantPhone(dbUser.getPhone());
                }
            }
        }
        if (order.getVersion() == null) {
            order.setVersion(0);
        }
        workOrderMapper.insert(order);
        writeLog(order.getId(), "CREATE", null, order.getStatus(), "提交申请");
        return order;
    }

    public PageResult<WorkOrder> page(int page, int size, String businessType, String status, String keyword,
                                      String source, Long areaId, String mine, String assigned) {
        LoginUser user = UserContext.get();
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(businessType)) {
            wrapper.eq(WorkOrder::getBusinessType, businessType);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(WorkOrder::getStatus, status);
        }
        if (StringUtils.hasText(source)) {
            wrapper.eq(WorkOrder::getSource, source);
        }
        if (areaId != null) {
            wrapper.eq(WorkOrder::getAreaId, areaId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(WorkOrder::getTitle, keyword)
                    .or().like(WorkOrder::getWorkOrderNo, keyword)
                    .or().like(WorkOrder::getApplicantName, keyword));
        }
        if ("1".equals(mine)) {
            wrapper.eq(WorkOrder::getApplicantId, user.getUserId());
        }
        if ("1".equals(assigned)) {
            wrapper.eq(WorkOrder::getAssigneeId, user.getUserId());
        }
        if (!"1".equals(mine) && !"1".equals(assigned)) {
            applyScope(wrapper, user);
        }
        wrapper.orderByDesc(WorkOrder::getCreatedAt);
        Page<WorkOrder> result = workOrderMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public WorkOrder detail(Long id) {
        WorkOrder order = workOrderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "工单不存在");
        }
        return order;
    }

    public List<WorkOrderLog> logs(Long id) {
        return logMapper.selectList(new LambdaQueryWrapper<WorkOrderLog>()
                .eq(WorkOrderLog::getWorkOrderId, id)
                .orderByAsc(WorkOrderLog::getCreatedAt));
    }

    @Transactional
    public void dispatch(Long id, Long assigneeId, Long teamId, String remark) {
        requireAnyRole("REPAIR_CENTER", "DISPATCHER");
        WorkOrder order = requireStatus(id, "PENDING_DISPATCH", "仅待派单工单可派单");
        if (assigneeId == null) {
            throw new BizException("请选择维修人员");
        }
        SysUser assignee = sysUserMapper.selectById(assigneeId);
        if (assignee == null) {
            throw new BizException("指派人员不存在");
        }
        String from = order.getStatus();
        order.setAssigneeId(assigneeId);
        order.setAssigneeName(assignee.getRealName());
        if (teamId != null) {
            order.setTeamId(teamId);
        }
        order.setStatus("DISPATCHED");
        workOrderMapper.updateById(order);
        writeLog(id, "DISPATCH", from, order.getStatus(), remark);
        notifyService.send(assigneeId, "新的工单待处理", order.getWorkOrderNo() + " " + order.getTitle(),
                order.getBusinessType(), id);
        notifyService.send(order.getApplicantId(), "工单已派单", order.getWorkOrderNo() + " 已安排处理人员",
                order.getBusinessType(), id);
    }

    @Transactional
    public Map<String, Object> batchDispatch(List<Long> ids, Long assigneeId, Long teamId, String remark) {
        List<Long> success = new ArrayList<>();
        List<Map<String, Object>> failed = new ArrayList<>();
        for (Long id : ids) {
            try {
                dispatch(id, assigneeId, teamId, remark);
                success.add(id);
            } catch (Exception e) {
                Map<String, Object> fail = new LinkedHashMap<>();
                fail.put("id", id);
                fail.put("reason", e.getMessage());
                failed.add(fail);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", success);
        result.put("failed", failed);
        return result;
    }

    @Transactional
    public void transfer(Long id, Long assigneeId, String remark) {
        requireAnyRole("REPAIR_CENTER", "DISPATCHER");
        WorkOrder order = detail(id);
        if (!List.of("DISPATCHED", "PROCESSING", "SUSPENDED").contains(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "当前状态不允许转单");
        }
        SysUser assignee = sysUserMapper.selectById(assigneeId);
        if (assignee == null) {
            throw new BizException("转单人员不存在");
        }
        String from = order.getStatus();
        order.setAssigneeId(assigneeId);
        order.setAssigneeName(assignee.getRealName());
        order.setStatus("DISPATCHED");
        workOrderMapper.updateById(order);
        writeLog(id, "TRANSFER", from, order.getStatus(), remark);
        notifyService.send(assigneeId, "工单转派提醒", order.getWorkOrderNo() + " 已转派给您",
                order.getBusinessType(), id);
    }

    @Transactional
    public void suspend(Long id, String reason) {
        WorkOrder order = detail(id);
        requireAssigneeOrManager(order);
        if (!List.of("DISPATCHED", "PROCESSING").contains(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "当前状态不允许挂起");
        }
        String from = order.getStatus();
        order.setStatus("SUSPENDED");
        order.setSuspendReason(reason);
        order.setSuspendedAt(LocalDateTime.now());
        workOrderMapper.updateById(order);
        writeLog(id, "SUSPEND", from, order.getStatus(), reason);
        notifyService.send(order.getApplicantId(), "工单挂起提醒", order.getWorkOrderNo() + " 因故挂起：" + reason,
                order.getBusinessType(), id);
    }

    @Transactional
    public void resume(Long id) {
        WorkOrder order = detail(id);
        requireAssigneeOrManager(order);
        if (!"SUSPENDED".equals(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "仅挂起工单可恢复");
        }
        String from = order.getStatus();
        order.setStatus("PROCESSING");
        order.setSuspendedAt(null);
        workOrderMapper.updateById(order);
        writeLog(id, "RESUME", from, order.getStatus(), "恢复处理");
    }

    @Transactional
    public void complete(Long id, String result, BigDecimal workHours) {
        WorkOrder order = detail(id);
        requireAssigneeOrManager(order);
        if (!List.of("DISPATCHED", "PROCESSING", "SUSPENDED").contains(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "当前状态不允许完成");
        }
        String from = order.getStatus();
        order.setStatus("COMPLETED");
        order.setCompleteResult(result);
        order.setCompletedAt(LocalDateTime.now());
        order.setWorkHours(workHours != null ? workHours : calcHours(order));
        workOrderMapper.updateById(order);
        writeLog(id, "COMPLETE", from, order.getStatus(), result);
        notifyService.send(order.getApplicantId(), "工单处理完成", order.getWorkOrderNo() + " 已完成，请评价",
                order.getBusinessType(), id);
    }

    @Transactional
    public void cancel(Long id, String reason) {
        WorkOrder order = detail(id);
        if (!List.of("PENDING_APPROVAL", "PENDING_DISPATCH").contains(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "受理或派单前才可取消");
        }
        LoginUser user = UserContext.get();
        boolean admin = user.getRoleCodes().contains("TENANT_ADMIN");
        if (!admin && !user.getUserId().equals(order.getApplicantId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能取消本人申请");
        }
        String from = order.getStatus();
        order.setStatus("CANCELLED");
        order.setCancelReason(reason);
        workOrderMapper.updateById(order);
        writeLog(id, "CANCEL", from, order.getStatus(), reason);
    }

    @Transactional
    public void evaluate(Long id, int score, String content) {
        WorkOrder order = detail(id);
        LoginUser user = UserContext.get();
        if (user != null && !user.getUserId().equals(order.getApplicantId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能评价本人申请");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "仅已完成工单可评价");
        }
        if (order.getEvaluationScore() != null) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "该工单已评价");
        }
        String from = order.getStatus();
        order.setStatus("EVALUATED");
        order.setEvaluationScore(score);
        order.setEvaluationContent(content);
        order.setEvaluatedAt(LocalDateTime.now());
        workOrderMapper.updateById(order);
        writeLog(id, "EVALUATE", from, order.getStatus(), "评分 " + score + "：" + (content == null ? "" : content));
    }

    public Map<String, Object> summary() {
        LoginUser user = UserContext.get();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("pendingDispatch", countByStatus(user, "PENDING_DISPATCH"));
        result.put("pendingApproval", countByStatus(user, "PENDING_APPROVAL"));
        result.put("dispatched", countByStatus(user, "DISPATCHED"));
        result.put("processing", countByStatus(user, "PROCESSING"));
        result.put("suspended", countByStatus(user, "SUSPENDED"));
        result.put("completed", countByStatus(user, "COMPLETED"));
        result.put("evaluated", countByStatus(user, "EVALUATED"));
        result.put("cancelled", countByStatus(user, "CANCELLED"));
        return result;
    }

    public Map<String, Object> hourStats(String start, String end) {
        LoginUser user = UserContext.get();
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .select(WorkOrder::getBusinessType, WorkOrder::getAreaName, WorkOrder::getAssigneeName,
                        WorkOrder::getWorkOrderNo, WorkOrder::getWorkHours, WorkOrder::getCompletedAt)
                .eq(WorkOrder::getStatus, "EVALUATED")
                .isNotNull(WorkOrder::getWorkHours);
        applyScope(wrapper, user);
        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);
        Map<String, BigDecimal> byArea = new LinkedHashMap<>();
        Map<String, BigDecimal> byAssignee = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (WorkOrder order : orders) {
            BigDecimal hours = order.getWorkHours() == null ? BigDecimal.ZERO : order.getWorkHours();
            total = total.add(hours);
            byArea.merge(order.getAreaName() == null ? "未填写" : order.getAreaName(), hours, BigDecimal::add);
            byAssignee.merge(order.getAssigneeName() == null ? "未指派" : order.getAssigneeName(), hours, BigDecimal::add);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalHours", total);
        result.put("count", orders.size());
        result.put("byArea", byArea);
        result.put("byAssignee", byAssignee);
        result.put("orders", orders);
        return result;
    }

    private Long countByStatus(LoginUser user, String status) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getStatus, status);
        applyScope(wrapper, user);
        return workOrderMapper.selectCount(wrapper);
    }

    private WorkOrder requireStatus(Long id, String status, String message) {
        WorkOrder order = detail(id);
        if (!status.equals(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, message);
        }
        return order;
    }

    private BigDecimal calcHours(WorkOrder order) {
        LocalDateTime start = order.getCreatedAt() == null ? LocalDateTime.now() : order.getCreatedAt();
        LocalDateTime end = LocalDateTime.now();
        double minutes = Duration.between(start, end).toMinutes();
        if (minutes < 0) {
            minutes = 0;
        }
        return BigDecimal.valueOf(minutes / 60.0).setScale(1, RoundingMode.HALF_UP);
    }

    private void requireAnyRole(String... roles) {
        LoginUser user = UserContext.get();
        if (user == null || user.getRoleCodes() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (user.getRoleCodes().contains("TENANT_ADMIN")) {
            return;
        }
        for (String role : roles) {
            if (user.getRoleCodes().contains(role)) {
                return;
            }
        }
        throw new BizException(ErrorCode.FORBIDDEN, "当前角色无权执行该操作");
    }

    private void requireAssigneeOrManager(WorkOrder order) {
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        if (user.getRoleCodes() != null && user.getRoleCodes().contains("TENANT_ADMIN")) {
            return;
        }
        if (order.getAssigneeId() != null && order.getAssigneeId().equals(user.getUserId())) {
            return;
        }
        if (user.getRoleCodes() != null && (user.getRoleCodes().contains("REPAIR_CENTER")
                || user.getRoleCodes().contains("MAINTAINER"))) {
            return;
        }
        throw new BizException(ErrorCode.FORBIDDEN, "仅指派人员或报修中心可操作该工单");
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

    public void applyScope(LambdaQueryWrapper<WorkOrder> wrapper, LoginUser user) {
        if (user == null || user.getRoleCodes() == null) {
            return;
        }
        if (user.getRoleCodes().contains("TENANT_ADMIN") || user.getRoleCodes().contains("REPAIR_CENTER")
                || user.getRoleCodes().contains("DISPATCHER") || user.getRoleCodes().contains("VEHICLE_MANAGER")
                || user.getRoleCodes().contains("INSPECTION_MANAGER")) {
            return;
        }
        // 普通角色按所属办公区过滤，避免跨区查看
        if (user.getAreaId() != null) {
            wrapper.eq(WorkOrder::getAreaId, user.getAreaId());
        }
    }
}
