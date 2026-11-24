<template>
  <div class="platform-login">
    <div class="card">
      <div class="badge">SaaS</div>
      <h1>平台运营端</h1>
      <p>租户开通 · 套餐配额 · 账单计费 · 平台审计</p>
      <el-form :model="form" label-position="top" @keyup.enter="submit">
        <el-form-item label="平台账号">
          <el-input v-model="form.username" size="large" placeholder="请输入平台账号">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password size="large" placeholder="请输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">登 录</el-button>
      </el-form>
      <div class="demo">演示账号：admin / Admin@123</div>
      <div class="back" @click="router.push('/login')">← 返回租户管理端</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { Lock, User } from '@element-plus/icons-vue'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    await auth.loginPlatform(form)
    ElMessage.success('登录成功')
    router.push('/platform/dashboard')
  } catch {
    // ignore
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.platform-login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0b1220 0%, #172554 60%, #0b1220 100%);
}
.card {
  width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 40px 38px 30px;
  box-shadow: 0 30px 70px rgba(0, 0, 0, 0.4);
  position: relative;
}
.badge {
  position: absolute;
  top: 22px;
  right: 24px;
  font-size: 11px;
  background: #fef3c7;
  color: #92400e;
  padding: 3px 8px;
  border-radius: 10px;
  letter-spacing: 1px;
}
.card h1 { margin: 0; font-size: 24px; color: #0f2a5c; }
.card p { color: #8a94a6; font-size: 12px; margin: 8px 0 26px; }
.submit { width: 100%; letter-spacing: 6px; }
.demo { text-align: center; color: #9ca3af; font-size: 12px; margin-top: 18px; }
.back { text-align: center; color: #1d4ed8; font-size: 12px; margin-top: 16px; cursor: pointer; }
</style>
