<template>
  <div class="page">
    <van-nav-bar title="户籍服务" left-arrow @click-left="router.back()" />
    <van-tabs v-model:active="tab">
      <van-tab title="事项申请">
        <div class="card">
          <van-cell-group inset>
            <van-field label="服务事项" :model-value="itemLabel" is-link readonly @click="itemPicker = true" />
            <van-field v-model="form.content" label="申请内容" type="textarea" rows="3" autosize placeholder="请说明申请事由" />
          </van-cell-group>
          <div class="uploader-box">
            <div class="muted">证明材料（拍照或相册上传）</div>
            <van-uploader v-model="files" :after-read="afterRead" multiple :max-count="5" />
          </div>
          <van-button type="primary" block round :loading="submitting" @click="submit">提交申请</van-button>
          <div class="form-tip">敏感材料加密存储，仅审批人员可查看并留痕。</div>
        </div>
      </van-tab>
      <van-tab title="我的申请">
        <div class="card">
          <div v-for="app in list" :key="app.id" class="order">
            <div class="row-between">
              <span class="no">{{ app.applicationNo }}</span>
              <span class="status" :style="{ color: statusColor(app.status) }">{{ statusText(HOUSEHOLD_STATUS, app.status) }}</span>
            </div>
            <div class="title">{{ app.itemName }}</div>
            <div class="muted">{{ app.createdAt }}</div>
            <div v-if="app.approveRemark" class="muted">审批意见：{{ app.approveRemark }}</div>
          </div>
          <div v-if="list.length === 0" class="empty">暂无申请</div>
        </div>
      </van-tab>
    </van-tabs>

    <van-popup v-model:show="itemPicker" position="bottom">
      <van-picker :columns="itemColumns" @confirm="onItem" @cancel="itemPicker = false" />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { fileApi, householdApi } from '../apiModules'
import { HOUSEHOLD_STATUS, statusColor, statusText } from '../utils'

const router = useRouter()
const tab = ref(0)
const items = ref<any[]>([])
const list = ref<any[]>([])
const itemPicker = ref(false)
const submitting = ref(false)
const files = ref<any[]>([])
const form = reactive<any>({ itemId: null, content: '', attachments: '' })

const itemColumns = computed(() => items.value.map((i) => ({ text: i.itemName, value: i.id })))
const itemLabel = computed(() => items.value.find((i) => i.id === form.itemId)?.itemName || '请选择事项')

function onItem({ selectedOptions }: any) {
  form.itemId = selectedOptions[0].value
  itemPicker.value = false
}

async function afterRead(item: any) {
  item.status = 'uploading'
  const formData = new FormData()
  formData.append('file', item.file)
  formData.append('bizType', 'cert')
  formData.append('sensitive', 'true')
  try {
    const res: any = await fileApi.upload(formData)
    item.status = 'done'
    item.url = res.data.url
    form.attachments = files.value.map((f: any) => f.url).filter(Boolean).join(',')
  } catch {
    item.status = 'failed'
  }
}

async function submit() {
  if (!form.itemId || !form.content) {
    showToast('请选择事项并填写申请内容')
    return
  }
  submitting.value = true
  try {
    await householdApi.apply(form)
    showSuccessToast('申请已提交')
    form.content = ''
    form.attachments = ''
    files.value = []
    tab.value = 1
    loadMy()
  } finally {
    submitting.value = false
  }
}

async function loadMy() {
  const res: any = await householdApi.my()
  list.value = res.data || []
}

onMounted(async () => {
  const res: any = await householdApi.items()
  items.value = res.data || []
  form.itemId = items.value[0]?.id || null
  loadMy()
})
</script>

<style scoped>
.uploader-box { padding: 12px 16px; }
.order { padding: 14px 0; border-bottom: 1px solid #f1f5f9; }
.order:last-child { border-bottom: none; }
.no { font-size: 12px; color: #6b7280; }
.title { font-size: 14px; font-weight: 600; margin: 8px 0 4px; }
</style>
