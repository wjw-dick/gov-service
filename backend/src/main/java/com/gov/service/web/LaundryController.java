package com.gov.service.web;

import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizLaundryContent;
import com.gov.service.laundry.LaundryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class LaundryController {
    private final LaundryService laundryService;

    public LaundryController(LaundryService laundryService) {
        this.laundryService = laundryService;
    }

    @GetMapping("/laundry")
    @RequirePerm("laundry:manage")
    public Result<?> page(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String status) {
        return Result.ok(laundryService.page(page, size, status));
    }

    @PostMapping("/laundry")
    @RequirePerm("laundry:manage")
    public Result<Long> create(@RequestBody BizLaundryContent content) {
        content.setId(null);
        return Result.ok(laundryService.save(content));
    }

    @PutMapping("/laundry/{id}")
    @RequirePerm("laundry:manage")
    public Result<Long> update(@PathVariable Long id, @RequestBody BizLaundryContent content) {
        content.setId(id);
        return Result.ok(laundryService.save(content));
    }

    @PostMapping("/laundry/{id}/publish")
    @RequirePerm("laundry:manage")
    public Result<Void> publish(@PathVariable Long id) {
        laundryService.publish(id);
        return Result.ok();
    }

    @PostMapping("/laundry/{id}/revoke")
    @RequirePerm("laundry:manage")
    public Result<Void> revoke(@PathVariable Long id) {
        laundryService.revoke(id);
        return Result.ok();
    }

    @DeleteMapping("/laundry/{id}")
    @RequirePerm("laundry:manage")
    public Result<Void> delete(@PathVariable Long id) {
        laundryService.delete(id);
        return Result.ok();
    }

    @GetMapping("/app/laundry")
    public Result<?> appList() {
        return Result.ok(laundryService.appList());
    }
}
