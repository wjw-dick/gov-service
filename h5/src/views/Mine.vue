<template>
  <div class="page">
    <div class="profile">
      <div class="avatar">{{ (user.realName || 'U').slice(0, 1) }}</div>
      <div>
        <div class="name">{{ user.realName || '干警' }}</div>
        <div class="dept">{{ user.deptName || '院本级' }} · {{ user.username }}</div>
      </div>
    </div>

    <div class="card">
      <div class="card-title">我的申请 <span class="muted">进度与结果</span></div>
      <van-grid :column-num="3" :border="false">
        <van-grid-item icon="tools" text="我的报修" @click="router.push('/repair/my')" />
        <van-grid-item icon="shop-o" text="我的预约" @click="router.push('/canteen/my')" />
        <van-grid-item icon="records" text="户籍申请" @click="router.push('/household')" />
        <van-grid-item icon="phone-o" text="通信申请" @click="router.push('/telecom')" />
        <van-grid-item icon="logistics" text="用车申请" @click="router.push('/vehicle')" />
        <van-grid-item icon="setting-o" text="维修代检" @click="router.push('/inspection')" />
      </van-grid>
    </div>

    <div class="card">
      <div class="card-title">消息与待办 <span class="muted">未读 {{ notifies.length }}</span></div>
      <div v-for="item in notifies" :key="item.id" class="list-item" @click="read(item)">
        <div class="row-between">
          <span class="notify-title">{{ item.title }}</span>
          <span class="muted">{{ (item.createdAt || '').slice(5, 16) }}</span>
        </div>
        <div class="muted">{{ item.content }}</div>
      </div>
      <div v-if="notifies.length === 0" class="empty">暂无未读消息</div>
    </div>

    <div class="card">
      <van-cell title="个人信息来源" value="统一用户中心（只读）" />
      <van-cell title="单位编码" :value="user.tenantCode || 'yuanbenji'" />
      <van-cell title="退出登录" is-link @click="logout" />
    </div>

    <app-tabbar />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import AppTabbar from '../components/AppTabbar.vue'
import { authApi, systemApi } from '../apiModules'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('gov_h5_user') || '{}')
const notifies = ref<any[]>([])

async function load() {
  const res: any = await systemApi.notifications({ page: 1, size: 20, readFlag: 0 })
  notifies.value = res.data.records || []
}

async function read(item: any) {
  await systemApi.readNotify(item.id)
  notifies.value = notifies.value.filter((n) => n.id !== item.id)
}

async function logout() {
  try { await authApi.logout() } catch { /* ignore */ }
  localStorage.removeItem('gov_h5_token')
  localStorage.removeItem('gov_h5_user')
  showToast('已退出登录')
  router.replace('/login')
}

onMounted(load)
</script>

<style scoped>
.profile { background: linear-gradient(150deg, #1e3a8a, #1d4ed8); color: #fff; padding: 28px 20px 40px; display: flex; align-items: center; gap: 14px; border-radius: 0 0 24px 24px; }
.avatar { width: 56px; height: 56px; border-radius: 50%; background: rgba(255, 255, 255, 0.25); display: flex; align-items: center; justify-content: center; font-size: 24px; font-weight: 700; }
.name { font-size: 19px; font-weight: 600; }
.dept { font-size: 12px; color: #cbdaf7; margin-top: 4px; }
.notify-title { font-size: 13px; font-weight: 600; }
</style>
