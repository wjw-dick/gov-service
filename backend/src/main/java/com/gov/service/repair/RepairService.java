package com.gov.service.repair;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.service.common.BizException;
import com.gov.service.config.LoginUser;
import com.gov.service.config.UserContext;
import com.gov.service.domain.BizRepairArea;
import com.gov.service.domain.BizRepairStaff;
import com.gov.service.domain.BizRepairTeam;
import com.gov.service.domain.WorkOrder;
import com.gov.service.mapper.BizRepairAreaMapper;
import com.gov.service.mapper.BizRepairStaffMapper;
import com.gov.service.mapper.BizRepairTeamMapper;
import com.gov.service.support.AuditService;
import com.gov.service.workorder.WorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RepairService {
    private final BizRepairAreaMapper areaMapper;
    private final BizRepairTeamMapper teamMapper;
    private final BizRepairStaffMapper staffMapper;
    private final WorkOrderService workOrderService;
    private final AuditService auditService;

    public RepairService(BizRepairAreaMapper areaMapper, BizRepairTeamMapper teamMapper,
                         BizRepairStaffMapper staffMapper, WorkOrderService workOrderService,
                         AuditService auditService) {
        this.areaMapper = areaMapper;
        this.teamMapper = teamMapper;
        this.staffMapper = staffMapper;
        this.workOrderService = workOrderService;
        this.auditService = auditService;
    }

    public List<Map<String, Object>> areaTree() {
        List<BizRepairArea> areas = areaMapper.selectList(new LambdaQueryWrapper<BizRepairArea>()
                .orderByAsc(BizRepairArea::getSort).orderByAsc(BizRepairArea::getId));
        Map<Long, Map<String, Object>> nodes = new LinkedHashMap<>();
        for (BizRepairArea area : areas) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", area.getId());
            node.put("parentId", area.getParentId());
            node.put("areaName", area.getAreaName());
            node.put("level", area.getLevel());
            node.put("sort", area.getSort());
            node.put("status", area.getStatus());
            node.put("children", new ArrayList<Map<String, Object>>());
            nodes.put(area.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Map<String, Object> node : nodes.values()) {
            Map<String, Object> parent = nodes.get(((Number) node.get("parentId")).longValue());
            if (parent == null) {
                roots.add(node);
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
                children.add(node);
            }
        }
        return roots;
    }

    public Long saveArea(BizRepairArea area) {
        if (!StringUtils.hasText(area.getAreaName())) {
            throw new BizException("区域名称不能为空");
        }
        if (area.getParentId() == null) {
            area.setParentId(0L);
        }
        if (area.getId() == null) {
            area.setStatus(area.getStatus() == null ? 1 : area.getStatus());
            area.setSort(area.getSort() == null ? 0 : area.getSort());
            areaMapper.insert(area);
        } else {
            areaMapper.updateById(area);
        }
        auditService.success("报修服务", "保存维修区域", area.getAreaName());
        return area.getId();
    }

    public void deleteArea(Long id) {
        Long children = areaMapper.selectCount(new LambdaQueryWrapper<BizRepairArea>()
                .eq(BizRepairArea::getParentId, id));
        if (children > 0) {
            throw new BizException("请先删除下级区域");
        }
        areaMapper.deleteById(id);
    }

    public List<BizRepairTeam> teams() {
        return teamMapper.selectList(new LambdaQueryWrapper<BizRepairTeam>().orderByAsc(BizRepairTeam::getId));
    }

    public Long saveTeam(BizRepairTeam team) {
        if (!StringUtils.hasText(team.getTeamName())) {
            throw new BizException("班组名称不能为空");
        }
        if (team.getId() == null) {
            team.setStatus(1);
            teamMapper.insert(team);
        } else {
            teamMapper.updateById(team);
        }
        return team.getId();
    }

    public void deleteTeam(Long id) {
        teamMapper.deleteById(id);
    }

    public List<Map<String, Object>> staff() {
        List<BizRepairStaff> staffList = staffMapper.selectList(new LambdaQueryWrapper<BizRepairStaff>()
                .orderByAsc(BizRepairStaff::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (BizRepairStaff staff : staffList) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", staff.getId());
            map.put("userId", staff.getUserId());
            map.put("userName", staff.getUserName());
            map.put("teamId", staff.getTeamId());
            map.put("areaId", staff.getAreaId());
            map.put("status", staff.getStatus());
            BizRepairTeam team = staff.getTeamId() == null ? null : teamMapper.selectById(staff.getTeamId());
            map.put("teamName", team == null ? null : team.getTeamName());
            BizRepairArea area = staff.getAreaId() == null ? null : areaMapper.selectById(staff.getAreaId());
            map.put("areaName", area == null ? null : area.getAreaName());
            result.add(map);
        }
        return result;
    }

    public Long saveStaff(BizRepairStaff staff) {
        if (staff.getUserId() == null) {
            throw new BizException("请选择人员");
        }
        if (staff.getId() == null) {
            staff.setStatus(1);
            staffMapper.insert(staff);
        } else {
            staffMapper.updateById(staff);
        }
        return staff.getId();
    }

    public void deleteStaff(Long id) {
        staffMapper.deleteById(id);
    }

    public WorkOrder apply(WorkOrder order) {
        if (!StringUtils.hasText(order.getAreaName()) && order.getAreaId() != null) {
            BizRepairArea area = areaMapper.selectById(order.getAreaId());
            if (area != null) {
                order.setAreaName(area.getAreaName());
            }
        }
        order.setBusinessType("REPAIR");
        if (!StringUtils.hasText(order.getTitle())) {
            String typeName = switch (order.getRepairType() == null ? "" : order.getRepairType()) {
                case "WATER_ELEC" -> "水电维修";
                case "FURNITURE" -> "家具维修";
                case "COMPUTER" -> "电脑设备";
                default -> "报修";
            };
            order.setTitle(order.getAreaName() + " " + typeName);
        }
        return workOrderService.create(order, "PENDING_DISPATCH");
    }

    public WorkOrder supplement(WorkOrder order, String source) {
        LoginUser user = UserContext.get();
        order.setBusinessType("REPAIR");
        order.setSource(StringUtils.hasText(source) ? source : "SUPPLEMENT");
        if (!StringUtils.hasText(order.getApplicantName())) {
            order.setApplicantName(user.getRealName());
        }
        if (!StringUtils.hasText(order.getTitle())) {
            order.setTitle("补录报修-" + order.getApplicantName());
        }
        return workOrderService.create(order, "PENDING_DISPATCH");
    }

    public List<WorkOrder> mySupplements() {
        LoginUser user = UserContext.get();
        return workOrderService.page(1, 100, "REPAIR", null, null, null, null, "1", null).getRecords()
                .stream().filter(o -> "SUPPLEMENT".equals(o.getSource()) || "PHONE".equals(o.getSource())).toList();
    }

    public Map<String, Object> hours() {
        return workOrderService.hourStats(null, null);
    }
}
