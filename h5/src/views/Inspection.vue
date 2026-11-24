<template>
  <div class="page">
    <van-nav-bar title="维修代检" left-arrow @click-left="router.back()" />
    <van-tabs v-model:active="tab">
      <van-tab title="服务申请">
        <div class="card">
          <van-cell-group inset>
            <van-field label="申请类型">
              <template #input>
                <van-radio-group v-model="form.applyType" direction="horizontal">
                  <van-radio name="INSPECTION">车辆代检</van-radio>
                  <van-radio name="REPAIR">车辆维修</van-radio>
                </van-radio-group>
              </template>
            </van-field>
            <van-field v-model="form.plateNo" label="车牌号" placeholder="如 京A·10001" />
            <van-field label="服务区域" :model-value="areaLabel" is-link readonly @click="areaPicker = true" />
            <van-field v-model="form.description" label="需求描述" type="textarea" rows="3" autosize />
          </van-cell-group>
          <van-button type="primary" block round class="submit" @click="submit">提交申请</van-button>
        </div>
      </van-tab>
      <van-tab title="我的申请">
        <div class="card">
          <div v-for="app in list" :key="app.id" class="order">
            <div class="row-between">
              <span class="no">{{ app.applicationNo }}</span>
              <span class="status" :style="{ color: statusColor(app.status) }">{{ statusText(INSPECTION_STATUS, app.status) }}</span>
            </div>
            <div class="title">{{ app.applyType === 'REPAIR' ? '车辆维修' : '车辆代检' }} · {{ app.plateNo }}</div>
            <div class="muted">{{ app.createdAt }}</div>
            <div v-if="app.result" class="muted">服务结果：{{ app.result }}</div>
            <div class="ops">
              <van-button v-if="app.status === 'COMPLETED' && !app.evaluationScore" size="mini" type="primary" @click="openEvaluate(app)">评价</van-button>
            </div>
          </div>
          <div v-if="list.length === 0" class="empty">暂无申请</div>
        </div>
      </van-tab>
    </van-tabs>

    <van-popup v-model:show="areaPicker" position="bottom">
      <van-picker :columns="areas" @confirm="onArea" @cancel="areaPicker = false" />
    </van-popup>

    <van-dialog v-model:show="evaluateShow" title="维修代检评价" show-cancel-button @confirm="confirmEvaluate">
      <div class="eval-box">
        <van-rate v-model="score" />
        <van-field v-model="evaluateContent" type="textarea" rows="2" placeholder="请填写评价内容" />
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { inspectionApi } from '../apiModules'
import { INSPECTION_STATUS, statusColor, statusText } from '../utils'

const router = useRouter()
const tab = ref(0)
const areaPicker = ref(false)
const list = ref<any[]>([])
const evaluateShow = ref(false)
const evaluateContent = ref('')
const score = ref(5)
const current = ref<any>(null)
const areas = [{ text: '一区', value: 1 }, { text: '二区', value: 2 }, { text: '三区', value: 3 }]
const form = reactive<any>({ applyType: 'INSPECTION', plateNo: '', areaId: 1, description: '' })
const areaLabel = computed(() => areas.find((a) => a.value === form.areaId)?.text || '请选择')

function onArea({ selectedOptions }: any) {
  form.areaId = selectedOptions[0].value
  areaPicker.value = false
}

async function submit() {
  if (!form.plateNo) {
    showToast('请填写车牌号')
    return
  }
  await inspectionApi.apply(form)
  showSuccessToast('申请已提交')
  tab.value = 1
  loadMy()
}

async function loadMy() {
  const res: any = await inspectionApi.my()
  list.value = res.data || []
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
  await inspectionApi.evaluate(current.value.workOrderId, { score: score.value, content: evaluateContent.value })
  showSuccessToast('评价成功')
  loadMy()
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
