<template>
  <div class="page">
    <div class="hero">
      <div class="row-between">
        <div>
          <h1>{{ greeting }}，{{ user.realName || '干警' }}</h1>
          <p>{{ today }} · 院本级</p>
        </div>
        <van-icon name="bell" size="22" :badge="unread > 0 ? unread : ''" @click="router.push('/mine')" />
      </div>
      <div class="notice-bar" @click="router.push('/notices')">
        <van-icon name="volume-o" />
        <span class="notice-text">{{ notices[0]?.title || '暂无公告' }}</span>
        <van-icon name="arrow" />
      </div>
    </div>

    <div class="card grid-9">
      <div v-for="item in entries" :key="item.name" class="entry" @click="router.push(item.path)">
        <div class="icon" :style="{ color: item.color }">{{ item.icon }}</div>
        <div class="name">{{ item.name }}</div>
      </div>
    </div>

    <div class="card">
      <div class="card-title">紧急报修 <span class="muted">一键拨号</span></div>
      <van-button type="danger" block round icon="phone-o" @click="callRepair">拨打报修电话 {{ repairPhone }}</van-button>
    </div>

    <div class="card">
      <div class="card-title">最新公告 <span class="muted" @click="router.push('/notices')">更多</span></div>
      <div v-for="notice in notices.slice(0, 3)" :key="notice.id" class="list-item" @click="router.push(`/notices/${notice.id}`)">
        <div class="row-between">
          <span class="notice-title">{{ notice.title }}</span>
          <span class="muted">{{ (notice.publishedAt || '').slice(5, 10) }}</span>
        </div>
      </div>
      <div v-if="notices.length === 0" class="empty">暂无公告</div>
    </div>

    <app-tabbar />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppTabbar from '../components/AppTabbar.vue'
import { authApi, repairApi } from '../apiModules'

const router = useRouter()
const notices = ref<any[]>([])
const unread = ref(0)
const user = JSON.parse(localStorage.getItem('gov_h5_user') || '{}')
const repairPhone = ref('010-88880119')
const today = new Date().toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })

const greeting = computed(() => {
  const h = new Date().getHours()
  return h < 12 ? '早上好' : h < 18 ? '下午好' : '晚上好'
})

const entries = [
  { name: '通知公告', icon: '🔔', path: '/notices', color: '#2563eb' },
  { name: '餐饮预约', icon: '🍱', path: '/canteen', color: '#d97706' },
  { name: '洗衣公示', icon: '👔', path: '/laundry', color: '#0891b2' },
  { name: '户籍服务', icon: '📄', path: '/household', color: '#7c3aed' },
  { name: '报修服务', icon: '🔧', path: '/repair', color: '#dc2626' },
  { name: '通信服务', icon: '☎️', path: '/telecom', color: '#059669' },
  { name: '公务用车', icon: '🚐', path: '/vehicle', color: '#1d4ed8' },
  { name: '维修代检', icon: '🚗', path: '/inspection', color: '#b45309' },
  { name: '意见反馈', icon: '💬', path: '/feedback', color: '#475569' }
]

function callRepair() {
  window.location.href = `tel:${repairPhone.value}`
}

onMounted(async () => {
  const res: any = await authApi.notices({ page: 1, size: 10 })
  notices.value = res.data.records || []
  try {
    const notifies: any = await (await import('../apiModules')).systemApi.notifications({ page: 1, size: 1, readFlag: 0 })
    unread.value = notifies.data.total || 0
  } catch {
    // ignore
  }
})
</script>

<style scoped>
.notice-bar { margin-top: 18px; background: rgba(255, 255, 255, 0.15); border-radius: 20px; padding: 8px 14px; display: flex; align-items: center; gap: 8px; font-size: 12px; }
.notice-text { flex: 1; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.notice-title { font-size: 13px; }
</style>
