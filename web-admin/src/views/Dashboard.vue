<template>
  <div>
    <div class="welcome">
      <div>
        <h2>{{ greeting }}，{{ auth.user?.realName || '管理员' }}</h2>
        <p>今天是 {{ today }}，机关服务平台运行正常。当前待派单 {{ dashboard.pendingDispatch || 0 }} 件，待审批 {{ dashboard.pendingApproval || 0 }} 件。</p>
      </div>
      <div class="welcome-tags">
        <span>多租户隔离</span><span>等保三级</span><span>统一工单</span>
      </div>
    </div>

    <div class="stat-grid section-gap">
      <div v-for="card in cards" :key="card.key" class="stat-card clickable" @click="go(card.path)">
        <div class="label">{{ card.label }}</div>
        <div class="value" :class="{ red: card.red }">{{ dashboard[card.key] || 0 }}</div>
        <div class="muted">{{ card.hint }}</div>
      </div>
    </div>

    <div class="grid-2 section-gap">
      <div class="page-card">
        <div class="page-title"><h2>最近工单 <span class="sub">统一编号 · 来源可追溯</span></h2>
          <el-button text type="primary" @click="router.push('/workorders')">查看全部</el-button>
        </div>
        <el-table :data="dashboard.recentOrders || []" size="small">
          <el-table-column prop="workOrderNo" label="工单编号" width="150" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }"><status-tag :status="row.status" :map="WORK_ORDER_STATUS" /></template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" width="155" />
        </el-table>
      </div>
      <div class="page-card">
        <div class="page-title"><h2>最新公告</h2>
          <el-button text type="primary" @click="router.push('/notice')">公告管理</el-button>
        </div>
        <div v-for="notice in dashboard.recentNotices || []" :key="notice.id" class="notice-row">
          <div class="notice-title">{{ notice.title }}</div>
          <div class="muted">{{ notice.publishedAt }} · {{ notice.createdByName }}</div>
        </div>
        <el-empty v-if="!dashboard.recentNotices?.length" description="暂无公告" :image-size="80" />
      </div>
    </div>

    <div class="page-card section-gap">
      <div class="page-title"><h2>常用入口</h2></div>
      <div class="shortcuts">
        <div v-for="item in shortcuts" :key="item.path" class="shortcut" @click="router.push(item.path)">
          <el-icon :size="22"><component :is="item.icon" /></el-icon>
          <span>{{ item.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { systemApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'
import { WORK_ORDER_STATUS } from '@/utils/labels'
import { Bell, Dish, Tools, Van, Aim, ChatDotRound, Document, List } from '@element-plus/icons-vue'

const router = useRouter()
const auth = useAuthStore()
const dashboard = ref<any>({})
const today = new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const cards = [
  { key: 'pendingDispatch', label: '待派单', hint: '报修中心待处理', path: '/repair/orders', red: true },
  { key: 'pendingApproval', label: '待审批', hint: '通信/用车申请', path: '/workorders' },
  { key: 'suspended', label: '挂起工单', hint: '需关注超期', path: '/repair/monitor', red: true },
  { key: 'pendingOrders', label: '餐饮订单', hint: '待处理预约', path: '/canteen/orders' },
  { key: 'pendingFeedback', label: '意见反馈', hint: '待分流/处理', path: '/feedback' },
  { key: 'myApprovals', label: '我的审批', hint: '待我审批', path: '/household/approvals' }
]

const shortcuts = [
  { name: '通知公告', path: '/notice', icon: Bell },
  { name: '餐饮预约', path: '/canteen/schedules', icon: Dish },
  { name: '报修工单', path: '/repair/orders', icon: Tools },
  { name: '公务用车', path: '/vehicle/dispatch', icon: Van },
  { name: '维修代检', path: '/inspection/applications', icon: Aim },
  { name: '户籍审批', path: '/household/approvals', icon: Document },
  { name: '意见反馈', path: '/feedback', icon: ChatDotRound },
  { name: '报表中心', path: '/reports', icon: List }
]

function go(path: string) {
  router.push(path)
}

onMounted(async () => {
  try {
    const res: any = await systemApi.dashboard()
    dashboard.value = res.data || {}
  } catch {
    // ignore
  }
})
</script>

<style scoped>
.welcome {
  background: linear-gradient(120deg, #1e3a8a 0%, #1d4ed8 70%, #2563eb 100%);
  color: #fff;
  border-radius: 12px;
  padding: 22px 26px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 8px 24px rgba(29, 78, 216, 0.25);
}
.welcome h2 { margin: 0; font-size: 22px; }
.welcome p { margin: 8px 0 0; color: #d7e3fb; font-size: 13px; }
.welcome-tags { display: flex; gap: 8px; }
.welcome-tags span { font-size: 11px; padding: 4px 10px; border: 1px solid rgba(255, 255, 255, 0.35); border-radius: 12px; }
.stat-card.clickable { cursor: pointer; transition: transform 0.15s ease, box-shadow 0.15s ease; }
.stat-card.clickable:hover { transform: translateY(-2px); box-shadow: 0 10px 22px rgba(15, 23, 42, 0.1); }
.grid-2 { display: grid; grid-template-columns: 1.4fr 1fr; gap: 16px; }
.notice-row { padding: 10px 2px; border-bottom: 1px solid #f1f5f9; }
.notice-row:last-child { border-bottom: none; }
.notice-title { font-size: 13px; font-weight: 600; margin-bottom: 4px; }
.shortcuts { display: grid; grid-template-columns: repeat(auto-fill, minmax(130px, 1fr)); gap: 12px; }
.shortcut {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  cursor: pointer;
  color: #1f2937;
  background: #fbfcfe;
  transition: all 0.15s ease;
}
.shortcut:hover { border-color: #1d4ed8; color: #1d4ed8; background: #eff6ff; }
@media (max-width: 1100px) { .grid-2 { grid-template-columns: 1fr; } }
</style>
