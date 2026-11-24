package com.gov.service.telecom;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.BizApprovalTask;
import com.gov.service.domain.WorkOrder;
import com.gov.service.mapper.BizApprovalTaskMapper;
import com.gov.service.mapper.WorkOrderMapper;
import com.gov.service.support.ApprovalService;
import com.gov.service.support.AuditService;
import com.gov.service.workorder.WorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TelecomService {
    private final WorkOrderService workOrderService;
    private final WorkOrderMapper workOrderMapper;
    private final BizApprovalTaskMapper approvalTaskMapper;
    private final ApprovalService approvalService;
    private final AuditService auditService;

    public TelecomService(WorkOrderService workOrderService, WorkOrderMapper workOrderMapper,
                          BizApprovalTaskMapper approvalTaskMapper,
                          ApprovalService approvalService, AuditService auditService) {
        this.workOrderService = workOrderService;
        this.workOrderMapper = workOrderMapper;
        this.approvalTaskMapper = approvalTaskMapper;
        this.approvalService = approvalService;
        this.auditService = auditService;
    }

    @Transactional
    public WorkOrder apply(Map<String, Object> body) {
        LoginUser user = UserContext.get();
        WorkOrder order = new WorkOrder();
        String type = body.get("telecomType") == null ? "INSTALL" : String.valueOf(body.get("telecomType"));
        String typeName = body.get("telecomTypeName") == null ? type : String.valueOf(body.get("telecomTypeName"));
        order.setBusinessType("TELECOM");
        order.setTitle(typeName + "-" + (body.get("address") == null ? "通信业务" : String.valueOf(body.get("address"))));
        order.setDescription(body.get("description") == null ? null : String.valueOf(body.get("description")));
        order.setAddress(body.get("address") == null ? null : String.valueOf(body.get("address")));
        order.setApplicantPhone(body.get("applicantPhone") == null ? null : String.valueOf(body.get("applicantPhone")));
        order.setExtJson("{\"telecomType\":\"" + type + "\",\"telecomTypeName\":\"" + typeName + "\"}");
        workOrderService.create(order, "PENDING_APPROVAL");

        Map<String, Object> approver = approvalService.findApprover("APPROVER", user.getOrgId());
        approvalService.create("TELECOM", order.getId(), order.getId(),
                typeName + "-" + user.getRealName(), (Long) approver.get("id"),
                String.valueOf(approver.get("name")), user.getRealName());
        return order;
    }

    public List<WorkOrder> myApplications() {
        LoginUser user = UserContext.get();
        List<WorkOrder> orders = workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getBusinessType, "TELECOM")
                .eq(WorkOrder::getApplicantId, user.getUserId())
                .orderByDesc(WorkOrder::getCreatedAt));
        for (WorkOrder order : orders) {
            BizApprovalTask task = approvalTaskMapper.selectOne(new LambdaQueryWrapper<BizApprovalTask>()
                    .eq(BizApprovalTask::getBizType, "TELECOM")
                    .eq(BizApprovalTask::getBizId, order.getId())
                    .orderByDesc(BizApprovalTask::getActedAt)
                    .last("limit 1"));
            if (task != null) {
                order.setApproveRemark(task.getRemark());
            }
        }
        return orders;
    }

    public PageResult<WorkOrder> records(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getBusinessType, "TELECOM");
        if (StringUtils.hasText(status)) {
            wrapper.eq(WorkOrder::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(WorkOrder::getWorkOrderNo, keyword)
                    .or().like(WorkOrder::getTitle, keyword)
                    .or().like(WorkOrder::getApplicantName, keyword));
        }
        wrapper.orderByDesc(WorkOrder::getCreatedAt);
        Page<WorkOrder> result = workOrderMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public List<Map<String, Object>> approvals() {
        return approvalService.myTasks("TELECOM");
    }

    public void approve(Long taskId, boolean approved, String remark) {
        approvalService.approve(taskId, approved, remark);
        auditService.success("通信服务", approved ? "审批通过" : "审批驳回", String.valueOf(taskId));
    }

    public Map<String, Object> stats() {
        List<WorkOrder> orders = workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getBusinessType, "TELECOM"));
        Map<String, Long> byStatus = new LinkedHashMap<>();
        Map<String, Long> byArea = new LinkedHashMap<>();
        for (WorkOrder order : orders) {
            byStatus.merge(order.getStatus(), 1L, Long::sum);
            byArea.merge(order.getAreaName() == null ? "未填写" : order.getAreaName(), 1L, Long::sum);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", orders.size());
        result.put("byStatus", byStatus);
        result.put("byArea", byArea);
        result.put("records", orders);
        return result;
    }
}
