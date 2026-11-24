<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="label">工单总数</div><div class="value">{{ data.workOrderTotal || 0 }}</div></div>
      <div class="stat-card"><div class="label">累计工时</div><div class="value">{{ data.workOrderHours || 0 }}</div></div>
      <div class="stat-card"><div class="label">餐饮订单</div><div class="value">{{ data.canteenOrderTotal || 0 }}</div></div>
      <div class="stat-card"><div class="label">意见反馈</div><div class="value">{{ data.feedbackTotal || 0 }}</div></div>
      <div class="stat-card"><div class="label">户籍申请</div><div class="value">{{ data.householdTotal || 0 }}</div></div>
      <div class="stat-card"><div class="label">在册公告</div><div class="value">{{ data.publishedNotices || 0 }}</div></div>
    </div>

    <div class="grid-3 section-gap">
      <div class="page-card">
        <div class="page-title"><h2>工单按类型</h2></div>
        <el-table :data="typeRows" stripe border>
          <el-table-column prop="name" label="类型" /><el-table-column prop="count" label="数量" />
        </el-table>
      </div>
      <div class="page-card">
        <div class="page-title"><h2>工单按状态</h2></div>
        <el-table :data="statusRows" stripe border>
          <el-table-column prop="name" label="状态" /><el-table-column prop="count" label="数量" />
        </el-table>
      </div>
      <div class="page-card">
        <div class="page-title"><h2>工单按区域</h2></div>
        <el-table :data="areaRows" stripe border>
          <el-table-column prop="name" label="区域" /><el-table-column prop="count" label="数量" />
        </el-table>
      </div>
    </div>

    <div class="page-card section-gap">
      <div class="page-title"><h2>工单明细导出 <span class="sub">导出限本租户并留痕</span></h2>
        <el-button type="primary" :icon="Download" @click="exportCsv">导出工单表</el-button>
      </div>
      <el-table :data="data.orders || []" stripe border size="small">
        <el-table-column prop="workOrderNo" label="工单编号" width="155" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">{{ BUSINESS_TYPE[row.businessType] || row.businessType }}</template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
        <el-table-column label="状态" width="95">
          <template #default="{ row }"><status-tag :status="row.status" :map="WORK_ORDER_STATUS" /></template>
        </el-table-column>
        <el-table-column prop="areaName" label="区域" width="90" />
        <el-table-column prop="assigneeName" label="处理人" width="130" />
        <el-table-column prop="workHours" label="工时" width="80" />
        <el-table-column prop="createdAt" label="创建时间" width="165" />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Download } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { reportApi } from '@/api'
import { BUSINESS_TYPE, WORK_ORDER_STATUS } from '@/utils/labels'

const data = ref<any>({})
const typeRows = computed(() => Object.entries(data.value.workOrderByType || {}).map(([k, v]) => ({ name: BUSINESS_TYPE[k] || k, count: v })))
const statusRows = computed(() => Object.entries(data.value.workOrderByStatus || {}).map(([k, v]) => ({ name: WORK_ORDER_STATUS[k] || k, count: v })))
const areaRows = computed(() => Object.entries(data.value.workOrderByArea || {}).map(([k, v]) => ({ name: k, count: v })))

async function exportCsv() {
  const res: any = await reportApi.exportOrders({})
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = 'workorders.csv'
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(async () => {
  const res: any = await reportApi.summary()
  data.value = res.data || {}
})
</script>

<style scoped>
.grid-3 { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
@media (max-width: 1200px) { .grid-3 { grid-template-columns: 1fr; } }
</style>
