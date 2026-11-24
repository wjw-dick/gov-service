<template>
  <div class="page">
    <van-nav-bar title="我的报修" left-arrow @click-left="router.back()">
      <template #right><span class="muted" @click="router.push('/repair')">去报修</span></template>
    </van-nav-bar>
    <div class="card">
      <div v-for="item in list" :key="item.id" class="order">
        <div class="row-between">
          <span class="no">{{ item.workOrderNo }}</span>
          <span class="status" :style="{ color: statusColor(item.status), background: statusColor(item.status) + '18' }">{{ statusText(WORK_STATUS, item.status) }}</span>
        </div>
        <div class="title">{{ item.title }}</div>
        <div class="muted">{{ item.areaName }} · {{ item.createdAt }}</div>
        <div v-if="item.assigneeName" class="muted">处理人：{{ item.assigneeName }}</div>
        <div class="ops">
          <van-button v-if="['PENDING_APPROVAL','PENDING_DISPATCH'].includes(item.status)" size="mini" plain type="danger" @click="openCancel(item)">取消</van-button>
          <van-button v-if="item.status === 'COMPLETED'" size="mini" type="primary" @click="openEvaluate(item)">评价</van-button>
        </div>
      </div>
      <div v-if="list.length === 0" class="empty">暂无报修记录</div>
    </div>

    <van-dialog v-model:show="cancelShow" title="取消报修" show-cancel-button @confirm="confirmCancel">
      <van-field v-model="cancelReason" placeholder="请填写取消原因" />
    </van-dialog>

    <van-dialog v-model:show="evaluateShow" title="服务评价" show-cancel-button @confirm="confirmEvaluate">
      <div class="eval-box">
        <van-rate v-model="score" />
        <van-field v-model="evaluateContent" type="textarea" rows="2" placeholder="请填写评价内容" />
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { repairApi } from '../apiModules'
import { statusColor, statusText, WORK_STATUS } from '../utils'

const router = useRouter()
const list = ref<any[]>([])
const cancelShow = ref(false)
const evaluateShow = ref(false)
const cancelReason = ref('')
const evaluateContent = ref('')
const score = ref(5)
const current = ref<any>(null)

async function load() {
  const res: any = await repairApi.my()
  list.value = res.data.records || []
}

function openCancel(item: any) {
  current.value = item
  cancelReason.value = ''
  cancelShow.value = true
}

async function confirmCancel() {
  if (!cancelReason.value) {
    showToast('请填写取消原因')
    return
  }
  await repairApi.cancel(current.value.id, cancelReason.value)
  showSuccessToast('已取消')
  load()
}

function openEvaluate(item: any) {
  current.value = item
  score.value = 5
  evaluateContent.value = ''
  evaluateShow.value = true
}

async function confirmEvaluate() {
  await repairApi.evaluate(current.value.id, { score: score.value, content: evaluateContent.value })
  showSuccessToast('评价成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.order { border-bottom: 1px solid #f1f5f9; padding: 14px 0; }
.order:last-child { border-bottom: none; }
.no { font-size: 12px; color: #6b7280; }
.title { font-size: 14px; font-weight: 600; margin: 8px 0 4px; }
.ops { margin-top: 8px; display: flex; gap: 8px; justify-content: flex-end; }
.eval-box { padding: 16px; }
</style>
