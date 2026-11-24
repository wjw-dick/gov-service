package com.gov.service.web;

import com.gov.service.open.OpenApiService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/open/api/v1")
public class OpenApiController {
    private final OpenApiService openApiService;

    public OpenApiController(OpenApiService openApiService) {
        this.openApiService = openApiService;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping(HttpServletRequest request) {
        return openApiService.execute(request, "ping", () -> {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("status", "ok");
            data.put("time", java.time.LocalDateTime.now());
            return data;
        });
    }

    @GetMapping("/orgs")
    public Map<String, Object> orgs(HttpServletRequest request) {
        return openApiService.execute(request, "orgs", openApiService::orgs);
    }

    @GetMapping("/workorders")
    public Map<String, Object> workOrders(HttpServletRequest request,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) String status) {
        return openApiService.execute(request, "workorders",
                () -> openApiService.workOrders(page, size, status));
    }

    @GetMapping("/notices")
    public Map<String, Object> notices(HttpServletRequest request,
                                       @RequestParam(defaultValue = "10") int size) {
        return openApiService.execute(request, "notices", () -> openApiService.notices(size));
    }
}
