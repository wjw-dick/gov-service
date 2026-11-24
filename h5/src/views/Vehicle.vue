<template>
  <div class="page">
    <van-nav-bar title="公务用车" left-arrow @click-left="router.back()" />
    <van-tabs v-model:active="tab">
      <van-tab title="用车申请">
        <div class="card">
          <van-cell-group inset>
            <van-field v-model="form.startPoint" label="起点" placeholder="出发地点" />
            <van-field v-model="form.endPoint" label="终点" placeholder="目的地" />
            <van-field label="用车日期" :model-value="form.startDate" is-link readonly @click="showDate = true" />
            <van-field label="用车时间" :model-value="form.startTimeClock" is-link readonly @click="showClock = true" />
            <van-field v-model="form.durationHours" label="预计时长" type="number" placeholder="小时" />
            <van-field v-model="form.passengerCount" label="乘车人数" type="digit" />
            <van-field label="是否跨天">
              <template #input><van-switch v-model="form.crossDay" /></template>
            </van-field>
            <van-field v-model="form.passengers" label="乘车人" placeholder="姓名，多个用逗号分隔" />
            <van-field v-model="form.reason" label="用车事由" type="textarea" rows="2" autosize />
          </van-cell-group>
          <van-button type="primary" block round class="submit" @click="submit">提交申请</van-button>
        </div>
      </van-tab>
      <van-tab title="我的申请">
        <div class="card">
          <div v-for="app in list" :key="app.id" class="order">
            <div class="row-between">
              <span class="no">{{ app.applicationNo }}</span>
              <span class="status" :style="{ color: statusColor(app.status) }">{{ statusText(VEHICLE_STATUS, app.status) }}</span>
            </div>
            <div class="title">{{ app.startPoint }} → {{ app.endPoint }}</div>
            <div class="muted">{{ app.startTime }} · {{ app.passengerCount }} 人</div>
            <div v-if="app.vehiclePlate" class="muted">车辆：{{ app.vehiclePlate }} · 司机：{{ app.driverName }}</div>
            <div v-if="app.approveRemark" class="muted">审批意见：{{ app.approveRemark }}</div>
            <div class="ops">
              <van-button v-if="app.status === 'RETURNED' && !app.evaluationScore" size="mini" type="primary" @click="openEvaluate(app)">评价</van-button>
            </div>
          </div>
          <div v-if="list.length === 0" class="empty">暂无申请</div>
        </div>
      </van-tab>
    </van-tabs>

    <van-popup v-model:show="showDate" position="bottom">
      <van-date-picker v-model="dateValues" :min-date="minDate" @confirm="onDate" @cancel="showDate = false" />
    </van-popup>
    <van-popup v-model:show="showClock" position="bottom">
      <van-time-picker v-model="timeValues" @confirm="onTime" @cancel="showClock = false" />
    </van-popup>

    <van-dialog v-model:show="evaluateShow" title="用车服务评价" show-cancel-button @confirm="confirmEvaluate">
      <div class="eval-box">
        <van-rate v-model="score" />
        <van-field v-model="evaluateContent" type="textarea" rows="2" placeholder="请填写评价内容" />
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { vehicleApi } from '../apiModules'
import { statusColor, statusText, VEHICLE_STATUS } from '../utils'

const router = useRouter()
const tab = ref(0)
const showDate = ref(false)
const showClock = ref(false)
const list = ref<any[]>([])
const minDate = new Date()
const evaluateShow = ref(false)
const evaluateContent = ref('')
const score = ref(5)
const current = ref<any>(null)

const pad = (n: number) => String(n).padStart(2, '0')
const today = new Date()
const dateValues = ref<string[]>([String(today.getFullYear()), pad(today.getMonth() + 1), pad(today.getDate())])
const timeValues = ref<string[]>(['08', '00'])

const form = reactive<any>({
  startPoint: '',
  endPoint: '',
  startDate: `${today.getFullYear()}-${pad(today.getMonth() + 1)}-${pad(today.getDate())}`,
  startTimeClock: '08:00',
  durationHours: 2,
  passengerCount: 1,
  crossDay: false,
  passengers: '',
  reason: ''
})

function onDate({ selectedValues }: any) {
  form.startDate = selectedValues.join('-')
  showDate.value = false
}

function onTime({ selectedValues }: any) {
  form.startTimeClock = selectedValues.join(':')
  showClock.value = false
}

async function submit() {
  if (!form.startPoint || !form.endPoint) {
    showToast('请填写起点与终点')
    return
  }
  const payload = {
    startPoint: form.startPoint,
    endPoint: form.endPoint,
    startTime: `${form.startDate} ${form.startTimeClock}:00`,
    durationHours: Number(form.durationHours || 2),
    passengerCount: Number(form.passengerCount || 1),
    crossDay: form.crossDay ? 1 : 0,
    passengers: form.passengers,
    reason: form.reason
  }
  await vehicleApi.apply(payload)
  showSuccessToast('用车申请已提交')
  tab.value = 1
  loadMy()
}

function openEvaluate(app: any) {
  current.value = app
  score.value = 5
  evaluateContent.value = ''
  evaluateShow.value = true
}

async function confirmEvaluate() {
  if (!current.value?.workOrderId) {
    showToast('工单信息缺失，无法评价')
    return
  }
  await vehicleApi.evaluate(current.value.workOrderId, { score: score.value, content: evaluateContent.value })
  showSuccessToast('评价成功')
  loadMy()
}

async function loadMy() {
  const res: any = await vehicleApi.my()
  list.value = res.data || []
}

onMounted(loadMy)
</script>

<style scoped>
.submit { margin-top: 12px; }
.order { padding: 14px 0; border-bottom: 1px solid #f1f5f9; }
.no { font-size: 12px; color: #6b7280; }
.title { font-size: 14px; font-weight: 600; margin: 8px 0 4px; }
.ops { margin-top: 8px; display: flex; justify-content: flex-end; }
.eval-box { padding: 16px; }
</style>
