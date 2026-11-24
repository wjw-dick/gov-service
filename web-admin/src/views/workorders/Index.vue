<template>
  <div class="page-card">
    <div class="page-title"><h2>统一工单监管 <span class="sub">报修 / 通信 / 用车 / 代检统一编号</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.businessType" placeholder="业务类型" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in BUSINESS_TYPE" :key="k" :label="v" :value="k" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in WORK_ORDER_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-select v-model="query.source" placeholder="来源" clearable style="width: 130px" @change="load">
        <el-option v-for="(v, k) in SOURCE_TYPE" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="编号 / 标题" clearable style="width: 220px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <div class="spacer" />
      <el-button type="success" :disabled="selected.length === 0" @click="batchDialog = true">批量派单（{{ selected.length }}）</el-button>
    </div>
    <work-order-table :data="rows" :loading="loading" :selectable="true" @refresh="load" @selection="onSelect" />
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-dialog v-model="batchDialog" title="批量派单" width="520px">
      <el-form label-width="100px">
        <el-form-item label="处理人员" required>
          <el-select v-model="batchForm.assigneeId" filterable style="width: 100%">
            <el-option v-for="u in assignees" :key="u.id" :label="`${u.realName}（${u.username}）`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="batchForm.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="batchDialog = false">取消</el-button><el-button type="primary" @click="batchDispatch">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import WorkOrderTable from '@/components/WorkOrderTable.vue'
import { systemApi, workorderApi } from '@/api'
import { BUSINESS_TYPE, SOURCE_TYPE, WORK_ORDER_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const selected = ref<any[]>([])
const assignees = ref<any[]>([])
const batchDialog = ref(false)
const batchForm = reactive<any>({ assigneeId: null, remark: '' })
const query = reactive<any>({ page: 1, size: 10, businessType: '', status: '', source: '', keyword: '' })

async function load() {
  loading.value = true
  try {
    const res: any = await workorderApi.monitor(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function onSelect(rowsSelected: any[]) {
  selected.value = rowsSelected
}

async function batchDispatch() {
  if (!batchForm.assigneeId) {
    ElMessage.warning('请选择处理人员')
    return
  }
  const res: any = await workorderApi.batchDispatch({
    ids: selected.value.map((r) => r.id), assigneeId: batchForm.assigneeId, remark: batchForm.remark
  })
  ElMessage.success(`成功 ${res.data.success.length} 件，失败 ${res.data.failed.length} 件`)
  batchDialog.value = false
  load()
}

onMounted(async () => {
  const res: any = await systemApi.userOptions('MAINTAINER')
  assignees.value = res.data || []
  load()
})
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
