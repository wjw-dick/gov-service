<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="label">申请总数</div><div class="value">{{ data.total || 0 }}</div></div>
      <div class="stat-card"><div class="label">待审批</div><div class="value red">{{ data.pending || 0 }}</div></div>
      <div class="stat-card"><div class="label">已通过</div><div class="value">{{ data.approved || 0 }}</div></div>
      <div class="stat-card"><div class="label">借用中</div><div class="value">{{ data.borrowed || 0 }}</div></div>
      <div class="stat-card"><div class="label">逾期未还</div><div class="value red">{{ data.overdue || 0 }}</div></div>
    </div>
    <div class="page-card section-gap">
      <div class="page-title"><h2>借还明细 <span class="sub">口径待 Q-05 确认</span></h2></div>
      <el-table :data="data.records || []" stripe border>
        <el-table-column prop="applicationNo" label="申请编号" width="150" />
        <el-table-column prop="itemName" label="事项" width="150" />
        <el-table-column prop="userName" label="借用人" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><status-tag :status="row.status" :map="HOUSEHOLD_STATUS" /></template>
        </el-table-column>
        <el-table-column prop="borrowDate" label="借用日期" width="120" />
        <el-table-column prop="dueDate" label="应还日期" width="120" />
        <el-table-column prop="returnDate" label="归还日期" width="120" />
        <el-table-column label="是否逾期" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.borrowFlag === 1 && !row.returnDate && row.dueDate && row.dueDate < today" type="danger" size="small">逾期</el-tag>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import StatusTag from '@/components/StatusTag.vue'
import { householdApi } from '@/api'
import { HOUSEHOLD_STATUS } from '@/utils/labels'

const data = ref<any>({})
const today = new Date().toISOString().slice(0, 10)

onMounted(async () => {
  const res: any = await householdApi.stats()
  data.value = res.data || {}
})
</script>
