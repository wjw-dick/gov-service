<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="label">累计完成工单</div><div class="value">{{ data.count || 0 }}</div></div>
      <div class="stat-card"><div class="label">累计工时（小时）</div><div class="value">{{ data.totalHours || 0 }}</div></div>
      <div class="stat-card"><div class="label">按办公区统计</div><div class="value">{{ Object.keys(data.byArea || {}).length }}</div></div>
      <div class="stat-card"><div class="label">按人员统计</div><div class="value">{{ Object.keys(data.byAssignee || {}).length }}</div></div>
    </div>
    <div class="grid-2 section-gap">
      <div class="page-card">
        <div class="page-title"><h2>按办公区工时</h2></div>
        <el-table :data="areaRows" stripe border>
          <el-table-column prop="name" label="办公区" />
          <el-table-column prop="hours" label="工时（小时）" />
        </el-table>
      </div>
      <div class="page-card">
        <div class="page-title"><h2>按人员工时</h2></div>
        <el-table :data="personRows" stripe border>
          <el-table-column prop="name" label="处理人" />
          <el-table-column prop="hours" label="工时（小时）" />
        </el-table>
      </div>
    </div>
    <div class="page-card section-gap">
      <div class="page-title"><h2>工单工时明细 <span class="sub">口径可在全局参数中配置</span></h2></div>
      <el-table :data="data.orders || []" stripe border size="small">
        <el-table-column prop="workOrderNo" label="工单编号" width="155" />
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="areaName" label="办公区" width="100" />
        <el-table-column prop="assigneeName" label="处理人" width="130" />
        <el-table-column prop="workHours" label="工时" width="90" />
        <el-table-column prop="completedAt" label="完成时间" width="165" />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { repairApi } from '@/api'

const data = ref<any>({})
const areaRows = computed(() => Object.entries(data.value.byArea || {}).map(([name, hours]) => ({ name, hours })))
const personRows = computed(() => Object.entries(data.value.byAssignee || {}).map(([name, hours]) => ({ name, hours })))

onMounted(async () => {
  const res: any = await repairApi.hours()
  data.value = res.data || {}
})
</script>

<style scoped>
.grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
</style>
