package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizNotice;
import com.gov.service.notice.NoticeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class NoticeController {
    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping("/notices")
    @RequirePerm("notice:list")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String keyword) {
        return Result.ok(noticeService.page(page, size, status, keyword));
    }

    @PostMapping("/notices")
    @RequirePerm("notice:create")
    public Result<Long> create(@RequestBody BizNotice notice) {
        notice.setId(null);
        return Result.ok(noticeService.save(notice));
    }

    @PutMapping("/notices/{id}")
    @RequirePerm("notice:update")
    public Result<Long> update(@PathVariable Long id, @RequestBody BizNotice notice) {
        notice.setId(id);
        return Result.ok(noticeService.save(notice));
    }

    @PostMapping("/notices/{id}/publish")
    @RequirePerm("notice:publish")
    public Result<Void> publish(@PathVariable Long id) {
        noticeService.publishNow(id);
        return Result.ok();
    }

    @PostMapping("/notices/{id}/revoke")
    @RequirePerm("notice:publish")
    public Result<Void> revoke(@PathVariable Long id) {
        noticeService.revokeNow(id);
        return Result.ok();
    }

    @DeleteMapping("/notices/{id}")
    @RequirePerm("notice:delete")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.ok();
    }

    @GetMapping("/notices/{id}/read-count")
    @RequirePerm("notice:list")
    public Result<Long> readCount(@PathVariable Long id) {
        return Result.ok(noticeService.readCount(id));
    }

    @GetMapping("/app/notices")
    public Result<?> appPage(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String keyword) {
        return Result.ok(noticeService.appPage(page, size, keyword));
    }

    @GetMapping("/app/notices/{id}")
    public Result<?> appDetail(@PathVariable Long id) {
        return Result.ok(noticeService.detail(id));
    }

    @PostMapping("/app/notices/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        noticeService.markRead(id);
        return Result.ok();
    }
}
