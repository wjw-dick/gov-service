<template>
  <div class="page">
    <van-nav-bar title="报修申请" left-arrow @click-left="router.back()">
      <template #right><span class="muted" @click="router.push('/repair/my')">我的报修</span></template>
    </van-nav-bar>
    <div class="card">
      <van-cell-group inset>
        <van-field label="办公区" :model-value="areaLabel" is-link readonly @click="areaPicker = true" />
        <van-field label="报修类型" :model-value="typeLabel" is-link readonly @click="typePicker = true" />
        <van-field v-model="form.address" label="具体位置" placeholder="楼栋 / 楼层 / 房间" />
        <van-field v-model="form.applicantPhone" label="联系电话" placeholder="便于维修人员联系" />
        <van-field v-model="form.description" label="问题描述" type="textarea" rows="3" autosize placeholder="请描述故障情况" />
      </van-cell-group>
      <div class="uploader-box">
        <div class="muted">现场照片</div>
        <van-uploader v-model="files" :after-read="afterRead" multiple :max-count="4" />
      </div>
      <van-button type="primary" block round class="submit" :loading="submitting" @click="submit">提交报修</van-button>
      <div class="form-tip">提交后可在“我的报修”查看进度，受理或派单前可取消。</div>
    </div>

    <van-popup v-model:show="areaPicker" position="bottom">
      <van-picker :columns="areas" @confirm="onArea" @cancel="areaPicker = false" />
    </van-popup>
    <van-popup v-model:show="typePicker" position="bottom">
      <van-picker :columns="types" @confirm="onType" @cancel="typePicker = false" />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { fileApi, repairApi } from '../apiModules'

const router = useRouter()
const areaPicker = ref(false)
const typePicker = ref(false)
const submitting = ref(false)
const files = ref<any[]>([])
const areas = [{ text: '一区', value: 1 }, { text: '二区', value: 2 }, { text: '三区', value: 3 }]
const types = [
  { text: '水电维修', value: 'WATER_ELEC' },
  { text: '家具维修', value: 'FURNITURE' },
  { text: '电脑设备', value: 'COMPUTER' }
]
const form = reactive<any>({ areaId: 1, areaName: '一区', repairType: 'WATER_ELEC', address: '', applicantPhone: '', description: '', images: '' })

const areaLabel = computed(() => form.areaName || '请选择')
const typeLabel = computed(() => types.find((t) => t.value === form.repairType)?.text || '请选择')

function onArea({ selectedOptions }: any) {
  form.areaId = selectedOptions[0].value
  form.areaName = selectedOptions[0].text
  areaPicker.value = false
}

function onType({ selectedOptions }: any) {
  form.repairType = selectedOptions[0].value
  typePicker.value = false
}

async function afterRead(item: any) {
  item.status = 'uploading'
  const formData = new FormData()
  formData.append('file', item.file)
  formData.append('bizType', 'workorder')
  try {
    const res: any = await fileApi.upload(formData)
    item.status = 'done'
    item.url = res.data.url
    form.images = files.value.map((f: any) => f.url).filter(Boolean).join(',')
  } catch {
    item.status = 'failed'
  }
}

async function submit() {
  if (!form.description) {
    showToast('请填写问题描述')
    return
  }
  submitting.value = true
  try {
    await repairApi.apply(form)
    showSuccessToast('报修已提交')
    router.replace('/repair/my')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.uploader-box { padding: 12px 16px; }
.submit { margin-top: 12px; }
</style>
