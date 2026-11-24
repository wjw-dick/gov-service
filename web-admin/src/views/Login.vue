<template>
  <div class="login-page">
    <div class="login-panel">
      <div class="brand-side">
        <div class="emblem">政</div>
        <h1>机关服务平台</h1>
        <p class="sub">一网通办 · 九类服务 · 统一工单 · 多端协同</p>
        <ul class="feature-list">
          <li><span>01</span> 通知公告 · 餐饮预约 · 洗衣公示</li>
          <li><span>02</span> 户籍服务 · 报修服务 · 通信服务</li>
          <li><span>03</span> 公务用车 · 维修代检 · 意见反馈</li>
        </ul>
        <div class="secure">等保三级 · 多租户隔离 · 全操作审计</div>
      </div>
      <div class="form-side">
        <h2>管理端登录</h2>
        <p class="hint">请使用统一身份认证账号登录，管理终端支持双因素认证</p>
        <el-form :model="form" label-position="top" @keyup.enter="submit">
          <el-form-item label="单位编码">
            <el-input v-model="form.tenantCode" placeholder="请输入单位编码" size="large">
              <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">登 录</el-button>
        </el-form>
        <div class="demo">
          <div class="demo-title">演示账号</div>
          <div class="demo-row"><span>租户管理员</span><code>admin / Admin@123</code></div>
          <div class="demo-row"><span>报修中心</span><code>repair / Repair@123</code></div>
          <div class="demo-row"><span>维修人员</span><code>fixer / Fixer@123</code></div>
          <div class="demo-row"><span>用工单位编码</span><code>yuanbenji</code></div>
        </div>
        <div class="platform-link" @click="router.push('/platform/login')">平台运营端登录 →</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { Lock, OfficeBuilding, User } from '@element-plus/icons-vue'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({ tenantCode: 'yuanbenji', username: '', password: '' })

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.loginTenant(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch {
    // 错误提示已由拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 15% 20%, rgba(37, 99, 235, 0.35), transparent 40%),
    radial-gradient(circle at 85% 80%, rgba(212, 160, 23, 0.25), transparent 40%),
    linear-gradient(135deg, #0b1f45 0%, #123a7a 55%, #0b1f45 100%);
  padding: 24px;
}
.login-panel {
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  width: 980px;
  max-width: 100%;
  min-height: 580px;
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 30px 80px rgba(3, 12, 32, 0.45);
}
.brand-side {
  background: linear-gradient(160deg, #0f2a5c 0%, #1d4ed8 100%);
  color: #fff;
  padding: 48px 44px;
  position: relative;
  display: flex;
  flex-direction: column;
}
.brand-side::after {
  content: '';
  position: absolute;
  right: -80px;
  bottom: -120px;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  border: 40px solid rgba(255, 255, 255, 0.06);
}
.emblem {
  width: 54px;
  height: 54px;
  border-radius: 12px;
  background: linear-gradient(135deg, #f0c040, #b8860b);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 26px;
}
.brand-side h1 { font-size: 32px; margin: 0; letter-spacing: 2px; }
.sub { color: #b9cdf0; margin-top: 10px; font-size: 14px; letter-spacing: 1px; }
.feature-list { list-style: none; padding: 0; margin: 46px 0 0; }
.feature-list li { display: flex; align-items: center; gap: 12px; margin-bottom: 18px; color: #dbe7fb; font-size: 14px; }
.feature-list li span { font-size: 11px; color: #f0c040; border: 1px solid rgba(240, 192, 64, 0.5); border-radius: 4px; padding: 2px 6px; }
.secure { margin-top: auto; font-size: 12px; color: #93a9cf; letter-spacing: 1px; }
.form-side { padding: 52px 48px 36px; display: flex; flex-direction: column; }
.form-side h2 { margin: 0; font-size: 24px; color: #0f2a5c; }
.hint { color: #8a94a6; font-size: 12px; margin: 8px 0 26px; }
.submit { width: 100%; margin-top: 6px; letter-spacing: 6px; background: #1d4ed8; }
.demo { margin-top: 22px; background: #f7f9fd; border: 1px dashed #d7e0f0; border-radius: 8px; padding: 12px 14px; }
.demo-title { font-size: 12px; color: #6b7280; margin-bottom: 8px; }
.demo-row { display: flex; justify-content: space-between; font-size: 12px; color: #4b5563; margin-top: 4px; }
.demo-row code { color: #1d4ed8; }
.platform-link { margin-top: auto; text-align: right; font-size: 12px; color: #1d4ed8; cursor: pointer; }
</style>
