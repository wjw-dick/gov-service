package com.gov.service.report;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final WorkOrderMapper workOrderMapper;
    private final BizCanteenOrderMapper canteenOrderMapper;
    private final BizFeedbackMapper feedbackMapper;
    private final BizHouseholdApplicationMapper householdMapper;
    private final BizNoticeMapper noticeMapper;
    private final BizVehicleApplicationMapper vehicleMapper;

    public ReportService(WorkOrderMapper workOrderMapper, BizCanteenOrderMapper canteenOrderMapper,
                         BizFeedbackMapper feedbackMapper, BizHouseholdApplicationMapper householdMapper,
                         BizNoticeMapper noticeMapper, BizVehicleApplicationMapper vehicleMapper) {
        this.workOrderMapper = workOrderMapper;
        this.canteenOrderMapper = canteenOrderMapper;
        this.feedbackMapper = feedbackMapper;
        this.householdMapper = householdMapper;
        this.noticeMapper = noticeMapper;
        this.vehicleMapper = vehicleMapper;
    }

    public Map<String, Object> summary() {
        List<WorkOrder> orders = workOrderMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Long> byType = new LinkedHashMap<>();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        Map<String, Long> byArea = new LinkedHashMap<>();
        BigDecimal totalHours = BigDecimal.ZERO;
        int completed = 0;
        for (WorkOrder order : orders) {
            byType.merge(order.getBusinessType(), 1L, Long::sum);
            byStatus.merge(order.getStatus(), 1L, Long::sum);
            byArea.merge(order.getAreaName() == null ? "未填写" : order.getAreaName(), 1L, Long::sum);
            if (order.getWorkHours() != null) {
                totalHours = totalHours.add(order.getWorkHours());
                completed++;
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("workOrderTotal", orders.size());
        result.put("workOrderByType", byType);
        result.put("workOrderByStatus", byStatus);
        result.put("workOrderByArea", byArea);
        result.put("workOrderHours", totalHours);
        result.put("workOrderCompleted", completed);
        result.put("canteenOrderTotal", canteenOrderMapper.selectCount(new LambdaQueryWrapper<>()));
        result.put("canteenReserved", canteenOrderMapper.selectCount(new LambdaQueryWrapper<BizCanteenOrder>()
                .eq(BizCanteenOrder::getStatus, "RESERVED")));
        result.put("canteenEvaluated", canteenOrderMapper.selectCount(new LambdaQueryWrapper<BizCanteenOrder>()
                .eq(BizCanteenOrder::getStatus, "EVALUATED")));
        result.put("feedbackTotal", feedbackMapper.selectCount(new LambdaQueryWrapper<>()));
        result.put("householdTotal", householdMapper.selectCount(new LambdaQueryWrapper<>()));
        result.put("vehicleTotal", vehicleMapper.selectCount(new LambdaQueryWrapper<>()));
        result.put("publishedNotices", noticeMapper.selectCount(new LambdaQueryWrapper<BizNotice>()
                .eq(BizNotice::getStatus, "PUBLISHED")));
        result.put("orders", orders);
        return result;
    }

    public List<WorkOrder> exportOrders(String businessType, String status) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (businessType != null && !businessType.isBlank()) {
            wrapper.eq(WorkOrder::getBusinessType, businessType);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(WorkOrder::getStatus, status);
        }
        wrapper.orderByDesc(WorkOrder::getCreatedAt).last("limit 5000");
        return workOrderMapper.selectList(wrapper);
    }
}
