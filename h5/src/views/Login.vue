<template>
  <div class="login">
    <div class="brand">
      <div class="emblem">政</div>
      <h1>机关服务平台</h1>
      <p>九类服务 · 一网通办 · 多端协同</p>
    </div>
    <div class="panel">
      <van-cell-group inset>
        <van-field v-model="form.tenantCode" label="单位编码" placeholder="请输入单位编码" />
        <van-field v-model="form.username" label="用户名" placeholder="统一身份认证账号" />
        <van-field v-model="form.password" type="password" label="密码" placeholder="请输入密码" />
      </van-cell-group>
      <div class="actions">
        <van-button type="primary" block round :loading="loading" @click="submit">登 录</van-button>
      </div>
      <div class="demo">
        <div>演示账号：zhangsan / Staff@123</div>
        <div>单位编码：yuanbenji</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { authApi } from '../apiModules'

const router = useRouter()
const loading = ref(false)
const form = reactive({ tenantCode: 'yuanbenji', username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    showToast('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res: any = await authApi.login(form)
    localStorage.setItem('gov_h5_token', res.data.token)
    localStorage.setItem('gov_h5_user', JSON.stringify(res.data.user))
    showToast('登录成功')
    router.replace('/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login { min-height: 100vh; background: linear-gradient(160deg, #0f2a5c 0%, #1d4ed8 100%); padding: 50px 20px; }
.brand { text-align: center; color: #fff; margin-bottom: 28px; }
.emblem { width: 60px; height: 60px; margin: 0 auto 14px; background: linear-gradient(135deg, #f0c040, #b8860b); border-radius: 14px; display: flex; align-items: center; justify-content: center; font-size: 30px; font-weight: 700; }
.brand h1 { margin: 0; font-size: 24px; letter-spacing: 2px; }
.brand p { color: #c7d5ee; font-size: 12px; margin-top: 8px; }
.panel { background: rgba(255, 255, 255, 0.98); border-radius: 16px; padding: 20px 0 16px; }
.actions { padding: 18px 16px 0; }
.demo { text-align: center; color: #9ca3af; font-size: 11px; margin-top: 16px; line-height: 1.8; }
</style>
