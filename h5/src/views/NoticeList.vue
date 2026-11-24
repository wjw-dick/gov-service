<template>
  <div class="page">
    <van-nav-bar title="通知公告" />
    <van-search v-model="keyword" placeholder="搜索公告标题" @search="load" />
    <div class="card">
      <div v-for="notice in list" :key="notice.id" class="list-item" @click="open(notice)">
        <div class="title">{{ notice.title }}</div>
        <div class="muted">{{ notice.publishedAt }} · {{ notice.createdByName }}</div>
      </div>
      <div v-if="list.length === 0" class="empty">暂无公告</div>
    </div>
    <app-tabbar />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppTabbar from '../components/AppTabbar.vue'
import { authApi } from '../apiModules'

const router = useRouter()
const keyword = ref('')
const list = ref<any[]>([])

async function load() {
  const res: any = await authApi.notices({ page: 1, size: 50, keyword: keyword.value })
  list.value = res.data.records || []
}

function open(notice: any) {
  router.push(`/notices/${notice.id}`)
}

onMounted(load)
</script>

<style scoped>
.title { font-size: 14px; font-weight: 600; margin-bottom: 4px; }
</style>
