<template>
  <div class="page">
    <van-nav-bar title="洗衣服务" left-arrow @click-left="router.back()" />
    <div class="card" v-for="item in list" :key="item.id">
      <div class="row-between">
        <div class="title">{{ item.title }}</div>
        <span class="price">{{ item.price }}</span>
      </div>
      <div class="muted">{{ item.category }}</div>
      <div class="desc" v-html="item.description"></div>
    </div>
    <div v-if="list.length === 0" class="empty">暂未发布洗衣服务信息</div>
    <div class="tip">本期仅提供种类、价格与服务公示，暂不支持预约与取送。</div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { laundryApi } from '../apiModules'

const router = useRouter()
const list = ref<any[]>([])

onMounted(async () => {
  const res: any = await laundryApi.list()
  list.value = res.data || []
})
</script>

<style scoped>
.title { font-size: 15px; font-weight: 600; }
.price { color: #dc2626; font-weight: 600; }
.desc { margin-top: 10px; font-size: 13px; color: #4b5563; line-height: 1.7; }
.tip { text-align: center; color: #9ca3af; font-size: 11px; padding: 12px; }
</style>
