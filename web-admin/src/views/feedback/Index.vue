<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="label">反馈总数</div><div class="value">{{ summaryData.total || 0 }}</div></div>
      <div class="stat-card"><div class="label">待分流</div><div class="value red">{{ (summaryData.byStatus || {}).PENDING || 0 }}</div></div>
      <div class="stat-card"><div class="label">处理中</div><div class="value">{{ (summaryData.byStatus || {}).PROCESSING || 0 }}</div></div>
      <div class="stat-card"><div class="label">已办结</div><div class="value">{{ (summaryData.byStatus || {}).CLOSED || 0 }}</div></div>
    </div>

    <div class="page-card section-gap">
      <div class="page-title"><h2>意见反馈 <span class="sub">按类别自动匹配归口部门</span></h2>
        <el-button :icon="Download" @click="exportCsv">导出表格</el-button>
      </div>
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
          <el-option v-for="(v, k) in FEEDBACK_STATUS" :key="k" :label="v" :value="k" />
        </el-select>
        <el-select v-model="query.category" placeholder="类别" clearable style="width: 140px" @change="load">
          <el-option label="餐饮服务" value="餐饮服务" /><el-option label="车辆服务" value="车辆服务" />
          <el-option label="维修服务" value="维修服务" /><el-option label="其他建议" value="其他建议" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="编号 / 姓名 / 内容" clearable style="width: 240px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="rows" v-loading="loading" stripe border>
        <el-table-column prop="feedbackNo" label="编号" width="150" />
        <el-table-column prop="category" label="类别" width="110" />
        <el-table-column prop="userName" label="提交人" width="100" />
        <el-table-column prop="content" label="诉求内容" min-width="240" show-overflow-tooltip />
        <el-table-column prop="deptName" label="归口部门" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><status-tag :status="row.status" :map="FEEDBACK_STATUS" /></template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="165" />
        <el-table-column label="操作" width="130">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openRoute(row)">转办</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                         v-model:current-page="query.page" @current-change="load" /></div>
    </div>

    <div class="page-card section-gap">
      <div class="page-title"><h2>分流规则 <span class="sub">类别 → 归口部门</span></h2>
        <el-button :icon="Plus" @click="openRule()">新增规则</el-button>
      </div>
      <el-table :data="rules" stripe border>
        <el-table-column prop="category" label="类别" width="180" />
        <el-table-column prop="deptName" label="归口部门" width="200" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openRule(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="removeRule(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="routeDialog" title="转办意见反馈" width="520px">
      <el-form label-width="100px">
        <el-form-item label="归口部门"><el-input v-model="routeForm.deptName" /></el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="routeForm.status" style="width: 100%">
            <el-option v-for="(v, k) in FEEDBACK_STATUS" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="转办说明"><el-input v-model="routeForm.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="routeDialog = false">取消</el-button><el-button type="primary" @click="submitRoute">确认</el-button></template>
    </el-dialog>

    <el-dialog v-model="ruleDialog" :title="ruleForm.id ? '编辑规则' : '新增规则'" width="480px">
      <el-form label-width="100px">
        <el-form-item label="类别" required><el-input v-model="ruleForm.category" /></el-form-item>
        <el-form-item label="归口部门" required><el-input v-model="ruleForm.deptName" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="ruleDialog = false">取消</el-button><el-button type="primary" @click="saveRule">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Plus } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { feedbackApi } from '@/api'
import { FEEDBACK_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const rules = ref<any[]>([])
const summaryData = ref<any>({})
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, status: '', category: '', keyword: '' })
const routeDialog = ref(false)
const ruleDialog = ref(false)
const current = ref<any>(null)
const routeForm = reactive<any>({ deptName: '', status: 'PROCESSING', remark: '' })
const ruleForm = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const [r, s, ru]: any = await Promise.all([
      feedbackApi.page(query), feedbackApi.summary(), feedbackApi.rules()
    ])
    rows.value = r.data.records || []
    total.value = r.data.total || 0
    summaryData.value = s.data || {}
    rules.value = ru.data || []
  } finally {
    loading.value = false
  }
}

function openRoute(row: any) {
  current.value = row
  Object.assign(routeForm, { deptName: row.deptName || '', status: 'PROCESSING', remark: '' })
  routeDialog.value = true
}

async function submitRoute() {
  await feedbackApi.route(current.value.id, { ...routeForm })
  ElMessage.success('已转办')
  routeDialog.value = false
  load()
}

function openRule(row?: any) {
  Object.keys(ruleForm).forEach((k) => delete ruleForm[k])
  Object.assign(ruleForm, row || { category: '', deptName: '' })
  ruleDialog.value = true
}

async function saveRule() {
  await feedbackApi.saveRule({ ...ruleForm })
  ElMessage.success('保存成功')
  ruleDialog.value = false
  load()
}

async function removeRule(row: any) {
  await ElMessageBox.confirm('确认删除该分流规则？', '提示', { type: 'warning' })
  await feedbackApi.deleteRule(row.id)
  load()
}

async function exportCsv() {
  const res: any = await feedbackApi.exportCsv({ status: query.status })
  download(res.data, 'feedback.csv')
}

function download(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(load)
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
