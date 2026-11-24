-- 机关服务平台数据库结构（MySQL 8 开发验证库；生产按达梦 DM8 适配）
SET NAMES utf8mb4;

-- ========== 平台运营端（平台表白名单，不参与租户隔离） ==========
CREATE TABLE IF NOT EXISTS platform_plan (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_code VARCHAR(32) NOT NULL,
  plan_name VARCHAR(64) NOT NULL,
  price_per_seat DECIMAL(10,2) NOT NULL DEFAULT 0,
  price_per_gb DECIMAL(10,2) NOT NULL DEFAULT 0,
  period_months INT NOT NULL DEFAULT 12,
  seat_limit INT NOT NULL DEFAULT 100,
  org_limit INT NOT NULL DEFAULT 20,
  storage_quota_gb INT NOT NULL DEFAULT 20,
  sms_quota INT NOT NULL DEFAULT 10000,
  api_quota INT NOT NULL DEFAULT 100000,
  trial_days INT NOT NULL DEFAULT 14,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_plan_code (plan_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐';

CREATE TABLE IF NOT EXISTS platform_tenant (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_code VARCHAR(32) NOT NULL,
  tenant_name VARCHAR(128) NOT NULL,
  industry VARCHAR(64) DEFAULT '机关',
  contact_name VARCHAR(64),
  contact_phone VARCHAR(32),
  plan_id BIGINT,
  status VARCHAR(16) NOT NULL DEFAULT 'TRIAL' COMMENT 'TRIAL/ACTIVE/OVERDUE/SUSPENDED/EXPIRED',
  trial_end_at DATETIME,
  expire_at DATETIME,
  seat_limit INT NOT NULL DEFAULT 100,
  org_limit INT NOT NULL DEFAULT 20,
  storage_quota_gb INT NOT NULL DEFAULT 20,
  sms_quota INT NOT NULL DEFAULT 10000,
  api_quota INT NOT NULL DEFAULT 100000,
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_code (tenant_code),
  KEY idx_status (status),
  KEY idx_expire (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户';

CREATE TABLE IF NOT EXISTS platform_tenant_admin (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  is_primary TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户管理员对应关系';

CREATE TABLE IF NOT EXISTS platform_quota_usage (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  seat_used INT NOT NULL DEFAULT 0,
  org_used INT NOT NULL DEFAULT 0,
  storage_used_mb BIGINT NOT NULL DEFAULT 0,
  sms_used INT NOT NULL DEFAULT 0,
  api_used INT NOT NULL DEFAULT 0,
  stat_date DATE NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_date (tenant_id, stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配额用量';

CREATE TABLE IF NOT EXISTS platform_bill (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  bill_period VARCHAR(16) NOT NULL,
  item_type VARCHAR(32) NOT NULL COMMENT 'SEAT/STORAGE',
  quantity DECIMAL(12,2) NOT NULL DEFAULT 0,
  unit_price DECIMAL(10,2) NOT NULL DEFAULT 0,
  amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  status VARCHAR(16) NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PAID/OVERDUE',
  paid_at DATETIME,
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_period (tenant_id, bill_period),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单';

CREATE TABLE IF NOT EXISTS platform_admin (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(255) NOT NULL,
  real_name VARCHAR(64),
  role_code VARCHAR(32) NOT NULL DEFAULT 'PLATFORM_OPS' COMMENT 'PLATFORM_SUPER/PLATFORM_OPS/PLATFORM_FINANCE',
  status TINYINT NOT NULL DEFAULT 1,
  otp_secret VARCHAR(64),
  two_factor_enabled TINYINT NOT NULL DEFAULT 0,
  failed_count INT NOT NULL DEFAULT 0,
  lock_until DATETIME,
  last_login_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账号';

CREATE TABLE IF NOT EXISTS platform_audit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  platform_user_id BIGINT,
  username VARCHAR(64),
  action VARCHAR(128) NOT NULL,
  target_tenant_id BIGINT,
  result VARCHAR(16) NOT NULL DEFAULT 'SUCCESS',
  ip VARCHAR(64),
  detail VARCHAR(1024),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_action_time (action, created_at),
  KEY idx_tenant_time (target_tenant_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台审计';

CREATE TABLE IF NOT EXISTS platform_announcement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  content TEXT,
  target_type VARCHAR(16) NOT NULL DEFAULT 'ALL' COMMENT 'ALL/PLAN/TENANT',
  target_ids VARCHAR(255),
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/REVOKED',
  publish_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台公告';

CREATE TABLE IF NOT EXISTS platform_announcement_read (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  announcement_id BIGINT NOT NULL,
  tenant_id BIGINT NOT NULL,
  read_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_ann_tenant (announcement_id, tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台公告已读';

-- ========== 租户内系统表（全部含 tenant_id） ==========
CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(255) NOT NULL,
  real_name VARCHAR(64),
  phone VARCHAR(32),
  email VARCHAR(128),
  org_id BIGINT,
  area_id BIGINT,
  dept_name VARCHAR(64),
  user_type VARCHAR(16) NOT NULL DEFAULT 'STAFF' COMMENT 'STAFF/MAINTAINER/DRIVER/WAITER/ADMIN',
  status TINYINT NOT NULL DEFAULT 1,
  two_factor_enabled TINYINT NOT NULL DEFAULT 0,
  otp_secret VARCHAR(64),
  failed_count INT NOT NULL DEFAULT 0,
  lock_until DATETIME,
  last_login_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by BIGINT,
  updated_by BIGINT,
  UNIQUE KEY uk_tenant_username (tenant_id, username),
  KEY idx_tenant_org (tenant_id, org_id),
  KEY idx_tenant_status (tenant_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

CREATE TABLE IF NOT EXISTS sys_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  role_code VARCHAR(64) NOT NULL,
  role_name VARCHAR(64) NOT NULL,
  data_scope VARCHAR(16) NOT NULL DEFAULT 'DEPT' COMMENT 'ALL/AREA/DEPT',
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_role (tenant_id, role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

CREATE TABLE IF NOT EXISTS sys_menu (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  menu_name VARCHAR(64) NOT NULL,
  path VARCHAR(128),
  component VARCHAR(128),
  icon VARCHAR(64),
  menu_type VARCHAR(16) NOT NULL DEFAULT 'MENU' COMMENT 'DIR/MENU/BUTTON',
  perms VARCHAR(128),
  end_type VARCHAR(16) NOT NULL DEFAULT 'PC' COMMENT 'PC/MP_MANAGER/MP_USER/H5',
  sort INT NOT NULL DEFAULT 0,
  visible TINYINT NOT NULL DEFAULT 1,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_tenant_end (tenant_id, end_type),
  KEY idx_parent (tenant_id, parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单';

CREATE TABLE IF NOT EXISTS sys_user_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_role (tenant_id, user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色';

CREATE TABLE IF NOT EXISTS sys_role_menu (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_role_menu (tenant_id, role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单';

CREATE TABLE IF NOT EXISTS sys_org (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  org_name VARCHAR(128) NOT NULL,
  org_type VARCHAR(16) NOT NULL DEFAULT 'DEPT' COMMENT 'ORG/AREA/BUILDING/FLOOR/DEPT',
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_tenant_parent (tenant_id, parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织节点';

CREATE TABLE IF NOT EXISTS sys_param (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  param_key VARCHAR(64) NOT NULL,
  param_value VARCHAR(1024),
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_param (tenant_id, param_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='全局参数';

CREATE TABLE IF NOT EXISTS sys_audit_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT,
  username VARCHAR(64),
  module VARCHAR(64),
  action VARCHAR(64) NOT NULL,
  target VARCHAR(128),
  result VARCHAR(16) NOT NULL DEFAULT 'SUCCESS',
  ip VARCHAR(64),
  detail VARCHAR(1024),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_time (tenant_id, created_at),
  KEY idx_tenant_module (tenant_id, module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户审计日志';

CREATE TABLE IF NOT EXISTS sys_notify (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  content VARCHAR(1000),
  biz_type VARCHAR(32),
  biz_id BIGINT,
  channel VARCHAR(32) NOT NULL DEFAULT 'IN_APP',
  read_flag TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_user (tenant_id, user_id, read_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息与待办';

CREATE TABLE IF NOT EXISTS sys_file (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  biz_type VARCHAR(32) NOT NULL DEFAULT 'COMMON',
  file_name VARCHAR(255) NOT NULL,
  storage_key VARCHAR(512) NOT NULL,
  size BIGINT NOT NULL DEFAULT 0,
  content_type VARCHAR(128),
  is_sensitive TINYINT NOT NULL DEFAULT 0,
  uploaded_by BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_biz (tenant_id, biz_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件';

CREATE TABLE IF NOT EXISTS sys_config (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  config_type VARCHAR(32) NOT NULL COMMENT 'STORAGE/SSO/MESSAGE/SMS',
  config_json TEXT,
  status TINYINT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_type (tenant_id, config_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='集成配置';

CREATE TABLE IF NOT EXISTS sys_dict (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  dict_type VARCHAR(64) NOT NULL,
  dict_label VARCHAR(128) NOT NULL,
  dict_value VARCHAR(128) NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_dict (tenant_id, dict_type, dict_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典';

-- ========== 工单引擎 ==========
CREATE TABLE IF NOT EXISTS work_order (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  work_order_no VARCHAR(64) NOT NULL,
  business_type VARCHAR(16) NOT NULL COMMENT 'REPAIR/TELECOM/VEHICLE/INSPECTION',
  title VARCHAR(200) NOT NULL,
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING_DISPATCH',
  source VARCHAR(16) NOT NULL DEFAULT 'APP' COMMENT 'APP/PHONE/SUPPLEMENT',
  priority VARCHAR(16) NOT NULL DEFAULT 'NORMAL',
  applicant_id BIGINT,
  applicant_name VARCHAR(64),
  applicant_phone VARCHAR(32),
  org_id BIGINT,
  area_id BIGINT,
  area_name VARCHAR(128),
  address VARCHAR(255),
  description TEXT,
  images VARCHAR(1000),
  repair_type VARCHAR(32),
  team_id BIGINT,
  assignee_id BIGINT,
  assignee_name VARCHAR(64),
  ext_json TEXT,
  suspend_reason VARCHAR(255),
  suspended_at DATETIME,
  completed_at DATETIME,
  complete_result VARCHAR(1000),
  work_hours DECIMAL(10,2),
  cancel_reason VARCHAR(255),
  evaluation_score INT,
  evaluation_content VARCHAR(500),
  evaluated_at DATETIME,
  version INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by BIGINT,
  updated_by BIGINT,
  UNIQUE KEY uk_tenant_order_no (tenant_id, work_order_no),
  KEY idx_tenant_type_status (tenant_id, business_type, status),
  KEY idx_tenant_applicant (tenant_id, applicant_id),
  KEY idx_tenant_assignee (tenant_id, assignee_id),
  KEY idx_tenant_created (tenant_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一工单';

CREATE TABLE IF NOT EXISTS work_order_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  work_order_id BIGINT NOT NULL,
  action VARCHAR(32) NOT NULL,
  from_status VARCHAR(24),
  to_status VARCHAR(24),
  operator_id BIGINT,
  operator_name VARCHAR(64),
  remark VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_order (tenant_id, work_order_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单操作记录';

-- ========== 通知公告 ==========
CREATE TABLE IF NOT EXISTS biz_notice (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  notice_no VARCHAR(64) NOT NULL,
  title VARCHAR(200) NOT NULL,
  content LONGTEXT,
  attachments VARCHAR(1000),
  scope VARCHAR(32) NOT NULL DEFAULT 'ALL',
  publish_at DATETIME,
  revoke_at DATETIME,
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/SCHEDULED/PUBLISHED/REVOKED',
  published_at DATETIME,
  revoked_at DATETIME,
  created_by_name VARCHAR(64),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by BIGINT,
  updated_by BIGINT,
  UNIQUE KEY uk_tenant_notice_no (tenant_id, notice_no),
  KEY idx_tenant_status (tenant_id, status, publish_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告';

CREATE TABLE IF NOT EXISTS biz_notice_read (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  notice_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  read_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_notice_user (tenant_id, notice_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告已读';

-- ========== 餐饮 ==========
CREATE TABLE IF NOT EXISTS biz_canteen (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  canteen_name VARCHAR(128) NOT NULL,
  manager_id BIGINT,
  manager_name VARCHAR(64),
  scope VARCHAR(16) NOT NULL DEFAULT 'SELF',
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食堂';

CREATE TABLE IF NOT EXISTS biz_dish_category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  canteen_id BIGINT NOT NULL,
  category_name VARCHAR(64) NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_canteen (tenant_id, canteen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐品分类';

CREATE TABLE IF NOT EXISTS biz_dish (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  canteen_id BIGINT NOT NULL,
  category_id BIGINT,
  dish_name VARCHAR(128) NOT NULL,
  spec VARCHAR(64),
  price DECIMAL(10,2) NOT NULL DEFAULT 0,
  image VARCHAR(500),
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_tenant_canteen (tenant_id, canteen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐品';

CREATE TABLE IF NOT EXISTS biz_meal_schedule (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  canteen_id BIGINT NOT NULL,
  schedule_date DATE NOT NULL,
  meal_type VARCHAR(16) NOT NULL COMMENT 'BREAKFAST/LUNCH/DINNER',
  scene VARCHAR(32) NOT NULL DEFAULT 'WORKDAY_BOX' COMMENT 'WORKDAY_BOX/LIGHT_FOOD/BAKERY/OFFICIAL/WEEKEND_DINNER',
  capacity INT NOT NULL DEFAULT 0,
  booked INT NOT NULL DEFAULT 0,
  status VARCHAR(16) NOT NULL DEFAULT 'PUBLISHED' COMMENT 'PUBLISHED/REVOKED',
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_schedule (tenant_id, canteen_id, schedule_date, meal_type, scene),
  KEY idx_tenant_date (tenant_id, schedule_date, meal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐饮日程';

CREATE TABLE IF NOT EXISTS biz_canteen_order (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  order_no VARCHAR(64) NOT NULL,
  schedule_id BIGINT NOT NULL,
  canteen_id BIGINT NOT NULL,
  dish_id BIGINT,
  dish_name VARCHAR(128),
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  quantity INT NOT NULL DEFAULT 1,
  amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  status VARCHAR(16) NOT NULL DEFAULT 'RESERVED' COMMENT 'RESERVED/CANCELLED/COMPLETED/EVALUATED',
  cancel_reason VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_order_no (tenant_id, order_no),
  KEY idx_tenant_user (tenant_id, user_id),
  KEY idx_tenant_schedule (tenant_id, schedule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐饮预约订单';

CREATE TABLE IF NOT EXISTS biz_canteen_evaluation (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  score INT NOT NULL,
  content VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_order (tenant_id, order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐饮评价';

-- ========== 洗衣 ==========
CREATE TABLE IF NOT EXISTS biz_laundry_content (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  title VARCHAR(128) NOT NULL,
  category VARCHAR(64),
  price VARCHAR(64),
  description LONGTEXT,
  images VARCHAR(1000),
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/REVOKED',
  published_at DATETIME,
  revoked_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by BIGINT,
  KEY idx_tenant_status (tenant_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='洗衣服务公示';

-- ========== 户籍 ==========
CREATE TABLE IF NOT EXISTS biz_household_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  item_name VARCHAR(128) NOT NULL,
  need_attachment TINYINT NOT NULL DEFAULT 1,
  approver_role VARCHAR(64) NOT NULL DEFAULT 'APPROVER',
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='户籍服务事项';

CREATE TABLE IF NOT EXISTS biz_household_application (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  application_no VARCHAR(64) NOT NULL,
  item_id BIGINT,
  item_name VARCHAR(128),
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  content VARCHAR(1000),
  attachments VARCHAR(1000),
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  approver_id BIGINT,
  approver_name VARCHAR(64),
  approve_remark VARCHAR(500),
  approved_at DATETIME,
  borrow_flag TINYINT NOT NULL DEFAULT 0,
  borrow_date DATE,
  due_date DATE,
  return_date DATE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_app_no (tenant_id, application_no),
  KEY idx_tenant_user (tenant_id, user_id),
  KEY idx_tenant_status (tenant_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='户籍服务申请';

-- ========== 报修 ==========
CREATE TABLE IF NOT EXISTS biz_repair_area (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  area_name VARCHAR(128) NOT NULL,
  level VARCHAR(16) NOT NULL DEFAULT 'AREA' COMMENT 'AREA/BUILDING/FLOOR',
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_parent (tenant_id, parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修区域';

CREATE TABLE IF NOT EXISTS biz_repair_team (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  team_name VARCHAR(128) NOT NULL,
  center_name VARCHAR(128),
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修班组';

CREATE TABLE IF NOT EXISTS biz_repair_staff (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  team_id BIGINT,
  area_id BIGINT,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_team (tenant_id, team_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修人员';

-- ========== 用车 ==========
CREATE TABLE IF NOT EXISTS biz_vehicle (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  plate_no VARCHAR(32) NOT NULL,
  brand_model VARCHAR(64),
  seats INT NOT NULL DEFAULT 5,
  status VARCHAR(16) NOT NULL DEFAULT 'IN_STOCK' COMMENT 'IN_STOCK/REPAIR/IN_USE',
  driver_id BIGINT,
  driver_name VARCHAR(64),
  location VARCHAR(128),
  status_lock_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_plate (tenant_id, plate_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆台账';

CREATE TABLE IF NOT EXISTS biz_vehicle_application (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  application_no VARCHAR(64) NOT NULL,
  work_order_id BIGINT,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  dept_name VARCHAR(64),
  start_point VARCHAR(128),
  end_point VARCHAR(128),
  start_time DATETIME,
  duration_hours DECIMAL(6,1),
  passenger_count INT NOT NULL DEFAULT 1,
  cross_day TINYINT NOT NULL DEFAULT 0,
  reason VARCHAR(500),
  passengers VARCHAR(1000),
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING_APPROVAL',
  approver_id BIGINT,
  approve_remark VARCHAR(500),
  approved_at DATETIME,
  vehicle_id BIGINT,
  vehicle_plate VARCHAR(32),
  driver_id BIGINT,
  driver_name VARCHAR(64),
  dispatched_at DATETIME,
  pickup_at DATETIME,
  depart_at DATETIME,
  return_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_app_no (tenant_id, application_no),
  KEY idx_tenant_user (tenant_id, user_id),
  KEY idx_tenant_status (tenant_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用车申请';

CREATE TABLE IF NOT EXISTS biz_vehicle_plan (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  application_id BIGINT NOT NULL,
  vehicle_id BIGINT,
  driver_id BIGINT,
  plan_start DATETIME,
  plan_end DATETIME,
  status VARCHAR(16) NOT NULL DEFAULT 'DISPATCHED' COMMENT 'DISPATCHED/IN_USE/RETURNED',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_app (tenant_id, application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机计划';

-- ========== 维修代检 ==========
CREATE TABLE IF NOT EXISTS biz_inspection_area (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  area_name VARCHAR(128) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代检服务区域';

CREATE TABLE IF NOT EXISTS biz_inspection_staff (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  area_id BIGINT,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代检服务人员';

CREATE TABLE IF NOT EXISTS biz_inspection_application (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  application_no VARCHAR(64) NOT NULL,
  work_order_id BIGINT,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  apply_type VARCHAR(16) NOT NULL DEFAULT 'INSPECTION' COMMENT 'REPAIR/INSPECTION',
  plate_no VARCHAR(32),
  description VARCHAR(1000),
  images VARCHAR(1000),
  area_id BIGINT,
  status VARCHAR(24) NOT NULL DEFAULT 'PENDING_DISPATCH',
  assignee_id BIGINT,
  assignee_name VARCHAR(64),
  result VARCHAR(1000),
  completed_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_app_no (tenant_id, application_no),
  KEY idx_tenant_user (tenant_id, user_id),
  KEY idx_tenant_status (tenant_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修代检申请';

-- ========== 意见反馈 ==========
CREATE TABLE IF NOT EXISTS biz_feedback (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  feedback_no VARCHAR(64) NOT NULL,
  user_id BIGINT NOT NULL,
  user_name VARCHAR(64),
  category VARCHAR(64),
  content VARCHAR(2000),
  attachments VARCHAR(1000),
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ROUTED/PROCESSING/CLOSED',
  dept_name VARCHAR(64),
  route_remark VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_feedback_no (tenant_id, feedback_no),
  KEY idx_tenant_user (tenant_id, user_id),
  KEY idx_tenant_status (tenant_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意见反馈';

CREATE TABLE IF NOT EXISTS biz_feedback_rule (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  category VARCHAR(64) NOT NULL,
  dept_name VARCHAR(64) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tenant_category (tenant_id, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诉求分流规则';

-- ========== 审批流 ==========
CREATE TABLE IF NOT EXISTS biz_approval_instance (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  biz_type VARCHAR(16) NOT NULL COMMENT 'HOUSEHOLD/TELECOM/VEHICLE',
  biz_id BIGINT NOT NULL,
  work_order_id BIGINT,
  title VARCHAR(200),
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  approver_id BIGINT,
  approver_name VARCHAR(64),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_tenant_biz (tenant_id, biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批实例';

CREATE TABLE IF NOT EXISTS biz_approval_task (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  instance_id BIGINT NOT NULL,
  biz_type VARCHAR(16) NOT NULL,
  biz_id BIGINT NOT NULL,
  title VARCHAR(200),
  applicant_name VARCHAR(64),
  approver_id BIGINT,
  approver_name VARCHAR(64),
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  remark VARCHAR(500),
  acted_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_approver (tenant_id, approver_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批任务';

-- ========== 开放接口 ==========
CREATE TABLE IF NOT EXISTS open_api_client (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  app_key VARCHAR(64) NOT NULL,
  app_secret VARCHAR(128) NOT NULL,
  client_name VARCHAR(128),
  ip_whitelist VARCHAR(255),
  rate_limit INT NOT NULL DEFAULT 600,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_app_key (app_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开放接口客户端';

CREATE TABLE IF NOT EXISTS open_api_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tenant_id BIGINT NOT NULL,
  app_key VARCHAR(64),
  path VARCHAR(255),
  method VARCHAR(16),
  result_code INT,
  ip VARCHAR(64),
  duration_ms BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tenant_time (tenant_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开放接口调用日志';
