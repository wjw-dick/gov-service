<template>
  <div class="page">
    <van-nav-bar title="我的预约" left-arrow @click-left="router.back()" />
    <div class="card">
      <div v-for="order in list" :key="order.id" class="order">
        <div class="row-between">
          <span class="no">{{ order.orderNo }}</span>
          <span class="status" :style="{ color: statusColor(order.status) }">{{ statusText(CANTEEN_STATUS, order.status) }}</span>
        </div>
        <div class="title">{{ order.dishName }} × {{ order.quantity }}</div>
        <div class="muted">{{ order.createdAt }} · ¥{{ order.amount }}</div>
        <div class="ops">
          <van-button v-if="order.status === 'RESERVED'" size="mini" plain type="danger" @click="openCancel(order)">取消</van-button>
          <van-button v-if="order.status === 'COMPLETED'" size="mini" type="primary" @click="openEvaluate(order)">评价</van-button>
        </div>
      </div>
      <div v-if="list.length === 0" class="empty">暂无预约记录</div>
    </div>

    <van-dialog v-model:show="cancelShow" title="取消预约" show-cancel-button @confirm="confirmCancel">
      <van-field v-model="cancelReason" placeholder="请填写取消原因" />
    </van-dialog>
    <van-dialog v-model:show="evaluateShow" title="餐饮评价" show-cancel-button @confirm="confirmEvaluate">
      <div class="eval-box">
        <van-rate v-model="score" />
        <van-field v-model="content" type="textarea" rows="2" placeholder="请填写评价内容" />
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { canteenApi } from '../apiModules'
import { CANTEEN_STATUS, statusColor, statusText } from '../utils'

const router = useRouter()
const list = ref<any[]>([])
const cancelShow = ref(false)
const evaluateShow = ref(false)
const cancelReason = ref('')
const content = ref('')
const score = ref(5)
const current = ref<any>(null)

async function load() {
  const res: any = await canteenApi.myOrders()
  list.value = res.data || []
}

function openCancel(order: any) {
  current.value = order
  cancelReason.value = ''
  cancelShow.value = true
}

async function confirmCancel() {
  if (!cancelReason.value) {
    showToast('请填写取消原因')
    return
  }
  await canteenApi.cancel(current.value.id, cancelReason.value)
  showSuccessToast('已取消，份额已释放')
  load()
}

function openEvaluate(order: any) {
  current.value = order
  score.value = 5
  content.value = ''
  evaluateShow.value = true
}

async function confirmEvaluate() {
  await canteenApi.evaluate(current.value.id, { score: score.value, content: content.value })
  showSuccessToast('评价成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.order { padding: 14px 0; border-bottom: 1px solid #f1f5f9; }
.order:last-child { border-bottom: none; }
.no { font-size: 12px; color: #6b7280; }
.title { font-size: 14px; font-weight: 600; margin: 8px 0 4px; }
.ops { display: flex; gap: 8px; justify-content: flex-end; margin-top: 8px; }
.eval-box { padding: 16px; }
</style>
