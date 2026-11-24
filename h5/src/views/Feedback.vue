<template>
  <div class="page">
    <van-nav-bar title="意见反馈" left-arrow @click-left="router.back()" />
    <van-tabs v-model:active="tab">
      <van-tab title="提交建议">
        <div class="card">
          <van-cell-group inset>
            <van-field label="反馈类别" :model-value="category" is-link readonly @click="categoryPicker = true" />
            <van-field v-model="form.content" label="意见建议" type="textarea" rows="4" autosize placeholder="请描述您的诉求或建议" />
          </van-cell-group>
          <div class="uploader-box">
            <div class="muted">附件（可选）</div>
            <van-uploader v-model="files" :after-read="afterRead" multiple :max-count="3" />
          </div>
          <van-button type="primary" block round @click="submit">提交</van-button>
        </div>
      </van-tab>
      <van-tab title="我的建议">
        <div class="card">
          <div v-for="item in list" :key="item.id" class="order">
            <div class="row-between">
              <span class="no">{{ item.feedbackNo }}</span>
              <span class="status" :style="{ color: statusColor(item.status) }">{{ statusText(FEEDBACK_STATUS, item.status) }}</span>
            </div>
            <div class="title">{{ item.category }}</div>
            <div class="muted">{{ item.content }}</div>
            <div class="muted">{{ item.createdAt }} · 归口：{{ item.deptName || '待分流' }}</div>
            <div v-if="item.routeRemark" class="muted">转办说明：{{ item.routeRemark }}</div>
          </div>
          <div v-if="list.length === 0" class="empty">暂无提交记录</div>
        </div>
      </van-tab>
    </van-tabs>

    <van-popup v-model:show="categoryPicker" position="bottom">
      <van-picker :columns="categories" @confirm="onCategory" @cancel="categoryPicker = false" />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { feedbackApi, fileApi } from '../apiModules'
import { FEEDBACK_STATUS, statusColor, statusText } from '../utils'

const router = useRouter()
const tab = ref(0)
const categoryPicker = ref(false)
const category = ref('餐饮服务')
const files = ref<any[]>([])
const list = ref<any[]>([])
const categories = ['餐饮服务', '车辆服务', '维修服务', '其他建议'].map((c) => ({ text: c, value: c }))
const form = reactive<any>({ category: '餐饮服务', content: '', attachments: '' })

function onCategory({ selectedOptions }: any) {
  category.value = selectedOptions[0].value
  form.category = category.value
  categoryPicker.value = false
}

async function afterRead(item: any) {
  item.status = 'uploading'
  const formData = new FormData()
  formData.append('file', item.file)
  formData.append('bizType', 'feedback')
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
  if (!form.content) {
    showToast('请填写意见建议')
    return
  }
  await feedbackApi.apply(form)
  showSuccessToast('已提交')
  form.content = ''
  form.attachments = ''
  files.value = []
  tab.value = 1
  loadMy()
}

async function loadMy() {
  const res: any = await feedbackApi.my()
  list.value = res.data || []
}

onMounted(loadMy)
</script>

<style scoped>
.uploader-box { padding: 12px 16px; }
.order { padding: 14px 0; border-bottom: 1px solid #f1f5f9; }
.no { font-size: 12px; color: #6b7280; }
.title { font-size: 14px; font-weight: 600; margin: 8px 0 4px; }
</style>
