import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', component: () => import('./views/Login.vue'), meta: { public: true } },
  { path: '/home', component: () => import('./views/Home.vue'), meta: { title: '首页' } },
  { path: '/notices', component: () => import('./views/NoticeList.vue'), meta: { title: '通知公告' } },
  { path: '/notices/:id', component: () => import('./views/NoticeDetail.vue'), meta: { title: '公告详情' } },
  { path: '/repair', component: () => import('./views/RepairApply.vue'), meta: { title: '报修申请' } },
  { path: '/repair/my', component: () => import('./views/MyRepair.vue'), meta: { title: '我的报修' } },
  { path: '/canteen', component: () => import('./views/Canteen.vue'), meta: { title: '餐饮预约' } },
  { path: '/canteen/my', component: () => import('./views/MyCanteenOrders.vue'), meta: { title: '我的预约' } },
  { path: '/household', component: () => import('./views/Household.vue'), meta: { title: '户籍服务' } },
  { path: '/telecom', component: () => import('./views/Telecom.vue'), meta: { title: '通信服务' } },
  { path: '/vehicle', component: () => import('./views/Vehicle.vue'), meta: { title: '公务用车' } },
  { path: '/inspection', component: () => import('./views/Inspection.vue'), meta: { title: '维修代检' } },
  { path: '/laundry', component: () => import('./views/Laundry.vue'), meta: { title: '洗衣服务' } },
  { path: '/feedback', component: () => import('./views/Feedback.vue'), meta: { title: '意见反馈' } },
  { path: '/mine', component: () => import('./views/Mine.vue'), meta: { title: '我的' } }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  if (to.meta.public) return true
  return localStorage.getItem('gov_h5_token') ? true : '/login'
})

export default router
