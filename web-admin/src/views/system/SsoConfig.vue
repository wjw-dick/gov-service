<template>
  <div class="page-card">
    <div class="page-title"><h2>SSO 配置 <span class="sub">OAuth2 / CAS / OIDC / Sa-Token</span></h2>
      <el-button type="primary" @click="save">保存配置</el-button>
    </div>
    <el-form label-width="140px" class="section-gap">
      <el-form-item label="认证协议">
        <el-radio-group v-model="form.protocol">
          <el-radio value="NONE">未启用</el-radio><el-radio value="OAUTH2">OAuth2</el-radio>
          <el-radio value="CAS">CAS</el-radio><el-radio value="OIDC">OIDC</el-radio><el-radio value="SA_TOKEN">Sa-Token</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="统一认证根地址"><el-input v-model="form.baseUrl" placeholder="https://sso.example.gov.cn" /></el-form-item>
      <el-form-item label="Client ID"><el-input v-model="form.clientId" /></el-form-item>
      <el-form-item label="Client Secret"><el-input v-model="form.clientSecret" type="password" show-password placeholder="留空不修改" /></el-form-item>
      <el-form-item label="Service 地址"><el-input v-model="form.service" placeholder="必须为 https 且与站点一致" /></el-form-item>
      <el-alert type="warning" :closable="false" show-icon
                title="统一用户中心不可用时，已登录会话保持有效，新登录按本地账号 + 双因素降级。" />
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { systemApi } from '@/api'

const form = reactive<any>({ protocol: 'NONE', baseUrl: '', clientId: '', clientSecret: '', service: '' })

async function load() {
  const res: any = await systemApi.config('SSO')
  try {
    Object.assign(form, JSON.parse(res.data.configJson || '{}'))
  } catch {
    // ignore
  }
}

async function save() {
  await systemApi.saveConfig('SSO', JSON.stringify(form))
  ElMessage.success('SSO 配置已保存')
}

onMounted(load)
</script>
