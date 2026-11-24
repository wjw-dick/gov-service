<template>
  <el-container class="layout">
    <el-aside width="236px" class="aside">
      <div class="brand" @click="goHome">
        <div class="emblem">政</div>
        <div class="brand-text">
          <div class="brand-title">机关服务平台</div>
          <div class="brand-sub">{{ isPlatform ? 'SaaS 平台运营端' : (tenantName || '管理端') }}</div>
        </div>
      </div>
      <el-scrollbar class="menu-scroll">
        <el-menu :default-active="activePath" router unique-opened background-color="#0f2a5c" text-color="#c7d5ee"
                 active-text-color="#ffffff" class="side-menu">
          <menu-tree :items="menuItems" />
        </el-menu>
      </el-scrollbar>
      <div class="aside-footer">
        <div v-if="!isPlatform" class="quota" @click="router.push('/system/params')">
          <span>席位 {{ usage.seatUsed || 0 }}/{{ usage.seatLimit || '-' }}</span>
          <span>组织 {{ usage.orgUsed || 0 }}/{{ usage.orgLimit || '-' }}</span>
        </div>
        <div class="version">V1.0 · 等保三级</div>
      </div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ isPlatform ? '平台运营端' : '租户后台' }}</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title || '工作台' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-popover v-if="!isPlatform" placement="bottom-end" width="360" trigger="click" @show="loadNotifies">
            <template #reference>
              <el-badge :value="unread" :hidden="unread === 0" class="bell">
                <el-button circle text><el-icon size="18"><Bell /></el-icon></el-button>
              </el-badge>
            </template>
            <div class="notify-head">消息与待办 <span class="muted">未读 {{ unread }}</span></div>
            <div v-if="notifies.length === 0" class="empty">暂无新消息</div>
            <div v-for="n in notifies" :key="n.id" class="notify-item" @click="readNotify(n)">
              <div class="notify-title">{{ n.title }}</div>
              <div class="notify-content">{{ n.content }}</div>
              <div class="notify-time">{{ n.createdAt }}</div>
            </div>
          </el-popover>
          <el-dropdown @command="onCommand">
            <span class="user">
              <el-avatar :size="30" class="avatar">{{ (displayName || 'U').slice(0, 1) }}</el-avatar>
              <span class="name">{{ displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { systemApi } from '@/api'
import { ArrowDown, Bell } from '@element-plus/icons-vue'
import MenuTree from './MenuTree.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const isPlatform = computed(() => route.path.startsWith('/platform'))
const tenantName = computed(() => auth.user?.tenantName || '')
const displayName = computed(() => isPlatform.value ? (auth.platformUser?.realName || '平台管理员') : (auth.user?.realName || '用户'))
const activePath = computed(() => route.path)
const unread = ref(0)
const notifies = ref<any[]>([])
const usage = ref<any>({})

const platformMenus = [
  { id: 'p1', name: '平台总览', path: '/platform/dashboard', icon: 'HomeFilled' },
  { id: 'p2', name: '租户管理', path: '/platform/tenants', icon: 'OfficeBuilding' },
  { id: 'p3', name: '套餐与配额', path: '/platform/plans', icon: 'Dish' },
  { id: 'p4', name: '账单与计费', path: '/platform/bills', icon: 'Money' },
  { id: 'p5', name: '平台公告', path: '/platform/announcements', icon: 'Bell' },
  { id: 'p6', name: '平台审计', path: '/platform/audits', icon: 'List' },
  { id: 'p7', name: '平台账号', path: '/platform/accounts', icon: 'Setting' }
]

const menuItems = computed(() => {
  if (isPlatform.value) return platformMenus
  const clean = (nodes: any[]): any[] => (nodes || [])
    .filter((n) => n.menuType !== 'BUTTON' && n.name !== '新增公告' && n.name !== '编辑公告')
    .map((n) => ({ ...n, children: clean(n.children) }))
    .filter((n) => n.path || (n.children && n.children.length))
  return clean(auth.menus)
})

function goHome() {
  router.push(isPlatform.value ? '/platform/dashboard' : '/dashboard')
}

async function loadNotifies() {
  try {
    const res: any = await systemApi.notifications({ page: 1, size: 8, readFlag: 0 })
    notifies.value = res.data.records || []
    unread.value = res.data.total || 0
  } catch {
    // ignore
  }
}

async function readNotify(item: any) {
  try {
    await systemApi.readNotify(item.id)
    notifies.value = notifies.value.filter((n) => n.id !== item.id)
    unread.value = Math.max(0, unread.value - 1)
  } catch {
    // ignore
  }
}

async function loadUsage() {
  if (isPlatform.value) return
  try {
    const res: any = await systemApi.tenant()
    usage.value = res.data || {}
  } catch {
    // ignore
  }
}

function onCommand(command: string) {
  if (command === 'logout') {
    if (isPlatform.value) {
      auth.logoutPlatform()
      router.push('/platform/login')
    } else {
      auth.logoutTenant()
      router.push('/login')
    }
  }
}

onMounted(() => {
  loadNotifies()
  loadUsage()
  if (!isPlatform.value && auth.menus.length === 0) {
    auth.refreshMenus().catch(() => undefined)
  }
})
</script>

<style scoped>
.layout { height: 100vh; }
.aside {
  background: linear-gradient(180deg, #0f2a5c 0%, #0b1f45 100%);
  display: flex;
  flex-direction: column;
  color: #dbe6f7;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 18px 16px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.emblem {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  background: linear-gradient(135deg, #d4a017, #b8860b);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.25);
}
.brand-title { font-size: 16px; font-weight: 700; color: #fff; letter-spacing: 1px; }
.brand-sub { font-size: 11px; color: #93a9cf; margin-top: 3px; }
.menu-scroll { flex: 1; }
.side-menu { border-right: none; }
.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.35), rgba(59, 130, 246, 0.08)) !important;
  border-right: 3px solid #fbbf24;
}
.aside-footer { padding: 12px 16px 16px; border-top: 1px solid rgba(255, 255, 255, 0.08); }
.quota { display: flex; justify-content: space-between; font-size: 11px; color: #8fa6cc; cursor: pointer; }
.version { margin-top: 6px; font-size: 11px; color: #5f789f; text-align: center; }
.header {
  background: #fff;
  border-bottom: 1px solid var(--gov-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 58px;
}
.header-right { display: flex; align-items: center; gap: 18px; }
.user { display: flex; align-items: center; gap: 8px; cursor: pointer; color: #374151; }
.avatar { background: #1d4ed8; font-size: 14px; }
.name { font-size: 13px; }
.main { padding: 18px; background: var(--gov-bg); overflow-y: auto; }
.notify-head { font-weight: 600; margin-bottom: 8px; display: flex; justify-content: space-between; }
.notify-item { padding: 8px 4px; border-bottom: 1px solid #f1f5f9; cursor: pointer; }
.notify-item:hover { background: #f8fafc; }
.notify-title { font-size: 13px; font-weight: 600; }
.notify-content { font-size: 12px; color: #6b7280; margin-top: 3px; }
.notify-time { font-size: 11px; color: #9ca3af; margin-top: 3px; }
.empty { color: #9ca3af; font-size: 12px; text-align: center; padding: 20px 0; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.18s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
