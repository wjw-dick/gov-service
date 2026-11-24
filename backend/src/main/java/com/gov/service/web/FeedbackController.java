package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizFeedback;
import com.gov.service.domain.BizFeedbackRule;
import com.gov.service.feedback.FeedbackService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class FeedbackController {
    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping("/feedback")
    @RequirePerm("feedback:record:list")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String category,
                          @RequestParam(required = false) String keyword) {
        return Result.ok(feedbackService.page(page, size, status, category, keyword));
    }

    @PostMapping("/feedback/{id}/route")
    @RequirePerm("feedback:record:list")
    public Result<Void> route(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        feedbackService.route(id, str(body.get("deptName")), str(body.get("remark")), str(body.get("status")));
        return Result.ok();
    }

    @GetMapping("/feedback/summary")
    @RequirePerm("feedback:record:list")
    public Result<?> summary() {
        return Result.ok(feedbackService.summary());
    }

    @GetMapping("/feedback/rules")
    @RequirePerm("feedback:record:list")
    public Result<?> rules() {
        return Result.ok(feedbackService.rules());
    }

    @PostMapping("/feedback/rules")
    @RequirePerm("feedback:record:list")
    public Result<Long> createRule(@RequestBody BizFeedbackRule rule) {
        rule.setId(null);
        return Result.ok(feedbackService.saveRule(rule));
    }

    @PutMapping("/feedback/rules/{id}")
    @RequirePerm("feedback:record:list")
    public Result<Long> updateRule(@PathVariable Long id, @RequestBody BizFeedbackRule rule) {
        rule.setId(id);
        return Result.ok(feedbackService.saveRule(rule));
    }

    @DeleteMapping("/feedback/rules/{id}")
    @RequirePerm("feedback:record:list")
    public Result<Void> deleteRule(@PathVariable Long id) {
        feedbackService.deleteRule(id);
        return Result.ok();
    }

    @GetMapping("/feedback/export")
    @RequirePerm("feedback:record:list")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String status) {
        List<BizFeedback> records = feedbackService.page(1, 1000, status, null, null).getRecords();
        StringBuilder csv = new StringBuilder("\uFEFF编号,分类,提交人,部门,状态,内容,提交时间\n");
        for (BizFeedback feedback : records) {
            csv.append(escape(feedback.getFeedbackNo())).append(',')
                    .append(escape(feedback.getCategory())).append(',')
                    .append(escape(feedback.getUserName())).append(',')
                    .append(escape(feedback.getDeptName())).append(',')
                    .append(escape(feedback.getStatus())).append(',')
                    .append(escape(feedback.getContent())).append(',')
                    .append(feedback.getCreatedAt()).append('\n');
        }
        return csvResponse(csv.toString(), "feedback.csv");
    }

    @GetMapping("/app/feedback")
    public Result<?> myFeedbacks() {
        return Result.ok(feedbackService.myFeedbacks());
    }

    @PostMapping("/app/feedback")
    public Result<Long> create(@RequestBody BizFeedback feedback) {
        feedback.setId(null);
        return Result.ok(feedbackService.create(feedback));
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private ResponseEntity<byte[]> csvResponse(String content, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        return ResponseEntity.ok().headers(headers).body(content.getBytes(StandardCharsets.UTF_8));
    }
}
