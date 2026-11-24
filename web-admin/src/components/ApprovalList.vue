<template>
  <div class="page-card">
    <div class="page-title"><h2>{{ title }} <span class="sub">通过 / 驳回并留痕</span></h2>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="title" label="审批事项" min-width="260" show-overflow-tooltip />
      <el-table-column prop="applicantName" label="申请人" width="120" />
      <el-table-column prop="createdAt" label="提交时间" width="165" />
      <el-table-column label="关键信息" min-width="240">
        <template #default="{ row }">
          <span class="muted">{{ summary(row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button text type="success" size="small" @click="open(row, true)">通过</el-button>
          <el-button text type="danger" size="small" @click="open(row, false)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && rows.length === 0" description="暂无待审批事项" />

    <el-dialog v-model="dialog" :title="approved ? '审批通过' : '审批驳回'" width="520px">
      <el-form label-width="80px">
        <el-form-item label="事项">{{ current?.title }}</el-form-item>
        <el-form-item label="意见">
          <el-input v-model="remark" type="textarea" :rows="3" :placeholder="approved ? '可填写审批意见' : '驳回必须填写理由'" />
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button>
        <el-button :type="approved ? 'success' : 'danger'" @click="submit">确认{{ approved ? '通过' : '驳回' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'

const props = defineProps<{ title: string; listApi: () => Promise<any>; approveApi: (taskId: number, data: any) => Promise<any> }>()

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const approved = ref(true)
const current = ref<any>(null)
const remark = ref('')

function summary(row: any) {
  const d = row.detail || {}
  if (row.bizType === 'HOUSEHOLD') {
    return `${d.itemName || ''} · ${d.content || ''}`
  }
  if (row.bizType === 'VEHICLE') {
    return `${d.startPoint || ''} → ${d.endPoint || ''}，${d.passengerCount || 0} 人，${d.startTime || ''}`
  }
  if (row.bizType === 'TELECOM') {
    return `${d.title || ''} · ${d.address || ''}`
  }
  return d.title || '-'
}

async function load() {
  loading.value = true
  try {
    const res: any = await props.listApi()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function open(row: any, pass: boolean) {
  current.value = row
  approved.value = pass
  remark.value = ''
  dialog.value = true
}

async function submit() {
  if (!approved.value && !remark.value) {
    ElMessage.warning('驳回必须填写理由')
    return
  }
  await props.approveApi(current.value.id, { approved: approved.value, remark: remark.value })
  ElMessage.success('审批完成')
  dialog.value = false
  load()
}

onMounted(load)
</script>
