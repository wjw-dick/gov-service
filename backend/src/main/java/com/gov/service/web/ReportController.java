package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.WorkOrder;
import com.gov.service.report.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @RequirePerm("report:view")
    public Result<?> summary() {
        return Result.ok(reportService.summary());
    }

    @GetMapping("/workorders/export")
    @RequirePerm("report:view")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String businessType,
                                         @RequestParam(required = false) String status) {
        List<WorkOrder> orders = reportService.exportOrders(businessType, status);
        StringBuilder csv = new StringBuilder("\uFEFF工单编号,业务类型,标题,状态,来源,申请人,区域,处理人,工时,创建时间\n");
        for (WorkOrder order : orders) {
            csv.append(escape(order.getWorkOrderNo())).append(',')
                    .append(escape(order.getBusinessType())).append(',')
                    .append(escape(order.getTitle())).append(',')
                    .append(escape(order.getStatus())).append(',')
                    .append(escape(order.getSource())).append(',')
                    .append(escape(order.getApplicantName())).append(',')
                    .append(escape(order.getAreaName())).append(',')
                    .append(escape(order.getAssigneeName())).append(',')
                    .append(order.getWorkHours() == null ? "" : order.getWorkHours()).append(',')
                    .append(order.getCreatedAt() == null ? "" : order.getCreatedAt()).append('\n');
        }
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=workorders.csv");
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        return ResponseEntity.ok().headers(headers).body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
