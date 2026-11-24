<template>
  <div class="page-card">
    <div class="page-title"><h2>维修代检申请 <span class="sub">指派服务人员并录入结果</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px" @change="load">
        <el-option v-for="(v, k) in INSPECTION_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="编号 / 车牌 / 申请人" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="applicationNo" label="申请编号" width="150" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ row.applyType === 'REPAIR' ? '维修' : '代检' }}</template>
      </el-table-column>
      <el-table-column prop="plateNo" label="车牌号" width="120" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column prop="description" label="问题描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="assigneeName" label="服务人员" width="130" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="INSPECTION_STATUS" /></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="提交时间" width="165" />
      <el-table-column label="操作" width="170">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING_DISPATCH'" text type="primary" size="small" @click="openAssign(row)">指派</el-button>
          <el-button v-if="['ASSIGNED','PROCESSING'].includes(row.status)" text type="success" size="small" @click="openComplete(row)">录入结果</el-button>
          <el-button text type="info" size="small" @click="show(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-dialog v-model="assignDialog" title="指派服务人员" width="480px">
      <el-form label-width="100px">
        <el-form-item label="服务人员" required>
          <el-select v-model="assigneeId" style="width: 100%">
            <el-option v-for="s in staff" :key="s.id" :label="`${s.userName}（${s.areaName || '未设置区域'}）`" :value="s.userId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="assignDialog = false">取消</el-button><el-button type="primary" @click="assign">确认指派</el-button></template>
    </el-dialog>

    <el-dialog v-model="completeDialog" title="录入维修情况与服务结果" width="560px">
      <el-form label-width="100px">
        <el-form-item label="服务结果" required><el-input v-model="result" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="completeDialog = false">取消</el-button><el-button type="primary" @click="complete">提交完成</el-button></template>
    </el-dialog>

    <el-drawer v-model="drawer" title="申请详情" size="480px">
      <el-descriptions v-if="current" :column="1" border>
        <el-descriptions-item label="申请编号">{{ current.applicationNo }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ current.applyType === 'REPAIR' ? '车辆维修' : '车辆代检' }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ current.plateNo }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ current.userName }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ current.description }}</el-descriptions-item>
        <el-descriptions-item label="服务人员">{{ current.assigneeName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="服务结果">{{ current.result || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ current.completedAt || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import StatusTag from '@/components/StatusTag.vue'
import { inspectionApi } from '@/api'
import { INSPECTION_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const staff = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, status: '', keyword: '' })
const assignDialog = ref(false)
const completeDialog = ref(false)
const drawer = ref(false)
const current = ref<any>(null)
const assigneeId = ref<number | null>(null)
const result = ref('')

async function load() {
  loading.value = true
  try {
    const res: any = await inspectionApi.applications(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openAssign(row: any) {
  current.value = row
  assigneeId.value = null
  assignDialog.value = true
}

function openComplete(row: any) {
  current.value = row
  result.value = ''
  completeDialog.value = true
}

function show(row: any) {
  current.value = row
  drawer.value = true
}

async function assign() {
  if (!assigneeId.value) {
    ElMessage.warning('请选择服务人员')
    return
  }
  await inspectionApi.assign(current.value.id, assigneeId.value)
  ElMessage.success('指派成功')
  assignDialog.value = false
  load()
}

async function complete() {
  if (!result.value) {
    ElMessage.warning('请填写服务结果')
    return
  }
  await inspectionApi.complete(current.value.id, result.value)
  ElMessage.success('已录入并完成')
  completeDialog.value = false
  load()
}

onMounted(async () => {
  const res: any = await inspectionApi.staff()
  staff.value = (res.data || []).filter((s: any) => s.status === 1)
  load()
})
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
