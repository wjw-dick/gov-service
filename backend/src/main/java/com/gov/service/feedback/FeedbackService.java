package com.gov.service.feedback;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.BizFeedback;
import com.gov.service.domain.BizFeedbackRule;
import com.gov.service.mapper.BizFeedbackMapper;
import com.gov.service.mapper.BizFeedbackRuleMapper;
import com.gov.service.support.AuditService;
import com.gov.service.support.CodeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {
    private final BizFeedbackMapper feedbackMapper;
    private final BizFeedbackRuleMapper ruleMapper;
    private final CodeService codeService;
    private final AuditService auditService;

    public FeedbackService(BizFeedbackMapper feedbackMapper, BizFeedbackRuleMapper ruleMapper,
                           CodeService codeService, AuditService auditService) {
        this.feedbackMapper = feedbackMapper;
        this.ruleMapper = ruleMapper;
        this.codeService = codeService;
        this.auditService = auditService;
    }

    public Long create(BizFeedback feedback) {
        LoginUser user = UserContext.get();
        if (!StringUtils.hasText(feedback.getContent())) {
            throw new BizException("诉求内容不能为空");
        }
        feedback.setFeedbackNo(codeService.next("FK"));
        feedback.setUserId(user.getUserId());
        feedback.setUserName(user.getRealName());
        feedback.setStatus("PENDING");
        BizFeedbackRule rule = ruleMapper.selectOne(new LambdaQueryWrapper<BizFeedbackRule>()
                .eq(BizFeedbackRule::getCategory, feedback.getCategory()));
        if (rule != null) {
            feedback.setDeptName(rule.getDeptName());
            feedback.setStatus("ROUTED");
        }
        feedbackMapper.insert(feedback);
        return feedback.getId();
    }

    public List<BizFeedback> myFeedbacks() {
        LoginUser user = UserContext.get();
        return feedbackMapper.selectList(new LambdaQueryWrapper<BizFeedback>()
                .eq(BizFeedback::getUserId, user.getUserId())
                .orderByDesc(BizFeedback::getCreatedAt));
    }

    public PageResult<BizFeedback> page(int page, int size, String status, String category, String keyword) {
        LambdaQueryWrapper<BizFeedback> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizFeedback::getStatus, status);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(BizFeedback::getCategory, category);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BizFeedback::getFeedbackNo, keyword)
                    .or().like(BizFeedback::getUserName, keyword)
                    .or().like(BizFeedback::getContent, keyword));
        }
        wrapper.orderByDesc(BizFeedback::getCreatedAt);
        Page<BizFeedback> result = feedbackMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public void route(Long id, String deptName, String remark, String status) {
        BizFeedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "反馈不存在");
        }
        if (StringUtils.hasText(deptName)) {
            feedback.setDeptName(deptName);
        }
        feedback.setRouteRemark(remark);
        feedback.setStatus(StringUtils.hasText(status) ? status : "PROCESSING");
        feedbackMapper.updateById(feedback);
        auditService.success("意见反馈", "转办反馈", feedback.getFeedbackNo());
    }

    public Map<String, Object> summary() {
        List<BizFeedback> all = feedbackMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Long> byDept = new LinkedHashMap<>();
        Map<String, Long> byCategory = new LinkedHashMap<>();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (BizFeedback feedback : all) {
            byDept.merge(feedback.getDeptName() == null ? "未分流" : feedback.getDeptName(), 1L, Long::sum);
            byCategory.merge(feedback.getCategory() == null ? "未分类" : feedback.getCategory(), 1L, Long::sum);
            byStatus.merge(feedback.getStatus(), 1L, Long::sum);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", all.size());
        result.put("byDept", byDept);
        result.put("byCategory", byCategory);
        result.put("byStatus", byStatus);
        result.put("records", all);
        return result;
    }

    public List<BizFeedbackRule> rules() {
        return ruleMapper.selectList(new LambdaQueryWrapper<BizFeedbackRule>().orderByAsc(BizFeedbackRule::getId));
    }

    public Long saveRule(BizFeedbackRule rule) {
        if (rule.getId() == null) {
            ruleMapper.insert(rule);
        } else {
            ruleMapper.updateById(rule);
        }
        return rule.getId();
    }

    public void deleteRule(Long id) {
        ruleMapper.deleteById(id);
    }
}
