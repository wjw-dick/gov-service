<template>
  <div class="page-card">
    <div class="page-title"><h2>账单与计费 <span class="sub">按席位 + 存储生成</span></h2>
      <div>
        <el-button :icon="Download" @click="exportCsv">导出</el-button>
        <el-button type="primary" :icon="Plus" @click="dialog = true">生成账单</el-button>
      </div>
    </div>
    <div class="toolbar">
      <el-select v-model="query.tenantId" placeholder="租户" clearable style="width: 180px" @change="load">
        <el-option v-for="t in tenants" :key="t.id" :label="t.tenantName" :value="t.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in BILL_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="tenantId" label="租户ID" width="90" />
      <el-table-column prop="billPeriod" label="账期" width="120" />
      <el-table-column label="计费项" width="110">
        <template #default="{ row }">{{ row.itemType === 'SEAT' ? '席位' : '存储' }}</template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="90" />
      <el-table-column prop="unitPrice" label="单价" width="100" />
      <el-table-column prop="amount" label="金额" width="110" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="BILL_STATUS" /></template>
      </el-table-column>
      <el-table-column prop="paidAt" label="支付时间" width="165" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'PAID'" text type="success" size="small" @click="pay(row)">标记已付</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-dialog v-model="dialog" title="生成账单" width="480px">
      <el-form label-width="100px">
        <el-form-item label="租户" required>
          <el-select v-model="generateForm.tenantId" style="width: 100%">
            <el-option v-for="t in tenants" :key="t.id" :label="t.tenantName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="账期" required><el-input v-model="generateForm.period" placeholder="2026-11" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="generate">生成</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Plus } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { platformApi } from '@/api'
import { BILL_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const tenants = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const query = reactive<any>({ page: 1, size: 10, tenantId: null, status: '' })
const generateForm = reactive<any>({ tenantId: null, period: new Date().toISOString().slice(0, 7) })

async function load() {
  loading.value = true
  try {
    const res: any = await platformApi.bills(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function generate() {
  if (!generateForm.tenantId || !generateForm.period) {
    ElMessage.warning('请选择租户并填写账期')
    return
  }
  await platformApi.generateBills({ ...generateForm })
  ElMessage.success('账单已生成')
  dialog.value = false
  load()
}

async function pay(row: any) {
  await platformApi.payBill(row.id)
  ElMessage.success('已标记已付')
  load()
}

async function exportCsv() {
  const res: any = await platformApi.exportBills(query)
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = 'platform-bills.csv'
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(async () => {
  const res: any = await platformApi.tenants({ page: 1, size: 100 })
  tenants.value = res.data.records || []
  load()
})
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
