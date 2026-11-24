package com.gov.service.household;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.BizHouseholdApplication;
import com.gov.service.domain.BizHouseholdItem;
import com.gov.service.mapper.BizHouseholdApplicationMapper;
import com.gov.service.mapper.BizHouseholdItemMapper;
import com.gov.service.support.ApprovalService;
import com.gov.service.support.AuditService;
import com.gov.service.support.CodeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HouseholdService {
    private final BizHouseholdItemMapper itemMapper;
    private final BizHouseholdApplicationMapper applicationMapper;
    private final CodeService codeService;
    private final ApprovalService approvalService;
    private final AuditService auditService;

    public HouseholdService(BizHouseholdItemMapper itemMapper, BizHouseholdApplicationMapper applicationMapper,
                            CodeService codeService, ApprovalService approvalService, AuditService auditService) {
        this.itemMapper = itemMapper;
        this.applicationMapper = applicationMapper;
        this.codeService = codeService;
        this.approvalService = approvalService;
        this.auditService = auditService;
    }

    public List<BizHouseholdItem> items() {
        return itemMapper.selectList(new LambdaQueryWrapper<BizHouseholdItem>()
                .orderByAsc(BizHouseholdItem::getId));
    }

    public Long saveItem(BizHouseholdItem item) {
        if (!StringUtils.hasText(item.getItemName())) {
            throw new BizException("事项名称不能为空");
        }
        if (item.getId() == null) {
            item.setStatus(1);
            item.setNeedAttachment(item.getNeedAttachment() == null ? 1 : item.getNeedAttachment());
            item.setApproverRole(StringUtils.hasText(item.getApproverRole()) ? item.getApproverRole() : "APPROVER");
            itemMapper.insert(item);
        } else {
            itemMapper.updateById(item);
        }
        auditService.success("户籍服务", "保存事项", item.getItemName());
        return item.getId();
    }

    public void deleteItem(Long id) {
        itemMapper.deleteById(id);
    }

    @Transactional
    public Long createApplication(BizHouseholdApplication application) {
        LoginUser user = UserContext.get();
        if (application.getItemId() == null) {
            throw new BizException("请选择服务事项");
        }
        BizHouseholdItem item = itemMapper.selectById(application.getItemId());
        if (item == null) {
            throw new BizException("服务事项不存在");
        }
        if (item.getNeedAttachment() != null && item.getNeedAttachment() == 1
                && !StringUtils.hasText(application.getAttachments())) {
            throw new BizException("该事项需上传证明材料");
        }
        application.setApplicationNo(codeService.next("HJ"));
        application.setItemName(item.getItemName());
        application.setUserId(user.getUserId());
        application.setUserName(user.getRealName());
        application.setStatus("PENDING");
        application.setBorrowFlag(application.getBorrowFlag() == null ? 0 : application.getBorrowFlag());
        if (application.getBorrowFlag() == 1 && application.getDueDate() == null) {
            application.setDueDate(LocalDate.now().plusDays(7));
        }
        application.setBorrowDate(LocalDate.now());
        applicationMapper.insert(application);

        Map<String, Object> approver = approvalService.findApprover(item.getApproverRole(), user.getOrgId());
        approvalService.create("HOUSEHOLD", application.getId(), null,
                item.getItemName() + "-" + user.getRealName(), (Long) approver.get("id"),
                String.valueOf(approver.get("name")), user.getRealName());
        return application.getId();
    }

    public PageResult<BizHouseholdApplication> page(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<BizHouseholdApplication> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizHouseholdApplication::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizHouseholdApplication::getApplicationNo, keyword)
                    .or().like(BizHouseholdApplication::getUserName, keyword)
                    .or().like(BizHouseholdApplication::getItemName, keyword));
        }
        wrapper.orderByDesc(BizHouseholdApplication::getCreatedAt);
        Page<BizHouseholdApplication> result = applicationMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public List<BizHouseholdApplication> myApplications() {
        LoginUser user = UserContext.get();
        return applicationMapper.selectList(new LambdaQueryWrapper<BizHouseholdApplication>()
                .eq(BizHouseholdApplication::getUserId, user.getUserId())
                .orderByDesc(BizHouseholdApplication::getCreatedAt));
    }

    public Map<String, Object> stats() {
        List<BizHouseholdApplication> all = applicationMapper.selectList(new LambdaQueryWrapper<>());
        long pending = all.stream().filter(a -> "PENDING".equals(a.getStatus())).count();
        long approved = all.stream().filter(a -> "APPROVED".equals(a.getStatus())).count();
        long rejected = all.stream().filter(a -> "REJECTED".equals(a.getStatus())).count();
        long borrowed = all.stream().filter(a -> a.getBorrowFlag() != null && a.getBorrowFlag() == 1).count();
        long overdue = all.stream().filter(a -> a.getBorrowFlag() != null && a.getBorrowFlag() == 1
                && a.getReturnDate() == null && a.getDueDate() != null && a.getDueDate().isBefore(LocalDate.now())).count();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", all.size());
        result.put("pending", pending);
        result.put("approved", approved);
        result.put("rejected", rejected);
        result.put("borrowed", borrowed);
        result.put("overdue", overdue);
        result.put("records", all);
        return result;
    }

    public void returnApplication(Long id) {
        BizHouseholdApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        application.setReturnDate(LocalDate.now());
        applicationMapper.updateById(application);
        auditService.success("户籍服务", "登记归还", application.getApplicationNo());
    }

    public List<Map<String, Object>> approvals() {
        return approvalService.myTasks("HOUSEHOLD");
    }

    public void approve(Long taskId, boolean approved, String remark) {
        approvalService.approve(taskId, approved, remark);
        auditService.success("户籍服务", approved ? "审批通过" : "审批驳回", String.valueOf(taskId));
    }
}
