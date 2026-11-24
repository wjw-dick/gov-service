<template>
  <div class="page-card">
    <div class="page-title"><h2>我的服务工单 <span class="sub">仅显示指派给本人的申请</span></h2>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="applicationNo" label="申请编号" width="150" />
      <el-table-column prop="plateNo" label="车牌号" width="120" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column prop="description" label="问题描述" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="INSPECTION_STATUS" /></template>
      </el-table-column>
      <el-table-column label="操作" width="130">
        <template #default="{ row }">
          <el-button v-if="['ASSIGNED','PROCESSING'].includes(row.status)" text type="success" size="small" @click="open(row)">录入结果</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" title="录入维修情况与服务结果" width="560px">
      <el-form label-width="100px">
        <el-form-item label="服务结果" required><el-input v-model="result" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="complete">提交完成</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { inspectionApi } from '@/api'
import { INSPECTION_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const current = ref<any>(null)
const result = ref('')

async function load() {
  loading.value = true
  try {
    const res: any = await inspectionApi.orders()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function open(row: any) {
  current.value = row
  result.value = ''
  dialog.value = true
}

async function complete() {
  await inspectionApi.complete(current.value.id, result.value)
  ElMessage.success('已完成')
  dialog.value = false
  load()
}

onMounted(load)
</script>
