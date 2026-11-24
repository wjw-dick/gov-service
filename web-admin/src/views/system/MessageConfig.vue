<template>
  <div class="page-card">
    <div class="page-title"><h2>消息配置 <span class="sub">4 通道 + 短信 6 渠道</span></h2>
      <el-button type="primary" @click="save">保存配置</el-button>
    </div>
    <el-form label-width="140px" class="section-gap">
      <el-form-item label="启用通道">
        <el-checkbox v-model="channels.IN_APP">站内信</el-checkbox>
        <el-checkbox v-model="channels.SMS">短信</el-checkbox>
        <el-checkbox v-model="channels.MP_SUBSCRIBE">小程序订阅消息</el-checkbox>
        <el-checkbox v-model="channels.PUSH">移动端推送</el-checkbox>
      </el-form-item>
      <el-form-item label="短信渠道">
        <el-radio-group v-model="smsChannel">
          <el-radio value="ALIYUN">阿里云</el-radio><el-radio value="TENCENT">腾讯云</el-radio>
          <el-radio value="HUAWEI">华为云</el-radio><el-radio value="JD">京东云</el-radio>
          <el-radio value="SNS">Amazon SNS</el-radio><el-radio value="LOCAL_LOG">本地日志</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-alert type="info" :closable="false" show-icon
                title="未启用渠道不阻断主流程，验证码与通知仅写操作日志，可在审计日志中查询。" />
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { systemApi } from '@/api'

const channels = reactive<any>({ IN_APP: true, SMS: false, MP_SUBSCRIBE: false, PUSH: false })
const smsChannel = ref('LOCAL_LOG')

async function load() {
  const res: any = await systemApi.config('MESSAGE')
  try {
    const data = JSON.parse(res.data.configJson || '{}')
    Object.assign(channels, data.channels || {})
    smsChannel.value = data.smsChannel || 'LOCAL_LOG'
  } catch {
    // ignore
  }
}

async function save() {
  await systemApi.saveConfig('MESSAGE', JSON.stringify({ channels, smsChannel: smsChannel.value }))
  ElMessage.success('消息配置已保存')
}

onMounted(load)
</script>
