<template>
  <div class="page">
    <van-nav-bar title="公告详情" left-arrow @click-left="router.back()" />
    <div class="card" v-if="notice">
      <h2 class="title">{{ notice.title }}</h2>
      <div class="muted">{{ notice.publishedAt }} · {{ notice.createdByName }}</div>
      <div class="content" v-html="notice.content"></div>
      <div v-if="notice.attachments" class="attachments">
        <div class="muted">附件</div>
        <div v-for="(a, i) in attachments" :key="i" class="attach" @click="openAttachment(a)">附件{{ i + 1 }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { authApi } from '../apiModules'

const route = useRoute()
const router = useRouter()
const notice = ref<any>(null)
const attachments = computed(() => notice.value?.attachments ? String(notice.value.attachments).split(',').filter(Boolean) : [])

function openAttachment(url: string) {
  window.open(url, '_blank')
}

onMounted(async () => {
  const res: any = await authApi.notice(Number(route.params.id))
  notice.value = res.data.notice
  authApi.markRead(Number(route.params.id)).catch(() => undefined)
})
</script>

<style scoped>
.title { font-size: 18px; margin: 4px 0 8px; }
.content { margin-top: 16px; font-size: 14px; line-height: 1.8; color: #374151; word-break: break-word; }
.attachments { margin-top: 20px; }
.attach { color: #1d4ed8; font-size: 13px; margin-top: 6px; }
</style>
