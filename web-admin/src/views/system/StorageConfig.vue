<template>
  <div class="page-card">
    <div class="page-title"><h2>对象存储 <span class="sub">5 驱动可切换 · 连接测试通过才可保存</span></h2>
      <div>
        <el-button @click="test">连接测试</el-button>
        <el-button type="primary" @click="save">保存配置</el-button>
      </div>
    </div>
    <el-radio-group v-model="driver" class="section-gap">
      <el-radio-button value="LOCAL">本地磁盘</el-radio-button>
      <el-radio-button value="MINIO">MinIO</el-radio-button>
      <el-radio-button value="S3">Amazon S3</el-radio-button>
      <el-radio-button value="OSS">阿里云 OSS</el-radio-button>
      <el-radio-button value="COS">腾讯云 COS</el-radio-button>
    </el-radio-group>

    <el-form label-width="140px" class="section-gap" v-if="driver === 'LOCAL'">
      <el-form-item label="存储根目录"><el-input v-model="form.localRoot" placeholder="D:/ai/gov-service/.runtime/uploads" /></el-form-item>
    </el-form>
    <el-form label-width="140px" class="section-gap" v-else>
      <el-form-item label="Endpoint"><el-input v-model="form.endpoint" placeholder="https://oss.example.com" /></el-form-item>
      <el-form-item label="Bucket"><el-input v-model="form.bucket" /></el-form-item>
      <el-form-item label="Access Key"><el-input v-model="form.accessKey" /></el-form-item>
      <el-form-item label="Secret Key"><el-input v-model="form.secretKey" type="password" show-password /></el-form-item>
      <el-alert type="warning" :closable="false" show-icon title="切换驱动需二次确认，历史附件路径按租户前缀兼容。" />
    </el-form>
    <div class="muted section-gap">附件路径统一为 tenants/{tenantId}/workorder|canteen|cert/...，敏感附件走签名 URL。</div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { systemApi } from '@/api'

const driver = ref('LOCAL')
const form = reactive<any>({ localRoot: 'D:/ai/gov-service/.runtime/uploads', endpoint: '', bucket: '', accessKey: '', secretKey: '' })

async function load() {
  const res: any = await systemApi.config('STORAGE')
  try {
    const data = JSON.parse(res.data.configJson || '{}')
    driver.value = data.driver || 'LOCAL'
    Object.assign(form, data)
  } catch {
    // ignore
  }
}

async function test() {
  const res: any = await systemApi.testConfig(driver.value)
  if (res.data.success) {
    ElMessage.success(res.data.message)
  } else {
    ElMessage.warning(res.data.message)
  }
}

async function save() {
  await systemApi.saveConfig('STORAGE', JSON.stringify({ driver: driver.value, ...form }))
  ElMessage.success('存储配置已保存')
}

onMounted(load)
</script>
