<template>
  <div class="page-card">
    <div class="page-title"><h2>用车申请 <span class="sub">起点 / 终点 / 人数 / 跨天 / 事由</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px" @change="load">
        <el-option v-for="(v, k) in VEHICLE_APP_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="编号 / 申请人 / 目的地" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="applicationNo" label="申请编号" width="150" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column prop="deptName" label="部门" width="120" />
      <el-table-column label="行程" min-width="240">
        <template #default="{ row }">{{ row.startPoint }} → {{ row.endPoint }}</template>
      </el-table-column>
      <el-table-column prop="passengerCount" label="人数" width="70" />
      <el-table-column prop="startTime" label="用车时间" width="165" />
      <el-table-column prop="vehiclePlate" label="车辆" width="120" />
      <el-table-column prop="driverName" label="司机" width="130" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="VEHICLE_APP_STATUS" /></template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import StatusTag from '@/components/StatusTag.vue'
import { vehicleApi } from '@/api'
import { VEHICLE_APP_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, status: '', keyword: '' })

async function load() {
  loading.value = true
  try {
    const res: any = await vehicleApi.applications(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
