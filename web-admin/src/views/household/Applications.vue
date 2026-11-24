<template>
  <div class="page-card">
    <div class="page-title"><h2>户籍申请记录 <span class="sub">敏感附件按权限查看</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in HOUSEHOLD_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="编号 / 姓名 / 事项" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="applicationNo" label="申请编号" width="150" />
      <el-table-column prop="itemName" label="事项" width="150" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column prop="content" label="申请内容" min-width="220" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="HOUSEHOLD_STATUS" /></template>
      </el-table-column>
      <el-table-column prop="approverName" label="审批人" width="130" />
      <el-table-column prop="approvedAt" label="审批时间" width="165" />
      <el-table-column label="操作" width="170">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="show(row)">详情</el-button>
          <el-button v-if="row.borrowFlag === 1 && row.status === 'APPROVED' && !row.returnDate" text type="success" size="small" @click="markReturn(row)">登记归还</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-drawer v-model="drawer" title="户籍申请详情" size="520px">
      <el-descriptions v-if="current" :column="1" border>
        <el-descriptions-item label="申请编号">{{ current.applicationNo }}</el-descriptions-item>
        <el-descriptions-item label="事项">{{ current.itemName }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ current.userName }}</el-descriptions-item>
        <el-descriptions-item label="申请内容">{{ current.content }}</el-descriptions-item>
        <el-descriptions-item label="审批状态">{{ HOUSEHOLD_STATUS[current.status] || current.status }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ current.approveRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="借用日期">{{ current.borrowDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="应还日期">{{ current.dueDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归还日期">{{ current.returnDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="证明材料">
          <a v-for="(url, i) in attachmentList" :key="i" :href="url" target="_blank" class="attach">材料{{ i + 1 }}</a>
          <span v-if="attachmentList.length === 0">-</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import StatusTag from '@/components/StatusTag.vue'
import { householdApi } from '@/api'
import { HOUSEHOLD_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const drawer = ref(false)
const current = ref<any>(null)
const query = reactive<any>({ page: 1, size: 10, status: '', keyword: '' })

const attachmentList = computed(() => {
  const raw = current.value?.attachments
  return raw ? String(raw).split(',').filter(Boolean) : []
})

async function load() {
  loading.value = true
  try {
    const res: any = await householdApi.applications(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function show(row: any) {
  current.value = row
  drawer.value = true
}

async function markReturn(row: any) {
  await ElMessageBox.confirm('确认该借用材料已归还？', '提示')
  await householdApi.returnApplication(row.id)
  ElMessage.success('已登记归还')
  load()
}

onMounted(load)
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
.attach { margin-right: 10px; color: #1d4ed8; }
</style>
