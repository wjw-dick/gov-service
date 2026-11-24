import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  { path: '/platform/login', component: () => import('@/views/PlatformLogin.vue'), meta: { public: true } },
  {
    path: '/platform',
    component: () => import('@/layout/AppLayout.vue'),
    children: [
      { path: '', redirect: '/platform/dashboard' },
      { path: 'dashboard', component: () => import('@/views/platform/Dashboard.vue'), meta: { title: '平台总览', platform: true } },
      { path: 'tenants', component: () => import('@/views/platform/Tenants.vue'), meta: { title: '租户管理', platform: true } },
      { path: 'plans', component: () => import('@/views/platform/Plans.vue'), meta: { title: '套餐与配额', platform: true } },
      { path: 'bills', component: () => import('@/views/platform/Bills.vue'), meta: { title: '账单与计费', platform: true } },
      { path: 'announcements', component: () => import('@/views/platform/Announcements.vue'), meta: { title: '平台公告', platform: true } },
      { path: 'audits', component: () => import('@/views/platform/Audits.vue'), meta: { title: '平台审计', platform: true } },
      { path: 'accounts', component: () => import('@/views/platform/Accounts.vue'), meta: { title: '平台账号', platform: true } }
    ]
  },
  {
    path: '/',
    component: () => import('@/layout/AppLayout.vue'),
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'notice', component: () => import('@/views/notice/Index.vue'), meta: { title: '通知公告' } },
      { path: 'canteen/canteens', component: () => import('@/views/canteen/Canteens.vue'), meta: { title: '食堂管理' } },
      { path: 'canteen/categories', component: () => import('@/views/canteen/Categories.vue'), meta: { title: '餐品分类' } },
      { path: 'canteen/dishes', component: () => import('@/views/canteen/Dishes.vue'), meta: { title: '餐品管理' } },
      { path: 'canteen/schedules', component: () => import('@/views/canteen/Schedules.vue'), meta: { title: '日程管理' } },
      { path: 'canteen/orders', component: () => import('@/views/canteen/Orders.vue'), meta: { title: '订单管理' } },
      { path: 'canteen/evaluations', component: () => import('@/views/canteen/Evaluations.vue'), meta: { title: '评价管理' } },
      { path: 'laundry', component: () => import('@/views/laundry/Index.vue'), meta: { title: '洗衣服务' } },
      { path: 'household/items', component: () => import('@/views/household/Items.vue'), meta: { title: '事项配置' } },
      { path: 'household/applications', component: () => import('@/views/household/Applications.vue'), meta: { title: '申请记录' } },
      { path: 'household/approvals', component: () => import('@/views/household/Approvals.vue'), meta: { title: '户籍审批' } },
      { path: 'household/stats', component: () => import('@/views/household/Stats.vue'), meta: { title: '借还统计' } },
      { path: 'repair/areas', component: () => import('@/views/repair/Areas.vue'), meta: { title: '维修区域' } },
      { path: 'repair/teams', component: () => import('@/views/repair/Teams.vue'), meta: { title: '班组人员' } },
      { path: 'repair/orders', component: () => import('@/views/repair/Orders.vue'), meta: { title: '维修工单' } },
      { path: 'repair/monitor', component: () => import('@/views/repair/Monitor.vue'), meta: { title: '工单监管' } },
      { path: 'repair/supplement', component: () => import('@/views/repair/Supplement.vue'), meta: { title: '补录管理' } },
      { path: 'repair/hours', component: () => import('@/views/repair/Hours.vue'), meta: { title: '工时统计' } },
      { path: 'telecom/applications', component: () => import('@/views/telecom/Applications.vue'), meta: { title: '通信申请' } },
      { path: 'telecom/approvals', component: () => import('@/views/telecom/Approvals.vue'), meta: { title: '通信审批' } },
      { path: 'telecom/stats', component: () => import('@/views/telecom/Stats.vue'), meta: { title: '通信统计' } },
      { path: 'vehicle/applications', component: () => import('@/views/vehicle/Applications.vue'), meta: { title: '用车申请' } },
      { path: 'vehicle/approvals', component: () => import('@/views/vehicle/Approvals.vue'), meta: { title: '用车审批' } },
      { path: 'vehicle/dispatch', component: () => import('@/views/vehicle/Dispatch.vue'), meta: { title: '用车调度' } },
      { path: 'vehicle/plans', component: () => import('@/views/vehicle/Plans.vue'), meta: { title: '司机计划' } },
      { path: 'vehicle/cars', component: () => import('@/views/vehicle/Cars.vue'), meta: { title: '车辆台账' } },
      { path: 'vehicle/stats', component: () => import('@/views/vehicle/Stats.vue'), meta: { title: '用车统计' } },
      { path: 'inspection/applications', component: () => import('@/views/inspection/Applications.vue'), meta: { title: '代检申请' } },
      { path: 'inspection/areas', component: () => import('@/views/inspection/Areas.vue'), meta: { title: '服务区域' } },
      { path: 'inspection/staff', component: () => import('@/views/inspection/Staff.vue'), meta: { title: '服务人员' } },
      { path: 'inspection/orders', component: () => import('@/views/inspection/Orders.vue'), meta: { title: '服务工单' } },
      { path: 'feedback', component: () => import('@/views/feedback/Index.vue'), meta: { title: '意见反馈' } },
      { path: 'reports', component: () => import('@/views/reports/Index.vue'), meta: { title: '报表中心' } },
      { path: 'workorders', component: () => import('@/views/workorders/Index.vue'), meta: { title: '统一工单监管' } },
      { path: 'system/users', component: () => import('@/views/system/Users.vue'), meta: { title: '用户管理' } },
      { path: 'system/roles', component: () => import('@/views/system/Roles.vue'), meta: { title: '角色权限' } },
      { path: 'system/menus', component: () => import('@/views/system/Menus.vue'), meta: { title: '菜单可视化' } },
      { path: 'system/orgs', component: () => import('@/views/system/Orgs.vue'), meta: { title: '组织节点' } },
      { path: 'system/params', component: () => import('@/views/system/Params.vue'), meta: { title: '全局参数' } },
      { path: 'system/message', component: () => import('@/views/system/MessageConfig.vue'), meta: { title: '消息配置' } },
      { path: 'system/sso', component: () => import('@/views/system/SsoConfig.vue'), meta: { title: 'SSO 配置' } },
      { path: 'system/storage', component: () => import('@/views/system/StorageConfig.vue'), meta: { title: '对象存储' } },
      { path: 'system/audit', component: () => import('@/views/system/AuditLogs.vue'), meta: { title: '审计日志' } },
      { path: 'system/entries', component: () => import('@/views/system/Entries.vue'), meta: { title: '多端入口' } }
    ]
  },
  { path: '/:pathMatch(.*)*', component: () => import('@/views/NotFound.vue'), meta: { public: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  if (to.meta.public) return true
  if (to.path.startsWith('/platform')) {
    return localStorage.getItem('gov_platform_token') ? true : '/platform/login'
  }
  return localStorage.getItem('gov_token') ? true : '/login'
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '管理端'} · 机关服务平台`
})

export default router
