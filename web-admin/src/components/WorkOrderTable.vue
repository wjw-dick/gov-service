<template>
  <div>
    <el-table :data="data" v-loading="loading" stripe border @selection-change="onSelect">
      <el-table-column v-if="selectable" type="selection" width="45" />
      <el-table-column prop="workOrderNo" label="工单编号" width="155" />
      <el-table-column v-if="showType" label="类型" width="100">
        <template #default="{ row }">{{ BUSINESS_TYPE[row.businessType] || row.businessType }}</template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column label="状态" width="95">
        <template #default="{ row }"><status-tag :status="row.status" :map="WORK_ORDER_STATUS" /></template>
      </el-table-column>
      <el-table-column v-if="showSource" label="来源" width="90">
        <template #default="{ row }">{{ SOURCE_TYPE[row.source] || row.source }}</template>
      </el-table-column>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="areaName" label="区域" width="90" />
      <el-table-column prop="assigneeName" label="处理人" width="130" />
      <el-table-column prop="createdAt" label="创建时间" width="165" />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 'PENDING_DISPATCH'" text type="success" size="small" @click="openDispatch(row)">派单</el-button>
          <el-button v-if="['DISPATCHED','PROCESSING','SUSPENDED'].includes(row.status)" text type="primary" size="small" @click="openTransfer(row)">转单</el-button>
          <el-button v-if="['DISPATCHED','PROCESSING'].includes(row.status)" text type="warning" size="small" @click="openSuspend(row)">挂起</el-button>
          <el-button v-if="row.status === 'SUSPENDED'" text type="success" size="small" @click="resume(row)">恢复</el-button>
          <el-button v-if="['DISPATCHED','PROCESSING','SUSPENDED'].includes(row.status)" text type="success" size="small" @click="openComplete(row)">完成</el-button>
          <el-button v-if="['PENDING_APPROVAL','PENDING_DISPATCH'].includes(row.status)" text type="danger" size="small" @click="openCancel(row)">取消</el-button>
          <el-button v-if="row.status === 'COMPLETED' && row.applicantId === auth.user?.userId" text type="warning" size="small" @click="openEvaluate(row)">评价</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-drawer v-model="detailVisible" title="工单详情" size="620px">
      <template v-if="detail.order">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="工单编号">{{ detail.order.workOrderNo }}</el-descriptions-item>
          <el-descriptions-item label="业务类型">{{ BUSINESS_TYPE[detail.order.businessType] }}</el-descriptions-item>
          <el-descriptions-item label="标题" :span="2">{{ detail.order.title }}</el-descriptions-item>
          <el-descriptions-item label="状态"><status-tag :status="detail.order.status" :map="WORK_ORDER_STATUS" /></el-descriptions-item>
          <el-descriptions-item label="来源">{{ SOURCE_TYPE[detail.order.source] || detail.order.source }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ detail.order.applicantName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detail.order.applicantPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="区域">{{ detail.order.areaName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理人">{{ detail.order.assigneeName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ detail.order.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ detail.order.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理结果" :span="2">{{ detail.order.completeResult || '-' }}</el-descriptions-item>
          <el-descriptions-item label="工时">{{ detail.order.workHours ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="评价">{{ detail.order.evaluationScore ? detail.order.evaluationScore + ' 星 ' + (detail.order.evaluationContent || '') : '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">操作记录</el-divider>
        <el-timeline>
          <el-timeline-item v-for="log in detail.logs" :key="log.id" :timestamp="log.createdAt" placement="top">
            <strong>{{ log.action }}</strong>
            <span class="muted"> {{ log.fromStatus || '' }} → {{ log.toStatus || '' }}</span>
            <div class="muted">{{ log.operatorName }} {{ log.remark }}</div>
          </el-timeline-item>
        </el-timeline>
      </template>
    </el-drawer>

    <el-dialog v-model="actionVisible" :title="actionTitle" width="520px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item v-if="action === 'dispatch' || action === 'transfer'" label="处理人员" required>
          <el-select v-model="actionForm.assigneeId" style="width: 100%" filterable>
            <el-option v-for="u in assignees" :key="u.id" :label="`${u.realName}（${u.username}）`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="action === 'dispatch'" label="维修班组">
          <el-select v-model="actionForm.teamId" style="width: 100%" clearable>
            <el-option v-for="t in teams" :key="t.id" :label="t.teamName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="['suspend','cancel'].includes(action)" label="原因" required>
          <el-input v-model="actionForm.reason" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item v-if="action === 'complete'" label="处理结果" required>
          <el-input v-model="actionForm.result" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item v-if="action === 'complete'" label="工时（小时）">
          <el-input-number v-model="actionForm.workHours" :min="0" :precision="1" style="width: 100%" />
        </el-form-item>
        <el-form-item v-if="action === 'evaluate'" label="评分">
          <el-rate v-model="actionForm.score" />
        </el-form-item>
        <el-form-item v-if="action === 'evaluate'" label="评价内容">
          <el-input v-model="actionForm.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item v-if="action === 'dispatch' || action === 'transfer'" label="备注">
          <el-input v-model="actionForm.remark" />
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="actionVisible = false">取消</el-button><el-button type="primary" @click="submitAction">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import StatusTag from '@/components/StatusTag.vue'
import { useAuthStore } from '@/stores/auth'
import { workorderApi, repairApi, systemApi } from '@/api'
import { BUSINESS_TYPE, SOURCE_TYPE, WORK_ORDER_STATUS } from '@/utils/labels'

const auth = useAuthStore()

const props = withDefaults(defineProps<{
  data: any[]
  loading?: boolean
  showType?: boolean
  showSource?: boolean
  selectable?: boolean
}>(), { loading: false, showType: true, showSource: true, selectable: false })

const emit = defineEmits<{ (e: 'refresh'): void; (e: 'selection', rows: any[]): void }>()

const detailVisible = ref(false)
const detail = reactive<any>({ order: null, logs: [] })
const actionVisible = ref(false)
const action = ref('')
const actionRow = ref<any>(null)
const actionForm = reactive<any>({})
const assignees = ref<any[]>([])
const teams = ref<any[]>([])

const actionTitle = computed(() => ({
  dispatch: '派单', transfer: '转单', suspend: '挂起', complete: '完成工单', cancel: '取消工单', evaluate: '工单评价'
} as Record<string, string>)[action.value] || '操作')

async function openDetail(row: any) {
  const res: any = await workorderApi.detail(row.id)
  detail.order = res.data.order
  detail.logs = res.data.logs || []
  detailVisible.value = true
}

function openAction(name: string, row: any, preset: any = {}) {
  action.value = name
  actionRow.value = row
  Object.keys(actionForm).forEach((k) => delete actionForm[k])
  Object.assign(actionForm, { score: 5, ...preset })
  actionVisible.value = true
}

const openDispatch = (row: any) => openAction('dispatch', row)
const openTransfer = (row: any) => openAction('transfer', row)
const openSuspend = (row: any) => openAction('suspend', row)
const openComplete = (row: any) => openAction('complete', row)
const openCancel = (row: any) => openAction('cancel', row)
const openEvaluate = (row: any) => openAction('evaluate', row)

async function submitAction() {
  const id = actionRow.value?.id
  try {
    if (action.value === 'dispatch') {
      await workorderApi.dispatch(id, actionForm)
      ElMessage.success('派单成功')
    } else if (action.value === 'transfer') {
      await workorderApi.transfer(id, actionForm)
      ElMessage.success('转单成功')
    } else if (action.value === 'suspend') {
      await workorderApi.suspend(id, { reason: actionForm.reason })
      ElMessage.success('已挂起')
    } else if (action.value === 'complete') {
      await workorderApi.complete(id, { result: actionForm.result, workHours: actionForm.workHours })
      ElMessage.success('已完单')
    } else if (action.value === 'cancel') {
      await workorderApi.cancel(id, { reason: actionForm.reason })
      ElMessage.success('已取消')
    } else if (action.value === 'evaluate') {
      await workorderApi.evaluate(id, { score: actionForm.score, content: actionForm.content })
      ElMessage.success('评价成功')
    }
    actionVisible.value = false
    emit('refresh')
  } catch {
    // ignore
  }
}

async function resume(row: any) {
  await ElMessageBox.confirm('确认恢复该工单？', '提示')
  await workorderApi.resume(row.id)
  ElMessage.success('已恢复')
  emit('refresh')
}

function onSelect(rows: any[]) {
  emit('selection', rows)
}

onMounted(async () => {
  const [u, t]: any = await Promise.all([
    systemApi.userOptions('MAINTAINER'),
    repairApi.teams()
  ])
  assignees.value = u.data || []
  teams.value = t.data || []
})
</script>
