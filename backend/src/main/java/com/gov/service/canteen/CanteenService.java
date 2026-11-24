package com.gov.service.canteen;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.*;
import com.gov.service.mapper.*;
import com.gov.service.support.AuditService;
import com.gov.service.support.CodeService;
import com.gov.service.support.NotifyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CanteenService {
    private final BizCanteenMapper canteenMapper;
    private final BizDishCategoryMapper categoryMapper;
    private final BizDishMapper dishMapper;
    private final BizMealScheduleMapper scheduleMapper;
    private final BizCanteenOrderMapper orderMapper;
    private final BizCanteenEvaluationMapper evaluationMapper;
    private final CodeService codeService;
    private final NotifyService notifyService;
    private final AuditService auditService;

    public CanteenService(BizCanteenMapper canteenMapper, BizDishCategoryMapper categoryMapper,
                          BizDishMapper dishMapper, BizMealScheduleMapper scheduleMapper,
                          BizCanteenOrderMapper orderMapper, BizCanteenEvaluationMapper evaluationMapper,
                          CodeService codeService, NotifyService notifyService, AuditService auditService) {
        this.canteenMapper = canteenMapper;
        this.categoryMapper = categoryMapper;
        this.dishMapper = dishMapper;
        this.scheduleMapper = scheduleMapper;
        this.orderMapper = orderMapper;
        this.evaluationMapper = evaluationMapper;
        this.codeService = codeService;
        this.notifyService = notifyService;
        this.auditService = auditService;
    }

    public List<BizCanteen> canteens() {
        LoginUser user = UserContext.get();
        LambdaQueryWrapper<BizCanteen> wrapper = new LambdaQueryWrapper<BizCanteen>()
                .orderByAsc(BizCanteen::getId);
        if (isCanteenManagerOnly(user)) {
            wrapper.and(w -> w.eq(BizCanteen::getManagerId, user.getUserId())
                    .or().eq(BizCanteen::getScope, "ALL"));
        }
        return canteenMapper.selectList(wrapper);
    }

    public Long saveCanteen(BizCanteen canteen) {
        if (!StringUtils.hasText(canteen.getCanteenName())) {
            throw new BizException("食堂名称不能为空");
        }
        if (canteen.getId() == null) {
            canteen.setStatus(1);
            canteenMapper.insert(canteen);
        } else {
            canteenMapper.updateById(canteen);
        }
        auditService.success("餐饮管理", "保存食堂", canteen.getCanteenName());
        return canteen.getId();
    }

    public void deleteCanteen(Long id) {
        canteenMapper.deleteById(id);
        categoryMapper.delete(new LambdaQueryWrapper<BizDishCategory>().eq(BizDishCategory::getCanteenId, id));
        dishMapper.delete(new LambdaQueryWrapper<BizDish>().eq(BizDish::getCanteenId, id));
        auditService.success("餐饮管理", "删除食堂", String.valueOf(id));
    }

    public List<BizDishCategory> categories(Long canteenId) {
        return categoryMapper.selectList(new LambdaQueryWrapper<BizDishCategory>()
                .eq(canteenId != null, BizDishCategory::getCanteenId, canteenId)
                .orderByAsc(BizDishCategory::getSort));
    }

    public Long saveCategory(BizDishCategory category) {
        if (category.getId() == null) {
            category.setStatus(1);
            category.setSort(category.getSort() == null ? 0 : category.getSort());
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
        return category.getId();
    }

    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
    }

    public List<BizDish> dishes(Long canteenId, Long categoryId) {
        return dishMapper.selectList(new LambdaQueryWrapper<BizDish>()
                .eq(canteenId != null, BizDish::getCanteenId, canteenId)
                .eq(categoryId != null, BizDish::getCategoryId, categoryId)
                .orderByAsc(BizDish::getId));
    }

    public Long saveDish(BizDish dish) {
        if (!StringUtils.hasText(dish.getDishName())) {
            throw new BizException("餐品名称不能为空");
        }
        if (dish.getId() == null) {
            dish.setStatus(dish.getStatus() == null ? 1 : dish.getStatus());
            dishMapper.insert(dish);
        } else {
            dishMapper.updateById(dish);
        }
        return dish.getId();
    }

    public void deleteDish(Long id) {
        dishMapper.deleteById(id);
    }

    public List<BizMealSchedule> schedules(Long canteenId, String date) {
        LambdaQueryWrapper<BizMealSchedule> wrapper = new LambdaQueryWrapper<BizMealSchedule>()
                .eq(canteenId != null, BizMealSchedule::getCanteenId, canteenId)
                .orderByDesc(BizMealSchedule::getScheduleDate);
        if (StringUtils.hasText(date)) {
            wrapper.eq(BizMealSchedule::getScheduleDate, LocalDate.parse(date));
        }
        return scheduleMapper.selectList(wrapper);
    }

    public Long saveSchedule(BizMealSchedule schedule) {
        if (schedule.getCanteenId() == null || schedule.getScheduleDate() == null) {
            throw new BizException("请选择食堂与供应日期");
        }
        if (schedule.getCapacity() == null || schedule.getCapacity() < 0) {
            throw new BizException("可预订量必须大于等于 0");
        }
        if (schedule.getId() == null) {
            schedule.setBooked(0);
            schedule.setStatus(StringUtils.hasText(schedule.getStatus()) ? schedule.getStatus() : "PUBLISHED");
            scheduleMapper.insert(schedule);
        } else {
            BizMealSchedule db = scheduleMapper.selectById(schedule.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "日程不存在");
            }
            if (schedule.getCapacity() < db.getBooked()) {
                throw new BizException("可预订量不能小于已预约数量");
            }
            db.setScheduleDate(schedule.getScheduleDate());
            db.setMealType(schedule.getMealType());
            db.setScene(schedule.getScene());
            db.setCapacity(schedule.getCapacity());
            db.setRemark(schedule.getRemark());
            db.setStatus(schedule.getStatus());
            scheduleMapper.updateById(db);
        }
        auditService.success("餐饮管理", "保存日程", String.valueOf(schedule.getScheduleDate()));
        return schedule.getId();
    }

    public void revokeSchedule(Long id) {
        BizMealSchedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "日程不存在");
        }
        schedule.setStatus("REVOKED");
        scheduleMapper.updateById(schedule);
        auditService.success("餐饮管理", "撤回日程", String.valueOf(id));
    }

    public void deleteSchedule(Long id) {
        scheduleMapper.deleteById(id);
    }

    public PageResult<Map<String, Object>> orders(int page, int size, Long canteenId, String status, String date) {
        LambdaQueryWrapper<BizCanteenOrder> wrapper = new LambdaQueryWrapper<>();
        LoginUser user = UserContext.get();
        List<Long> scopedCanteenIds = scopedCanteenIds(user);
        if (scopedCanteenIds != null) {
            if (scopedCanteenIds.isEmpty()) {
                return PageResult.of(List.of(), 0, page, size);
            }
            wrapper.in(BizCanteenOrder::getCanteenId, scopedCanteenIds);
        }
        if (canteenId != null) {
            wrapper.eq(BizCanteenOrder::getCanteenId, canteenId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizCanteenOrder::getStatus, status);
        }
        wrapper.orderByDesc(BizCanteenOrder::getCreatedAt);
        Page<BizCanteenOrder> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(order -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("scheduleId", order.getScheduleId());
            map.put("canteenId", order.getCanteenId());
            map.put("dishName", order.getDishName());
            map.put("userName", order.getUserName());
            map.put("quantity", order.getQuantity());
            map.put("amount", order.getAmount());
            map.put("status", order.getStatus());
            map.put("createdAt", order.getCreatedAt());
            BizMealSchedule schedule = scheduleMapper.selectById(order.getScheduleId());
            if (schedule != null) {
                map.put("scheduleDate", schedule.getScheduleDate());
                map.put("mealType", schedule.getMealType());
                map.put("scene", schedule.getScene());
            }
            return map;
        }).toList();
        return PageResult.of(records, result.getTotal(), page, size);
    }

    public void completeOrder(Long id) {
        BizCanteenOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!"RESERVED".equals(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "仅已预约订单可标记完成");
        }
        order.setStatus("COMPLETED");
        orderMapper.updateById(order);
    }

    public PageResult<Map<String, Object>> evaluations(int page, int size, Integer score) {
        LambdaQueryWrapper<BizCanteenEvaluation> wrapper = new LambdaQueryWrapper<>();
        if (score != null) {
            wrapper.eq(BizCanteenEvaluation::getScore, score);
        }
        wrapper.orderByDesc(BizCanteenEvaluation::getCreatedAt);
        Page<BizCanteenEvaluation> result = evaluationMapper.selectPage(new Page<>(page, size), wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(e -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", e.getId());
            map.put("orderId", e.getOrderId());
            map.put("score", e.getScore());
            map.put("content", e.getContent());
            map.put("createdAt", e.getCreatedAt());
            BizCanteenOrder order = orderMapper.selectById(e.getOrderId());
            if (order != null) {
                map.put("orderNo", order.getOrderNo());
                map.put("dishName", order.getDishName());
                map.put("userName", order.getUserName());
            }
            return map;
        }).toList();
        return PageResult.of(records, result.getTotal(), page, size);
    }

    public List<Map<String, Object>> appSchedules(String date, Long canteenId) {
        LocalDate day = StringUtils.hasText(date) ? LocalDate.parse(date) : LocalDate.now();
        LambdaQueryWrapper<BizMealSchedule> wrapper = new LambdaQueryWrapper<BizMealSchedule>()
                .eq(BizMealSchedule::getScheduleDate, day)
                .eq(BizMealSchedule::getStatus, "PUBLISHED")
                .ge(BizMealSchedule::getCapacity, 1)
                .orderByAsc(BizMealSchedule::getCanteenId)
                .orderByAsc(BizMealSchedule::getMealType);
        if (canteenId != null) {
            wrapper.eq(BizMealSchedule::getCanteenId, canteenId);
        }
        List<BizMealSchedule> schedules = scheduleMapper.selectList(wrapper);
        return schedules.stream().map(schedule -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", schedule.getId());
            map.put("canteenId", schedule.getCanteenId());
            BizCanteen canteen = canteenMapper.selectById(schedule.getCanteenId());
            map.put("canteenName", canteen == null ? "" : canteen.getCanteenName());
            map.put("scheduleDate", schedule.getScheduleDate());
            map.put("mealType", schedule.getMealType());
            map.put("scene", schedule.getScene());
            map.put("capacity", schedule.getCapacity());
            map.put("booked", schedule.getBooked());
            map.put("remain", Math.max(0, schedule.getCapacity() - schedule.getBooked()));
            map.put("remark", schedule.getRemark());
            map.put("dishes", dishes(schedule.getCanteenId(), null));
            return map;
        }).toList();
    }

    @Transactional
    public BizCanteenOrder reserve(Long scheduleId, Long dishId, int quantity) {
        LoginUser user = UserContext.get();
        if (quantity <= 0) {
            throw new BizException("预约数量必须大于 0");
        }
        BizMealSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "日程不存在");
        }
        if (!"PUBLISHED".equals(schedule.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "该日程已撤回，暂不可预约");
        }
        if (schedule.getScheduleDate().isBefore(LocalDate.now())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "该日程已过期");
        }
        int updated = scheduleMapper.update(null, new LambdaUpdateWrapper<BizMealSchedule>()
                .setSql("booked = booked + " + quantity)
                .eq(BizMealSchedule::getId, scheduleId)
                .eq(BizMealSchedule::getStatus, "PUBLISHED")
                .apply("booked + {0} <= capacity", quantity));
        if (updated == 0) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "该餐次已售罄，请选择其他日程");
        }
        BizDish dish = dishId == null ? null : dishMapper.selectById(dishId);
        BizCanteenOrder order = new BizCanteenOrder();
        order.setOrderNo(codeService.next("CY"));
        order.setScheduleId(scheduleId);
        order.setCanteenId(schedule.getCanteenId());
        order.setDishId(dishId);
        order.setDishName(dish == null ? "食堂餐食" : dish.getDishName());
        order.setUserId(user.getUserId());
        order.setUserName(user.getRealName());
        order.setQuantity(quantity);
        order.setAmount(dish == null ? BigDecimal.ZERO : dish.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus("RESERVED");
        orderMapper.insert(order);
        notifyService.send(user.getUserId(), "预约成功", "预约编号：" + order.getOrderNo(), "CANTEEN", order.getId());
        return order;
    }

    @Transactional
    public void cancelOrder(Long id, String reason) {
        LoginUser user = UserContext.get();
        BizCanteenOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!user.getUserId().equals(order.getUserId())
                && !user.getRoleCodes().contains("TENANT_ADMIN")
                && !user.getRoleCodes().contains("CANTEEN_ADMIN")) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能取消本人预约");
        }
        if (!"RESERVED".equals(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "当前状态不可取消");
        }
        order.setStatus("CANCELLED");
        order.setCancelReason(reason);
        orderMapper.updateById(order);
        scheduleMapper.update(null, new LambdaUpdateWrapper<BizMealSchedule>()
                .setSql("booked = GREATEST(booked - " + order.getQuantity() + ", 0)")
                .eq(BizMealSchedule::getId, order.getScheduleId()));
    }

    public List<BizCanteenOrder> myOrders() {
        LoginUser user = UserContext.get();
        return orderMapper.selectList(new LambdaQueryWrapper<BizCanteenOrder>()
                .eq(BizCanteenOrder::getUserId, user.getUserId())
                .orderByDesc(BizCanteenOrder::getCreatedAt));
    }

    public void evaluate(Long orderId, int score, String content) {
        LoginUser user = UserContext.get();
        BizCanteenOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!user.getUserId().equals(order.getUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能评价本人订单");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "仅已完成订单可评价");
        }
        Long exists = evaluationMapper.selectCount(new LambdaQueryWrapper<BizCanteenEvaluation>()
                .eq(BizCanteenEvaluation::getOrderId, orderId));
        if (exists > 0) {
            throw new BizException(ErrorCode.STATUS_CONFLICT, "该订单已评价");
        }
        BizCanteenEvaluation evaluation = new BizCanteenEvaluation();
        evaluation.setOrderId(orderId);
        evaluation.setScore(score);
        evaluation.setContent(content);
        evaluationMapper.insert(evaluation);
        order.setStatus("EVALUATED");
        orderMapper.updateById(order);
    }

    private boolean isCanteenManagerOnly(LoginUser user) {
        return user != null && user.getRoleCodes() != null
                && user.getRoleCodes().contains("CANTEEN_ADMIN")
                && !user.getRoleCodes().contains("TENANT_ADMIN");
    }

    private List<Long> scopedCanteenIds(LoginUser user) {
        if (!isCanteenManagerOnly(user)) {
            return null;
        }
        return canteenMapper.selectList(new LambdaQueryWrapper<BizCanteen>()
                        .and(w -> w.eq(BizCanteen::getManagerId, user.getUserId())
                                .or().eq(BizCanteen::getScope, "ALL")))
                .stream().map(BizCanteen::getId).toList();
    }
}
