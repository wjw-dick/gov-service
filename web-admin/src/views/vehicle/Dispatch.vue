<template>
  <div class="page-card">
    <div class="page-title"><h2>用车调度 <span class="sub">车辆状态锁 · 缺乘车人不得下发</span></h2></div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="applicationNo" label="申请编号" width="150" />
      <el-table-column prop="userName" label="申请人" width="100" />
      <el-table-column label="行程" min-width="240">
        <template #default="{ row }">{{ row.startPoint }} → {{ row.endPoint }}</template>
      </el-table-column>
      <el-table-column prop="passengerCount" label="人数" width="70" />
      <el-table-column prop="startTime" label="用车时间" width="165" />
      <el-table-column prop="passengers" label="乘车人" width="140" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="VEHICLE_APP_STATUS" /></template>
      </el-table-column>
      <el-table-column label="操作" width="130">
        <template #default="{ row }">
          <el-button v-if="row.status === 'APPROVED'" text type="primary" size="small" @click="openDispatch(row)">调度</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" title="车辆调度" width="560px" destroy-on-close>
      <el-descriptions :column="1" border size="small" class="section-gap">
        <el-descriptions-item label="申请">{{ current?.applicationNo }} · {{ current?.startPoint }} → {{ current?.endPoint }}</el-descriptions-item>
        <el-descriptions-item label="乘车人">{{ current?.passengers || ('共 ' + current?.passengerCount + ' 人') }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="100px" class="section-gap">
        <el-form-item label="选择车辆" required>
          <el-select v-model="form.vehicleId" style="width: 100%">
            <el-option v-for="v in vehicles" :key="v.id" :label="`${v.plateNo} · ${v.brandModel} · ${v.seats}座`" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择司机">
          <el-select v-model="form.driverId" style="width: 100%" filterable clearable>
            <el-option v-for="d in drivers" :key="d.id" :label="`${d.realName}（${d.username}）`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="调度备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="dispatch">确认调度</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import StatusTag from '@/components/StatusTag.vue'
import { systemApi, vehicleApi } from '@/api'
import { VEHICLE_APP_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const vehicles = ref<any[]>([])
const drivers = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const current = ref<any>(null)
const form = reactive<any>({ vehicleId: null, driverId: null, remark: '' })

async function load() {
  loading.value = true
  try {
    const res: any = await vehicleApi.applications({ page: 1, size: 100, status: 'APPROVED' })
    rows.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

function openDispatch(row: any) {
  current.value = row
  Object.assign(form, { vehicleId: null, driverId: null, remark: '' })
  dialog.value = true
}

async function dispatch() {
  if (!form.vehicleId) {
    ElMessage.warning('请选择车辆')
    return
  }
  await vehicleApi.dispatch({ applicationId: current.value.id, ...form })
  ElMessage.success('调度已下发')
  dialog.value = false
  load()
}

onMounted(async () => {
  const [v, d]: any = await Promise.all([vehicleApi.vehicles({ status: 'IN_STOCK' }), systemApi.userOptions('DRIVER')])
  vehicles.value = v.data || []
  drivers.value = d.data || []
  load()
})
</script>
