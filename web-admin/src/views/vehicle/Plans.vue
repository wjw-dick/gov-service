<template>
  <div class="page-card">
    <div class="page-title"><h2>司机计划 <span class="sub">提车 / 出车 / 还车三节点回写</span></h2>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="applicationNo" label="申请编号" width="150" />
      <el-table-column prop="plateNo" label="车辆" width="120" />
      <el-table-column label="行程" min-width="220">
        <template #default="{ row }">{{ row.startPoint }} → {{ row.endPoint }}</template>
      </el-table-column>
      <el-table-column prop="userName" label="用车人" width="100" />
      <el-table-column prop="passengerCount" label="人数" width="70" />
      <el-table-column prop="planStart" label="计划开始" width="165" />
      <el-table-column label="计划状态" width="110">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 'RETURNED' ? 'success' : (row.status === 'IN_USE' ? 'primary' : 'warning')">
            {{ row.status === 'RETURNED' ? '已还车' : row.status === 'IN_USE' ? '出车中' : '已调度' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="230">
        <template #default="{ row }">
          <el-button v-if="row.status === 'DISPATCHED'" text type="primary" size="small" @click="action(row, 'PICKUP')">提车</el-button>
          <el-button v-if="row.status === 'DISPATCHED'" text type="success" size="small" @click="action(row, 'DEPART')">出车</el-button>
          <el-button v-if="row.status === 'IN_USE'" text type="warning" size="small" @click="action(row, 'RETURN')">还车</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { vehicleApi } from '@/api'

const rows = ref<any[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res: any = await vehicleApi.plans()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function action(row: any, action: string) {
  const names: Record<string, string> = { PICKUP: '提车', DEPART: '出车', RETURN: '还车' }
  await ElMessageBox.confirm(`确认${names[action]}？车辆状态将实时回写。`, '提示')
  await vehicleApi.planAction(row.applicationId, action)
  ElMessage.success(`${names[action]}成功`)
  load()
}

onMounted(load)
</script>
