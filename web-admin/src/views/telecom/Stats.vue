<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="label">通信申请总数</div><div class="value">{{ data.total || 0 }}</div></div>
      <div class="stat-card"><div class="label">待审批</div><div class="value red">{{ (data.byStatus || {}).PENDING_APPROVAL || 0 }}</div></div>
      <div class="stat-card"><div class="label">待派单</div><div class="value">{{ (data.byStatus || {}).PENDING_DISPATCH || 0 }}</div></div>
      <div class="stat-card"><div class="label">已完成</div><div class="value">{{ (data.byStatus || {}).COMPLETED || 0 }}</div></div>
    </div>
    <div class="grid-2 section-gap">
      <div class="page-card">
        <div class="page-title"><h2>按状态分布</h2></div>
        <el-table :data="statusRows" stripe border>
          <el-table-column prop="name" label="状态" /><el-table-column prop="count" label="数量" />
        </el-table>
      </div>
      <div class="page-card">
        <div class="page-title"><h2>按区域分布</h2></div>
        <el-table :data="areaRows" stripe border>
          <el-table-column prop="name" label="区域" /><el-table-column prop="count" label="数量" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { telecomApi } from '@/api'
import { WORK_ORDER_STATUS } from '@/utils/labels'

const data = ref<any>({})
const statusRows = computed(() => Object.entries(data.value.byStatus || {}).map(([k, v]) => ({ name: WORK_ORDER_STATUS[k] || k, count: v })))
const areaRows = computed(() => Object.entries(data.value.byArea || {}).map(([k, v]) => ({ name: k, count: v })))

onMounted(async () => {
  const res: any = await telecomApi.stats()
  data.value = res.data || {}
})
</script>

<style scoped>
.grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
</style>
