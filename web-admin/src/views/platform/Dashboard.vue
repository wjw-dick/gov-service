<template>
  <div>
    <div class="banner">
      <div>
        <h2>平台运营总览</h2>
        <p>多租户 SaaS 底盘 · 套餐配额 · 账单计费 · 全平台审计</p>
      </div>
      <div class="badge">院本级 · 首租户已开通</div>
    </div>
    <div class="stat-grid section-gap">
      <div class="stat-card"><div class="label">租户总数</div><div class="value">{{ data.tenantCount || 0 }}</div></div>
      <div class="stat-card"><div class="label">正常租户</div><div class="value">{{ data.activeCount || 0 }}</div></div>
      <div class="stat-card"><div class="label">试用租户</div><div class="value">{{ data.trialCount || 0 }}</div></div>
      <div class="stat-card"><div class="label">30 天内到期</div><div class="value red">{{ data.expiringCount || 0 }}</div></div>
      <div class="stat-card"><div class="label">席位总量</div><div class="value">{{ data.seatUsed || 0 }}</div></div>
      <div class="stat-card"><div class="label">待支付账单</div><div class="value red">{{ data.billsUnpaid || 0 }}</div></div>
    </div>
    <div class="page-card section-gap">
      <div class="page-title"><h2>租户概览</h2><el-button text type="primary" @click="router.push('/platform/tenants')">租户管理</el-button></div>
      <el-table :data="data.tenants || []" stripe border>
        <el-table-column prop="tenantCode" label="单位编码" width="140" />
        <el-table-column prop="tenantName" label="单位名称" min-width="160" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><status-tag :status="row.status" :map="TENANT_STATUS" /></template>
        </el-table-column>
        <el-table-column prop="seatLimit" label="席位上限" width="100" />
        <el-table-column prop="orgLimit" label="组织上限" width="100" />
        <el-table-column prop="expireAt" label="到期时间" width="165" />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import StatusTag from '@/components/StatusTag.vue'
import { platformApi } from '@/api'
import { TENANT_STATUS } from '@/utils/labels'

const router = useRouter()
const data = ref<any>({})

onMounted(async () => {
  const res: any = await platformApi.dashboard()
  data.value = res.data || {}
})
</script>

<style scoped>
.banner { background: linear-gradient(120deg, #0f172a 0%, #1e3a8a 65%, #1d4ed8 100%); color: #fff; border-radius: 12px; padding: 24px 28px; display: flex; justify-content: space-between; align-items: center; }
.banner h2 { margin: 0; font-size: 22px; }
.banner p { margin: 8px 0 0; color: #c7d5ee; font-size: 13px; }
.badge { font-size: 12px; border: 1px solid rgba(255, 255, 255, 0.4); padding: 6px 12px; border-radius: 14px; }
</style>
