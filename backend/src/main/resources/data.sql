-- 初始化数据（幂等）
SET NAMES utf8mb4;

-- 平台套餐与租户
INSERT INTO platform_plan (id, plan_code, plan_name, price_per_seat, price_per_gb, period_months, seat_limit, org_limit, storage_quota_gb, sms_quota, api_quota, trial_days, status, remark)
VALUES (1, 'STANDARD', '标准版', 120.00, 20.00, 12, 500, 50, 100, 50000, 500000, 14, 1, '机关单位标准套餐')
ON DUPLICATE KEY UPDATE plan_name = VALUES(plan_name);

INSERT INTO platform_tenant (id, tenant_code, tenant_name, industry, contact_name, contact_phone, plan_id, status, trial_end_at, expire_at, seat_limit, org_limit, storage_quota_gb, sms_quota, api_quota, remark)
VALUES (1, 'yuanbenji', '院本级', '机关', '张主任', '010-88880000', 1, 'ACTIVE', NULL, '2027-12-31 23:59:59', 500, 50, 100, 50000, 500000, '本期首个租户，一区/二区/三区为组织节点')
ON DUPLICATE KEY UPDATE tenant_name = VALUES(tenant_name);

INSERT INTO platform_admin (id, username, password, real_name, role_code, status)
VALUES (1, 'admin', 'pbkdf2$120000$F2msBdnwCI5bApY+ZP1skQ==$JsJOITqqydQPMt9ogl/3PR8E4zixWIrCn6rpUYLk4Ig=', '平台管理员', 'PLATFORM_SUPER', 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name);

INSERT IGNORE INTO platform_bill (id, tenant_id, bill_period, item_type, quantity, unit_price, amount, status, remark)
VALUES (1, 1, '2026-11', 'SEAT', 10, 120.00, 1200.00, 'UNPAID', '按席位计费'),
       (2, 1, '2026-11', 'STORAGE', 20, 20.00, 400.00, 'UNPAID', '按存储 GB 计费');

INSERT INTO platform_announcement (id, title, content, target_type, status, publish_at)
VALUES (1, '平台 V1.0 上线通知', '<p>机关服务平台 V1.0 已完成部署，正式进入试运行阶段。</p>', 'ALL', 'PUBLISHED', NOW())
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 组织节点：一区/二区/三区为租户内组织节点
INSERT INTO sys_org (id, tenant_id, parent_id, org_name, org_type, sort, status) VALUES
(1, 1, 0, '院本级', 'ORG', 1, 1),
(2, 1, 1, '一区', 'AREA', 1, 1),
(3, 1, 1, '二区', 'AREA', 2, 1),
(4, 1, 1, '三区', 'AREA', 3, 1),
(5, 1, 1, '办公室', 'DEPT', 4, 1),
(6, 1, 1, '后勤保障部', 'DEPT', 5, 1),
(7, 1, 1, '政治部', 'DEPT', 6, 1)
ON DUPLICATE KEY UPDATE org_name = VALUES(org_name);

-- 角色
INSERT INTO sys_role (id, tenant_id, role_code, role_name, data_scope, status, remark) VALUES
(1, 1, 'TENANT_ADMIN', '租户管理员', 'ALL', 1, '本租户全部业务与配置'),
(2, 1, 'REPAIR_CENTER', '报修中心', 'ALL', 1, '全部报修工单派单与监管'),
(3, 1, 'MAINTAINER', '维修人员', 'ALL', 1, '本人工单处置'),
(4, 1, 'CANTEEN_ADMIN', '食堂管理员', 'ALL', 1, '本食堂餐品、日程与订单'),
(5, 1, 'DISPATCHER', '用车调度', 'ALL', 1, '车辆调度与司机计划'),
(6, 1, 'VEHICLE_MANAGER', '车辆管理员', 'ALL', 1, '车辆台账与统计'),
(7, 1, 'INSPECTION_MANAGER', '代检管理', 'ALL', 1, '代检申请指派与记录'),
(8, 1, 'APPROVER', '审批人员', 'DEPT', 1, '户籍、通信审批'),
(9, 1, 'DEPT_LEADER', '部门领导', 'DEPT', 1, '本部门用车审批'),
(10, 1, 'PUBLISHER', '信息发布员', 'ALL', 1, '公告与洗衣信息发布'),
(11, 1, 'FEEDBACK_MANAGER', '归口管理', 'ALL', 1, '意见反馈分流与汇总'),
(12, 1, 'STAFF', '干警', 'DEPT', 1, '申请端用户'),
(13, 1, 'DRIVER', '驾驶员', 'ALL', 1, '司机计划执行')
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name);

-- 用户（初始密码见 README 交付说明：Admin@123 / Repair@123 / Fixer@123 / Canteen@123 / Dispatch@123 / Approve@123 / Leader@123 / Staff@123）
INSERT INTO sys_user (id, tenant_id, username, password, real_name, phone, org_id, area_id, dept_name, user_type, status, two_factor_enabled, created_by) VALUES
(1, 1, 'admin', 'pbkdf2$120000$F2msBdnwCI5bApY+ZP1skQ==$JsJOITqqydQPMt9ogl/3PR8E4zixWIrCn6rpUYLk4Ig=', '系统管理员', '13800000001', 5, 2, '办公室', 'ADMIN', 1, 0, 1),
(2, 1, 'repair', 'pbkdf2$120000$G0oeAW37VRo52SS4ptbo7Q==$fYBpdI9pjI2+sKc9qd1RYyRxcWzGatdi2k5lEBWn3vQ=', '报修中心-李工', '13800000002', 6, 2, '后勤保障部', 'STAFF', 1, 0, 1),
(3, 1, 'fixer', 'pbkdf2$120000$Q7+lbFSNZLmmnirMZlOHJA==$yBkhImQeVTEYubA1CHQg56sDYcdAXyImS6NrE+C/oW8=', '维修人员-王师傅', '13800000003', 6, 2, '后勤保障部', 'MAINTAINER', 1, 0, 1),
(4, 1, 'canteen', 'pbkdf2$120000$l3DxjUl8H1aHm0hy/BMONw==$uripXWSXb7D5Nxxb2dYWiT/3qro0Qn/j0ZJ6fX54jnY=', '食堂管理员-赵姐', '13800000004', 6, 2, '后勤保障部', 'WAITER', 1, 0, 1),
(5, 1, 'dispatch', 'pbkdf2$120000$9A5edlv+74fO5WqeMteKmw==$MVvVHov57BZK6i13+MK/oQkQjFMaeuk0Yu2P8Rh4wSw=', '车辆调度-刘调度', '13800000005', 6, 2, '后勤保障部', 'STAFF', 1, 0, 1),
(6, 1, 'approver', 'pbkdf2$120000$198tKoFOxLJoCOtc4l7taQ==$QjtaMA0aLOBINAqQ3tOc7GmyJR4ur+z1AgeKRjsDmhg=', '审批人员-陈主任', '13800000006', 5, 2, '办公室', 'STAFF', 1, 0, 1),
(7, 1, 'leader', 'pbkdf2$120000$fv9yAw2eib/Rohn/Z/hPAg==$ZFje/xtXZQNbbcNpNVQOiR+6CT4kvnIny9zgOxO+SZo=', '部门领导-孙主任', '13800000007', 5, 2, '办公室', 'STAFF', 1, 0, 1),
(8, 1, 'zhangsan', 'pbkdf2$120000$A3evWbZcJpzuC8xDBI48QA==$OdKotnT3/m6PNjvlz9IPCuUXPibttpFd5WL0ARuNqVI=', '张三', '13800000008', 5, 2, '办公室', 'STAFF', 1, 0, 1),
(9, 1, 'driver', 'pbkdf2$120000$A3evWbZcJpzuC8xDBI48QA==$OdKotnT3/m6PNjvlz9IPCuUXPibttpFd5WL0ARuNqVI=', '驾驶员-周师傅', '13800000009', 6, 2, '后勤保障部', 'DRIVER', 1, 0, 1),
(10, 1, 'inspection', 'pbkdf2$120000$A3evWbZcJpzuC8xDBI48QA==$OdKotnT3/m6PNjvlz9IPCuUXPibttpFd5WL0ARuNqVI=', '代检管理-吴工', '13800000010', 6, 2, '后勤保障部', 'STAFF', 1, 0, 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name);

INSERT IGNORE INTO sys_user_role (id, tenant_id, user_id, role_id) VALUES
(1, 1, 1, 1),
(2, 1, 2, 2),
(3, 1, 3, 3),
(4, 1, 4, 4),
(5, 1, 5, 5),
(6, 1, 5, 6),
(7, 1, 6, 8),
(8, 1, 7, 9),
(9, 1, 8, 12),
(10, 1, 9, 13),
(11, 1, 10, 7);

-- 菜单（PC 管理端）
INSERT INTO sys_menu (id, tenant_id, parent_id, menu_name, path, component, icon, menu_type, perms, end_type, sort, visible, status) VALUES
(1, 1, 0, '工作台', '/dashboard', 'dashboard/index', 'HomeFilled', 'MENU', 'dashboard:view', 'PC', 1, 1, 1),
(10, 1, 0, '通知公告', '/notice', 'notice/index', 'Bell', 'MENU', 'notice:list', 'PC', 5, 1, 1),
(11, 1, 10, '新增公告', NULL, NULL, NULL, 'BUTTON', 'notice:create', 'PC', 1, 1, 1),
(12, 1, 10, '编辑公告', NULL, NULL, NULL, 'BUTTON', 'notice:update', 'PC', 2, 1, 1),
(13, 1, 10, '删除公告', NULL, NULL, NULL, 'BUTTON', 'notice:delete', 'PC', 3, 1, 1),
(14, 1, 10, '发布与撤销', NULL, NULL, NULL, 'BUTTON', 'notice:publish', 'PC', 4, 1, 1),
(20, 1, 0, '餐饮服务', '/canteen', NULL, 'Dish', 'DIR', NULL, 'PC', 10, 1, 1),
(21, 1, 20, '食堂管理', '/canteen/canteens', 'canteen/canteens', NULL, 'MENU', 'canteen:manage', 'PC', 1, 1, 1),
(22, 1, 20, '餐品分类', '/canteen/categories', 'canteen/categories', NULL, 'MENU', 'canteen:dish:manage', 'PC', 2, 1, 1),
(23, 1, 20, '餐品管理', '/canteen/dishes', 'canteen/dishes', NULL, 'MENU', 'canteen:dish:manage', 'PC', 3, 1, 1),
(24, 1, 20, '日程管理', '/canteen/schedules', 'canteen/schedules', NULL, 'MENU', 'canteen:schedule:manage', 'PC', 4, 1, 1),
(25, 1, 20, '订单管理', '/canteen/orders', 'canteen/orders', NULL, 'MENU', 'canteen:order:list', 'PC', 5, 1, 1),
(26, 1, 20, '评价管理', '/canteen/evaluations', 'canteen/evaluations', NULL, 'MENU', 'canteen:eval:list', 'PC', 6, 1, 1),
(30, 1, 0, '洗衣服务', '/laundry', 'laundry/index', 'Brush', 'MENU', 'laundry:manage', 'PC', 15, 1, 1),
(40, 1, 0, '户籍服务', '/household', NULL, 'Document', 'DIR', NULL, 'PC', 20, 1, 1),
(41, 1, 40, '事项配置', '/household/items', 'household/items', NULL, 'MENU', 'household:item:manage', 'PC', 1, 1, 1),
(42, 1, 40, '申请记录', '/household/applications', 'household/applications', NULL, 'MENU', 'household:apply:list', 'PC', 2, 1, 1),
(43, 1, 40, '我的审批', '/household/approvals', 'household/approvals', NULL, 'MENU', 'household:approve', 'PC', 3, 1, 1),
(44, 1, 40, '借还统计', '/household/stats', 'household/stats', NULL, 'MENU', 'household:stats', 'PC', 4, 1, 1),
(50, 1, 0, '报修服务', '/repair', NULL, 'Tools', 'DIR', NULL, 'PC', 25, 1, 1),
(51, 1, 50, '维修区域', '/repair/areas', 'repair/areas', NULL, 'MENU', 'repair:area:manage', 'PC', 1, 1, 1),
(52, 1, 50, '班组人员', '/repair/teams', 'repair/teams', NULL, 'MENU', 'repair:team:manage', 'PC', 2, 1, 1),
(53, 1, 50, '维修工单', '/repair/orders', 'repair/orders', NULL, 'MENU', 'repair:order:list', 'PC', 3, 1, 1),
(54, 1, 50, '工单监管', '/repair/monitor', 'repair/monitor', NULL, 'MENU', 'repair:monitor', 'PC', 4, 1, 1),
(55, 1, 50, '补录管理', '/repair/supplement', 'repair/supplement', NULL, 'MENU', 'repair:supplement', 'PC', 5, 1, 1),
(56, 1, 50, '工时统计', '/repair/hours', 'repair/hours', NULL, 'MENU', 'repair:hours', 'PC', 6, 1, 1),
(60, 1, 0, '通信服务', '/telecom', NULL, 'Phone', 'DIR', NULL, 'PC', 30, 1, 1),
(61, 1, 60, '申请记录', '/telecom/applications', 'telecom/applications', NULL, 'MENU', 'telecom:record', 'PC', 1, 1, 1),
(62, 1, 60, '我的审批', '/telecom/approvals', 'telecom/approvals', NULL, 'MENU', 'telecom:approve', 'PC', 2, 1, 1),
(63, 1, 60, '通信统计', '/telecom/stats', 'telecom/stats', NULL, 'MENU', 'telecom:stats', 'PC', 3, 1, 1),
(70, 1, 0, '公务用车', '/vehicle', NULL, 'Van', 'DIR', NULL, 'PC', 35, 1, 1),
(71, 1, 70, '用车申请', '/vehicle/applications', 'vehicle/applications', NULL, 'MENU', 'vehicle:apply:list', 'PC', 1, 1, 1),
(72, 1, 70, '用车审批', '/vehicle/approvals', 'vehicle/approvals', NULL, 'MENU', 'vehicle:approve', 'PC', 2, 1, 1),
(73, 1, 70, '用车调度', '/vehicle/dispatch', 'vehicle/dispatch', NULL, 'MENU', 'vehicle:dispatch', 'PC', 3, 1, 1),
(74, 1, 70, '司机计划', '/vehicle/plans', 'vehicle/plans', NULL, 'MENU', 'vehicle:plan', 'PC', 4, 1, 1),
(75, 1, 70, '车辆台账', '/vehicle/cars', 'vehicle/cars', NULL, 'MENU', 'vehicle:manage', 'PC', 5, 1, 1),
(76, 1, 70, '用车统计', '/vehicle/stats', 'vehicle/stats', NULL, 'MENU', 'vehicle:stats', 'PC', 6, 1, 1),
(80, 1, 0, '维修代检', '/inspection', NULL, 'Aim', 'DIR', NULL, 'PC', 40, 1, 1),
(81, 1, 80, '申请管理', '/inspection/applications', 'inspection/applications', NULL, 'MENU', 'inspection:apply:list', 'PC', 1, 1, 1),
(82, 1, 80, '服务区域', '/inspection/areas', 'inspection/areas', NULL, 'MENU', 'inspection:area:manage', 'PC', 2, 1, 1),
(83, 1, 80, '服务人员', '/inspection/staff', 'inspection/staff', NULL, 'MENU', 'inspection:staff:manage', 'PC', 3, 1, 1),
(84, 1, 80, '服务工单', '/inspection/orders', 'inspection/orders', NULL, 'MENU', 'inspection:order', 'PC', 4, 1, 1),
(90, 1, 0, '意见反馈', '/feedback', 'feedback/index', 'ChatDotRound', 'MENU', 'feedback:record:list', 'PC', 45, 1, 1),
(95, 1, 0, '报表中心', '/reports', 'reports/index', 'TrendCharts', 'MENU', 'report:view', 'PC', 50, 1, 1),
(100, 1, 0, '系统配置', '/system', NULL, 'Setting', 'DIR', NULL, 'PC', 90, 1, 1),
(101, 1, 100, '用户管理', '/system/users', 'system/users', NULL, 'MENU', 'system:user:list', 'PC', 1, 1, 1),
(102, 1, 100, '角色权限', '/system/roles', 'system/roles', NULL, 'MENU', 'system:role:list', 'PC', 2, 1, 1),
(103, 1, 100, '菜单可视化', '/system/menus', 'system/menus', NULL, 'MENU', 'system:menu:list', 'PC', 3, 1, 1),
(104, 1, 100, '组织节点', '/system/orgs', 'system/orgs', NULL, 'MENU', 'system:org:list', 'PC', 4, 1, 1),
(105, 1, 100, '全局参数', '/system/params', 'system/params', NULL, 'MENU', 'system:param:list', 'PC', 5, 1, 1),
(106, 1, 100, '消息配置', '/system/message', 'system/message', NULL, 'MENU', 'system:config:view', 'PC', 6, 1, 1),
(107, 1, 100, 'SSO 配置', '/system/sso', 'system/sso', NULL, 'MENU', 'system:config:view', 'PC', 7, 1, 1),
(108, 1, 100, '对象存储', '/system/storage', 'system/storage', NULL, 'MENU', 'system:config:view', 'PC', 8, 1, 1),
(109, 1, 100, '审计日志', '/system/audit', 'system/audit', NULL, 'MENU', 'system:audit:list', 'PC', 9, 1, 1),
(110, 1, 0, '统一工单监管', '/workorders', 'workorders/index', 'List', 'MENU', 'workorder:monitor', 'PC', 55, 1, 1),
(111, 1, 100, '多端入口', '/system/entries', 'system/entries', NULL, 'MENU', 'system:entry:view', 'PC', 10, 1, 1),
(201, 1, 101, '新增用户', NULL, NULL, NULL, 'BUTTON', 'system:user:create', 'PC', 1, 1, 1),
(202, 1, 101, '编辑用户', NULL, NULL, NULL, 'BUTTON', 'system:user:update', 'PC', 2, 1, 1),
(203, 1, 101, '删除用户', NULL, NULL, NULL, 'BUTTON', 'system:user:delete', 'PC', 3, 1, 1),
(204, 1, 101, '重置密码', NULL, NULL, NULL, 'BUTTON', 'system:user:reset', 'PC', 4, 1, 1),
(211, 1, 102, '新增角色', NULL, NULL, NULL, 'BUTTON', 'system:role:create', 'PC', 1, 1, 1),
(212, 1, 102, '编辑角色', NULL, NULL, NULL, 'BUTTON', 'system:role:update', 'PC', 2, 1, 1),
(213, 1, 102, '删除角色', NULL, NULL, NULL, 'BUTTON', 'system:role:delete', 'PC', 3, 1, 1),
(221, 1, 103, '新增菜单', NULL, NULL, NULL, 'BUTTON', 'system:menu:create', 'PC', 1, 1, 1),
(222, 1, 103, '编辑菜单', NULL, NULL, NULL, 'BUTTON', 'system:menu:update', 'PC', 2, 1, 1),
(223, 1, 103, '删除菜单', NULL, NULL, NULL, 'BUTTON', 'system:menu:delete', 'PC', 3, 1, 1),
(231, 1, 104, '新增组织', NULL, NULL, NULL, 'BUTTON', 'system:org:create', 'PC', 1, 1, 1),
(232, 1, 104, '编辑组织', NULL, NULL, NULL, 'BUTTON', 'system:org:update', 'PC', 2, 1, 1),
(233, 1, 104, '删除组织', NULL, NULL, NULL, 'BUTTON', 'system:org:delete', 'PC', 3, 1, 1),
(241, 1, 105, '保存参数', NULL, NULL, NULL, 'BUTTON', 'system:param:update', 'PC', 1, 1, 1),
(251, 1, 106, '保存配置', NULL, NULL, NULL, 'BUTTON', 'system:config:update', 'PC', 1, 1, 1),
(252, 1, 107, '保存配置', NULL, NULL, NULL, 'BUTTON', 'system:config:update', 'PC', 1, 1, 1),
(253, 1, 108, '保存配置', NULL, NULL, NULL, 'BUTTON', 'system:config:update', 'PC', 1, 1, 1)
ON DUPLICATE KEY UPDATE menu_name = VALUES(menu_name);

-- 移动端菜单
INSERT INTO sys_menu (id, tenant_id, parent_id, menu_name, path, component, icon, menu_type, perms, end_type, sort, visible, status) VALUES
(401, 1, 0, '首页', '/pages/index/index', NULL, 'home', 'MENU', 'mp:home', 'MP_USER', 1, 1, 1),
(402, 1, 0, '公告', '/pages/notice/list', NULL, 'notice', 'MENU', 'notice:list', 'MP_USER', 2, 1, 1),
(403, 1, 0, '餐饮', '/pages/canteen/index', NULL, 'dish', 'MENU', 'canteen:reserve', 'MP_USER', 3, 1, 1),
(404, 1, 0, '报修', '/pages/repair/apply', NULL, 'repair', 'MENU', 'repair:apply', 'MP_USER', 4, 1, 1),
(405, 1, 0, '我的', '/pages/mine/index', NULL, 'mine', 'MENU', 'mp:mine', 'MP_USER', 5, 1, 1),
(501, 1, 0, '审批中心', '/pages/approval/list', NULL, 'approval', 'MENU', 'approval:list', 'MP_MANAGER', 1, 1, 1),
(502, 1, 0, '报修管理', '/pages/repair/manage', NULL, 'repair', 'MENU', 'repair:center', 'MP_MANAGER', 2, 1, 1),
(503, 1, 0, '用车调度', '/pages/vehicle/dispatch', NULL, 'van', 'MENU', 'vehicle:dispatch', 'MP_MANAGER', 3, 1, 1),
(504, 1, 0, '餐饮订单', '/pages/canteen/orders', NULL, 'dish', 'MENU', 'canteen:order:list', 'MP_MANAGER', 4, 1, 1),
(505, 1, 0, '代检指派', '/pages/inspection/assign', NULL, 'aim', 'MENU', 'inspection:order', 'MP_MANAGER', 5, 1, 1),
(506, 1, 0, '我的', '/pages/mine/index', NULL, 'mine', 'MENU', 'mp:mine', 'MP_MANAGER', 6, 1, 1)
ON DUPLICATE KEY UPDATE menu_name = VALUES(menu_name);

-- 角色菜单
INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 1, id FROM sys_menu WHERE tenant_id = 1;

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 12, id FROM sys_menu WHERE tenant_id = 1 AND (perms = 'dashboard:view' OR end_type = 'MP_USER');

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 2, id FROM sys_menu WHERE tenant_id = 1 AND (id IN (1, 110) OR perms IN ('repair:area:manage','repair:team:manage','repair:order:list','repair:monitor','repair:supplement','repair:hours','workorder:monitor') OR end_type = 'MP_MANAGER' AND perms IN ('repair:center','approval:list'));

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 3, id FROM sys_menu WHERE tenant_id = 1 AND (id IN (1, 53) OR perms = 'repair:order:list' OR end_type = 'MP_MANAGER' AND perms = 'repair:center' OR end_type = 'MP_USER' AND perms IN ('mp:home','mp:mine','repair:apply'));

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 4, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','canteen:manage','canteen:dish:manage','canteen:schedule:manage','canteen:order:list','canteen:eval:list') OR end_type = 'MP_MANAGER' AND perms = 'canteen:order:list');

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 5, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','vehicle:apply:list','vehicle:approve','vehicle:dispatch','vehicle:plan','vehicle:manage','vehicle:stats') OR end_type = 'MP_MANAGER' AND perms = 'vehicle:dispatch');

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 6, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','vehicle:apply:list','vehicle:dispatch','vehicle:plan','vehicle:manage','vehicle:stats'));

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 7, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','inspection:apply:list','inspection:area:manage','inspection:staff:manage','inspection:order') OR end_type = 'MP_MANAGER' AND perms = 'inspection:order');

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 8, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','household:approve','telecom:approve') OR id IN (43, 62) OR end_type = 'MP_MANAGER' AND perms = 'approval:list');

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 9, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','vehicle:approve') OR id = 72 OR end_type = 'MP_MANAGER' AND perms = 'approval:list');

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 10, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','notice:list','notice:create','notice:update','notice:delete','notice:publish','laundry:manage'));

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 11, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('dashboard:view','feedback:record:list','report:view'));

INSERT IGNORE INTO sys_role_menu (tenant_id, role_id, menu_id)
SELECT 1, 13, id FROM sys_menu WHERE tenant_id = 1 AND (perms IN ('mp:home','mp:mine','vehicle:plan') OR end_type = 'MP_USER' AND perms IN ('mp:home','mp:mine'));

-- 参数
INSERT INTO sys_param (id, tenant_id, param_key, param_value, remark) VALUES
(1, 1, 'unit_name', '院本级', '单位名称'),
(2, 1, 'repair_phone', '010-88880119', '紧急报修电话'),
(3, 1, 'reservation_cancel_minutes', '120', '预约取消截止（分钟）'),
(4, 1, 'work_hour_start_node', 'DISPATCH', '工时起算节点：DISPATCH/ARRIVE'),
(5, 1, 'work_hour_include_suspend', '0', '挂起时长是否计入工时'),
(6, 1, 'two_factor_enabled', '0', '管理端双因素开关'),
(7, 1, 'message_channels', 'IN_APP', '启用消息通道'),
(8, 1, 'login_fail_limit', '5', '登录失败锁定次数')
ON DUPLICATE KEY UPDATE param_value = VALUES(param_value);

INSERT INTO sys_config (id, tenant_id, config_type, config_json) VALUES
(1, 1, 'STORAGE', '{"driver":"LOCAL","localRoot":"D:/ai/gov-service/.runtime/uploads"}'),
(2, 1, 'SSO', '{"protocol":"NONE","baseUrl":"","clientId":""}'),
(3, 1, 'MESSAGE', '{"channels":{"IN_APP":true,"SMS":false,"MP_SUBSCRIBE":false,"PUSH":false},"smsChannel":"LOCAL_LOG"}')
ON DUPLICATE KEY UPDATE config_json = VALUES(config_json);

-- 字典
INSERT INTO sys_dict (id, tenant_id, dict_type, dict_label, dict_value, sort, status) VALUES
(1, 1, 'REPAIR_TYPE', '水电维修', 'WATER_ELEC', 1, 1),
(2, 1, 'REPAIR_TYPE', '家具维修', 'FURNITURE', 2, 1),
(3, 1, 'REPAIR_TYPE', '电脑设备', 'COMPUTER', 3, 1),
(4, 1, 'TELECOM_TYPE', '装电话', 'INSTALL', 1, 1),
(5, 1, 'TELECOM_TYPE', '移电话', 'MOVE', 2, 1),
(6, 1, 'TELECOM_TYPE', '改电话', 'MODIFY', 3, 1),
(7, 1, 'TELECOM_TYPE', '撤电话', 'REMOVE', 4, 1),
(8, 1, 'FEEDBACK_CATEGORY', '餐饮服务', 'CANTEEN', 1, 1),
(9, 1, 'FEEDBACK_CATEGORY', '车辆服务', 'VEHICLE', 2, 1),
(10, 1, 'FEEDBACK_CATEGORY', '维修服务', 'REPAIR', 3, 1),
(11, 1, 'FEEDBACK_CATEGORY', '其他建议', 'OTHER', 4, 1),
(12, 1, 'MEAL_TYPE', '早餐', 'BREAKFAST', 1, 1),
(13, 1, 'MEAL_TYPE', '午餐', 'LUNCH', 2, 1),
(14, 1, 'MEAL_TYPE', '晚餐', 'DINNER', 3, 1)
ON DUPLICATE KEY UPDATE dict_label = VALUES(dict_label);

-- 公告
INSERT INTO biz_notice (id, tenant_id, notice_no, title, content, scope, publish_at, status, published_at, created_by_name, created_by) VALUES
(1, 1, 'GG202611240001', '关于机关服务平台上线试运行的通知', '<p>机关服务平台即日起上线试运行，干警可通过申请端小程序或 H5 办理九类服务事项。</p>', 'ALL', NOW(), 'PUBLISHED', NOW(), '系统管理员', 1)
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 餐饮
INSERT INTO biz_canteen (id, tenant_id, canteen_name, manager_id, manager_name, scope, status) VALUES
(1, 1, '机关一食堂', 4, '食堂管理员-赵姐', 'SELF', 1),
(2, 1, '机关二食堂', 4, '食堂管理员-赵姐', 'ALL', 1)
ON DUPLICATE KEY UPDATE canteen_name = VALUES(canteen_name);

INSERT INTO biz_dish_category (id, tenant_id, canteen_id, category_name, sort, status) VALUES
(1, 1, 1, '主食', 1, 1),
(2, 1, 1, '热菜', 2, 1),
(3, 1, 1, '轻食', 3, 1),
(4, 1, 2, '烘焙', 1, 1)
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name);

INSERT INTO biz_dish (id, tenant_id, canteen_id, category_id, dish_name, spec, price, status) VALUES
(1, 1, 1, 1, '红烧排骨套餐', '份', 25.00, 1),
(2, 1, 1, 2, '清炒时蔬', '份', 12.00, 1),
(3, 1, 1, 1, '牛肉面', '碗', 18.00, 1),
(4, 1, 1, 3, '全麦三明治', '份', 15.00, 1),
(5, 1, 2, 4, '现烤面包', '个', 8.00, 1)
ON DUPLICATE KEY UPDATE dish_name = VALUES(dish_name);

INSERT INTO biz_meal_schedule (id, tenant_id, canteen_id, schedule_date, meal_type, scene, capacity, booked, status, remark) VALUES
(1, 1, 1, CURDATE(), 'LUNCH', 'WORKDAY_BOX', 100, 12, 'PUBLISHED', '工作日盒饭'),
(2, 1, 1, CURDATE(), 'DINNER', 'OFFICIAL', 40, 3, 'PUBLISHED', '公务用餐'),
(3, 1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'LUNCH', 'LIGHT_FOOD', 60, 0, 'PUBLISHED', '轻食'),
(4, 1, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'BREAKFAST', 'BAKERY', 80, 0, 'PUBLISHED', '面包房')
ON DUPLICATE KEY UPDATE capacity = VALUES(capacity), status = VALUES(status);

INSERT INTO biz_canteen_order (id, tenant_id, order_no, schedule_id, canteen_id, dish_id, dish_name, user_id, user_name, quantity, amount, status) VALUES
(1, 1, 'CY202611240001', 1, 1, 1, '红烧排骨套餐', 8, '张三', 1, 25.00, 'RESERVED')
ON DUPLICATE KEY UPDATE user_name = VALUES(user_name);

-- 洗衣
INSERT INTO biz_laundry_content (id, tenant_id, title, category, price, description, status, published_at, created_by) VALUES
(1, 1, '干警制服干洗', '干洗', '15 元/件', '<p>制服干洗服务，周一至周五 9:00-17:00 在一区洗衣房收件。</p>', 'PUBLISHED', NOW(), 1),
(2, 1, '床单被罩清洗', '水洗', '10 元/件', '<p>床单、被罩水洗服务，请自备标识。</p>', 'PUBLISHED', NOW(), 1)
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 户籍
INSERT INTO biz_household_item (id, tenant_id, item_name, need_attachment, approver_role, status) VALUES
(1, 1, '户籍证明借用', 1, 'APPROVER', 1),
(2, 1, '亲属关系证明', 1, 'APPROVER', 1),
(3, 1, '户籍材料复印', 0, 'APPROVER', 1)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name);

INSERT INTO biz_household_application (id, tenant_id, application_no, item_id, item_name, user_id, user_name, content, status, approver_id, approver_name, borrow_flag, borrow_date, due_date) VALUES
(1, 1, 'HJ202611240001', 1, '户籍证明借用', 8, '张三', '因办理子女入学需要借用户籍证明。', 'PENDING', 6, '审批人员-陈主任', 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 7 DAY))
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name);

-- 报修区域/班组/人员
INSERT INTO biz_repair_area (id, tenant_id, parent_id, area_name, level, sort, status) VALUES
(1, 1, 0, '一区', 'AREA', 1, 1),
(2, 1, 0, '二区', 'AREA', 2, 1),
(3, 1, 0, '三区', 'AREA', 3, 1),
(11, 1, 1, '1号楼', 'BUILDING', 1, 1),
(12, 1, 1, '2号楼', 'BUILDING', 2, 1),
(111, 1, 11, '1层', 'FLOOR', 1, 1),
(112, 1, 11, '2层', 'FLOOR', 2, 1),
(21, 1, 2, '3号楼', 'BUILDING', 1, 1),
(211, 1, 21, '1层', 'FLOOR', 1, 1),
(31, 1, 3, '5号楼', 'BUILDING', 1, 1)
ON DUPLICATE KEY UPDATE area_name = VALUES(area_name);

INSERT INTO biz_repair_team (id, tenant_id, team_name, center_name, status) VALUES
(1, 1, '水电维修班组', '报修中心', 1),
(2, 1, '综合维修班组', '报修中心', 1)
ON DUPLICATE KEY UPDATE team_name = VALUES(team_name);

INSERT INTO biz_repair_staff (id, tenant_id, user_id, user_name, team_id, area_id, status) VALUES
(1, 1, 3, '维修人员-王师傅', 1, 1, 1),
(2, 1, 10, '代检管理-吴工', 2, 3, 1)
ON DUPLICATE KEY UPDATE user_name = VALUES(user_name);

-- 车辆
INSERT INTO biz_vehicle (id, tenant_id, plate_no, brand_model, seats, status, driver_id, driver_name, location) VALUES
(1, 1, '京A·10001', '红旗 H5', 5, 'IN_STOCK', 9, '驾驶员-周师傅', '一区车库'),
(2, 1, '京A·10002', '大众帕萨特', 5, 'IN_STOCK', 9, '驾驶员-周师傅', '一区车库'),
(3, 1, '京A·10003', '别克 GL8', 7, 'REPAIR', 9, '驾驶员-周师傅', '维修厂')
ON DUPLICATE KEY UPDATE plate_no = VALUES(plate_no);

-- 代检
INSERT INTO biz_inspection_area (id, tenant_id, area_name, status) VALUES
(1, 1, '一区', 1),
(2, 1, '二区', 1),
(3, 1, '三区', 1)
ON DUPLICATE KEY UPDATE area_name = VALUES(area_name);

INSERT INTO biz_inspection_staff (id, tenant_id, user_id, user_name, area_id, status) VALUES
(1, 1, 10, '代检管理-吴工', 1, 1)
ON DUPLICATE KEY UPDATE user_name = VALUES(user_name);

-- 反馈规则
INSERT INTO biz_feedback_rule (id, tenant_id, category, dept_name) VALUES
(1, 1, '餐饮服务', '后勤保障部'),
(2, 1, '车辆服务', '后勤保障部'),
(3, 1, '维修服务', '后勤保障部'),
(4, 1, '其他建议', '办公室')
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name);

-- 审批示例（户籍）
INSERT INTO biz_approval_instance (id, tenant_id, biz_type, biz_id, title, status, approver_id, approver_name)
VALUES (1, 1, 'HOUSEHOLD', 1, '户籍证明借用-张三', 'PENDING', 6, '审批人员-陈主任')
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO biz_approval_task (id, tenant_id, instance_id, biz_type, biz_id, title, applicant_name, approver_id, approver_name, status)
VALUES (1, 1, 1, 'HOUSEHOLD', 1, '户籍证明借用-张三', '张三', 6, '审批人员-陈主任', 'PENDING')
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 示例工单（报修待派单、通信待审批）
INSERT INTO work_order (id, tenant_id, work_order_no, business_type, title, status, source, applicant_id, applicant_name, applicant_phone, org_id, area_id, area_name, address, description, repair_type, images, version, created_at) VALUES
(1, 1, 'BX202611240001', 'REPAIR', '一区1号楼1层卫生间水龙头漏水', 'PENDING_DISPATCH', 'APP', 8, '张三', '13800000008', 5, 1, '一区', '一区1号楼1层东侧卫生间', '水龙头持续漏水，地面有积水。', 'WATER_ELEC', '', 0, NOW())
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO work_order_log (id, tenant_id, work_order_id, action, from_status, to_status, operator_id, operator_name, remark)
VALUES (1, 1, 1, 'CREATE', NULL, 'PENDING_DISPATCH', 8, '张三', '提交报修申请')
ON DUPLICATE KEY UPDATE remark = VALUES(remark);

-- 开放接口客户端
INSERT INTO open_api_client (id, tenant_id, app_key, app_secret, client_name, ip_whitelist, rate_limit, status)
VALUES (1, 1, 'gov-open-demo', 'gov-open-secret-2026', '院内统一门户', '127.0.0.1,172.16.0.0/16', 600, 1)
ON DUPLICATE KEY UPDATE client_name = VALUES(client_name);
