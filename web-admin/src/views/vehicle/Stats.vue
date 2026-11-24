<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="label">用车申请总数</div><div class="value">{{ data.total || 0 }}</div></div>
      <div class="stat-card"><div class="label">待审批</div><div class="value red">{{ (data.byStatus || {}).PENDING_APPROVAL || 0 }}</div></div>
      <div class="stat-card"><div class="label">已调度</div><div class="value">{{ (data.byStatus || {}).DISPATCHED || 0 }}</div></div>
      <div class="stat-card"><div class="label">已还车</div><div class="value">{{ (data.byStatus || {}).RETURNED || 0 }}</div></div>
    </div>
    <div class="grid-2 section-gap">
      <div class="page-card">
        <div class="page-title"><h2>按部门汇总</h2></div>
        <el-table :data="deptRows" stripe border>
          <el-table-column prop="name" label="部门" /><el-table-column prop="count" label="申请数" />
        </el-table>
      </div>
      <div class="page-card">
        <div class="page-title"><h2>驾驶员出车统计</h2></div>
        <el-table :data="driverRows" stripe border>
          <el-table-column prop="name" label="驾驶员" /><el-table-column prop="count" label="出车次数" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { vehicleApi } from '@/api'

const data = ref<any>({})
const deptRows = computed(() => Object.entries(data.value.byDept || {}).map(([name, count]) => ({ name, count })))
const driverRows = computed(() => Object.entries(data.value.byDriver || {}).map(([name, count]) => ({ name, count })))

onMounted(async () => {
  const res: any = await vehicleApi.stats()
  data.value = res.data || {}
})
</script>

<style scoped>
.grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
</style>
