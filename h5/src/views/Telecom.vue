<template>
  <div class="page">
    <van-nav-bar title="通信服务" left-arrow @click-left="router.back()" />
    <van-tabs v-model:active="tab">
      <van-tab title="业务申请">
        <div class="card">
          <van-cell-group inset>
            <van-field label="业务类型" :model-value="typeLabel" is-link readonly @click="typePicker = true" />
            <van-field v-model="form.address" label="安装地址" placeholder="楼栋 / 楼层 / 房间" />
            <van-field v-model="form.applicantPhone" label="联系电话" />
            <van-field v-model="form.description" label="需求说明" type="textarea" rows="3" autosize />
          </van-cell-group>
          <van-button type="primary" block round class="submit" @click="submit">提交申请</van-button>
          <div class="form-tip">装 / 移 / 改 / 撤四类业务共用工单，审批后统一派单。</div>
        </div>
      </van-tab>
      <van-tab title="我的申请">
        <div class="card">
          <div v-for="app in list" :key="app.id" class="order">
            <div class="row-between">
              <span class="no">{{ app.workOrderNo }}</span>
              <span class="status" :style="{ color: statusColor(app.status) }">{{ statusText(WORK_STATUS, app.status) }}</span>
            </div>
            <div class="title">{{ app.title }}</div>
            <div class="muted">{{ app.createdAt }}</div>
            <div v-if="app.approveRemark" class="muted">审批意见：{{ app.approveRemark }}</div>
            <div class="ops">
              <van-button v-if="app.status === 'COMPLETED' && !app.evaluationScore" size="mini" type="primary" @click="openEvaluate(app)">评价</van-button>
            </div>
          </div>
          <div v-if="list.length === 0" class="empty">暂无申请</div>
        </div>
      </van-tab>
    </van-tabs>

    <van-popup v-model:show="typePicker" position="bottom">
      <van-picker :columns="types" @confirm="onType" @cancel="typePicker = false" />
    </van-popup>

    <van-dialog v-model:show="evaluateShow" title="通信服务评价" show-cancel-button @confirm="confirmEvaluate">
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
import { telecomApi } from '../apiModules'
import { statusColor, statusText, WORK_STATUS } from '../utils'

const router = useRouter()
const tab = ref(0)
const typePicker = ref(false)
const list = ref<any[]>([])
const evaluateShow = ref(false)
const evaluateContent = ref('')
const score = ref(5)
const current = ref<any>(null)
const types = [
  { text: '装电话', value: 'INSTALL' },
  { text: '移电话', value: 'MOVE' },
  { text: '改电话', value: 'MODIFY' },
  { text: '撤电话', value: 'REMOVE' }
]
const form = reactive<any>({ telecomType: 'INSTALL', telecomTypeName: '装电话', address: '', applicantPhone: '', description: '' })
const typeLabel = computed(() => form.telecomTypeName)

function onType({ selectedOptions }: any) {
  form.telecomType = selectedOptions[0].value
  form.telecomTypeName = selectedOptions[0].text
  typePicker.value = false
}

async function submit() {
  if (!form.address) {
    showToast('请填写安装地址')
    return
  }
  await telecomApi.apply(form)
  showSuccessToast('申请已提交')
  tab.value = 1
  loadMy()
}

async function loadMy() {
  const res: any = await telecomApi.my()
  list.value = res.data || []
}

function openEvaluate(app: any) {
  current.value = app
  score.value = 5
  evaluateContent.value = ''
  evaluateShow.value = true
}

async function confirmEvaluate() {
  await telecomApi.evaluate(current.value.id, { score: score.value, content: evaluateContent.value })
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
