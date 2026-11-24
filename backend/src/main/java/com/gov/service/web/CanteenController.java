package com.gov.service.web;

import com.gov.service.canteen.CanteenService;
import com.gov.service.common.Result;
import com.gov.service.config.RequirePerm;
import com.gov.service.domain.BizCanteen;
import com.gov.service.domain.BizDish;
import com.gov.service.domain.BizDishCategory;
import com.gov.service.domain.BizMealSchedule;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class CanteenController {
    private final CanteenService canteenService;

    public CanteenController(CanteenService canteenService) {
        this.canteenService = canteenService;
    }

    @GetMapping("/canteens")
    @RequirePerm("canteen:manage")
    public Result<?> canteens() {
        return Result.ok(canteenService.canteens());
    }

    @PostMapping("/canteens")
    @RequirePerm("canteen:manage")
    public Result<Long> createCanteen(@RequestBody BizCanteen canteen) {
        canteen.setId(null);
        return Result.ok(canteenService.saveCanteen(canteen));
    }

    @PutMapping("/canteens/{id}")
    @RequirePerm("canteen:manage")
    public Result<Long> updateCanteen(@PathVariable Long id, @RequestBody BizCanteen canteen) {
        canteen.setId(id);
        return Result.ok(canteenService.saveCanteen(canteen));
    }

    @DeleteMapping("/canteens/{id}")
    @RequirePerm("canteen:manage")
    public Result<Void> deleteCanteen(@PathVariable Long id) {
        canteenService.deleteCanteen(id);
        return Result.ok();
    }

    @GetMapping("/dish-categories")
    @RequirePerm("canteen:dish:manage")
    public Result<?> categories(@RequestParam(required = false) Long canteenId) {
        return Result.ok(canteenService.categories(canteenId));
    }

    @PostMapping("/dish-categories")
    @RequirePerm("canteen:dish:manage")
    public Result<Long> createCategory(@RequestBody BizDishCategory category) {
        category.setId(null);
        return Result.ok(canteenService.saveCategory(category));
    }

    @PutMapping("/dish-categories/{id}")
    @RequirePerm("canteen:dish:manage")
    public Result<Long> updateCategory(@PathVariable Long id, @RequestBody BizDishCategory category) {
        category.setId(id);
        return Result.ok(canteenService.saveCategory(category));
    }

    @DeleteMapping("/dish-categories/{id}")
    @RequirePerm("canteen:dish:manage")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        canteenService.deleteCategory(id);
        return Result.ok();
    }

    @GetMapping("/dishes")
    @RequirePerm("canteen:dish:manage")
    public Result<?> dishes(@RequestParam(required = false) Long canteenId,
                            @RequestParam(required = false) Long categoryId) {
        return Result.ok(canteenService.dishes(canteenId, categoryId));
    }

    @PostMapping("/dishes")
    @RequirePerm("canteen:dish:manage")
    public Result<Long> createDish(@RequestBody BizDish dish) {
        dish.setId(null);
        return Result.ok(canteenService.saveDish(dish));
    }

    @PutMapping("/dishes/{id}")
    @RequirePerm("canteen:dish:manage")
    public Result<Long> updateDish(@PathVariable Long id, @RequestBody BizDish dish) {
        dish.setId(id);
        return Result.ok(canteenService.saveDish(dish));
    }

    @DeleteMapping("/dishes/{id}")
    @RequirePerm("canteen:dish:manage")
    public Result<Void> deleteDish(@PathVariable Long id) {
        canteenService.deleteDish(id);
        return Result.ok();
    }

    @GetMapping("/meal-schedules")
    @RequirePerm("canteen:schedule:manage")
    public Result<?> schedules(@RequestParam(required = false) Long canteenId,
                               @RequestParam(required = false) String date) {
        return Result.ok(canteenService.schedules(canteenId, date));
    }

    @PostMapping("/meal-schedules")
    @RequirePerm("canteen:schedule:manage")
    public Result<Long> createSchedule(@RequestBody BizMealSchedule schedule) {
        schedule.setId(null);
        return Result.ok(canteenService.saveSchedule(schedule));
    }

    @PutMapping("/meal-schedules/{id}")
    @RequirePerm("canteen:schedule:manage")
    public Result<Long> updateSchedule(@PathVariable Long id, @RequestBody BizMealSchedule schedule) {
        schedule.setId(id);
        return Result.ok(canteenService.saveSchedule(schedule));
    }

    @PostMapping("/meal-schedules/{id}/revoke")
    @RequirePerm("canteen:schedule:manage")
    public Result<Void> revokeSchedule(@PathVariable Long id) {
        canteenService.revokeSchedule(id);
        return Result.ok();
    }

    @DeleteMapping("/meal-schedules/{id}")
    @RequirePerm("canteen:schedule:manage")
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        canteenService.deleteSchedule(id);
        return Result.ok();
    }

    @GetMapping("/canteen/orders")
    @RequirePerm("canteen:order:list")
    public Result<?> orders(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) Long canteenId,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String date) {
        return Result.ok(canteenService.orders(page, size, canteenId, status, date));
    }

    @PostMapping("/canteen/orders/{id}/complete")
    @RequirePerm("canteen:order:list")
    public Result<Void> completeOrder(@PathVariable Long id) {
        canteenService.completeOrder(id);
        return Result.ok();
    }

    @GetMapping("/canteen/evaluations")
    @RequirePerm("canteen:eval:list")
    public Result<?> evaluations(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false) Integer score) {
        return Result.ok(canteenService.evaluations(page, size, score));
    }

    @GetMapping("/app/canteen/schedules")
    public Result<?> appSchedules(@RequestParam(required = false) String date,
                                  @RequestParam(required = false) Long canteenId) {
        return Result.ok(canteenService.appSchedules(date, canteenId));
    }

    @PostMapping("/app/canteen/reserve")
    public Result<?> reserve(@RequestBody Map<String, Object> body) {
        Long scheduleId = ((Number) body.get("scheduleId")).longValue();
        Long dishId = body.get("dishId") == null ? null : ((Number) body.get("dishId")).longValue();
        int quantity = body.get("quantity") == null ? 1 : ((Number) body.get("quantity")).intValue();
        return Result.ok(canteenService.reserve(scheduleId, dishId, quantity));
    }

    @GetMapping("/app/canteen/orders")
    public Result<?> myOrders() {
        return Result.ok(canteenService.myOrders());
    }

    @PostMapping("/app/canteen/orders/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        canteenService.cancelOrder(id, body == null ? null : String.valueOf(body.getOrDefault("reason", "")));
        return Result.ok();
    }

    @PostMapping("/app/canteen/orders/{id}/evaluate")
    public Result<Void> evaluate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        int score = ((Number) body.getOrDefault("score", 5)).intValue();
        canteenService.evaluate(id, score, body.get("content") == null ? null : String.valueOf(body.get("content")));
        return Result.ok();
    }
}
