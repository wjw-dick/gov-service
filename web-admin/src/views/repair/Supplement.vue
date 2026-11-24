<template>
  <div class="page-card">
    <div class="page-title"><h2>补录管理 <span class="sub">电话 / 现场补录纳入统一监管</span></h2>
      <el-button type="primary" :icon="Plus" @click="dialog = true">新增补录</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="workOrderNo" label="工单编号" width="155" />
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column label="来源" width="90">
        <template #default="{ row }">{{ SOURCE_TYPE[row.source] || row.source }}</template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="{ row }"><status-tag :status="row.status" :map="WORK_ORDER_STATUS" /></template>
      </el-table-column>
      <el-table-column prop="applicantName" label="报修人" width="110" />
      <el-table-column prop="createdAt" label="补录时间" width="165" />
    </el-table>
    <el-empty v-if="!loading && rows.length === 0" description="暂无补录记录" />

    <el-dialog v-model="dialog" title="电话 / 现场补录" width="620px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="来源">
          <el-radio-group v-model="form.source">
            <el-radio value="PHONE">电话报修</el-radio>
            <el-radio value="SUPPLEMENT">现场补录</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="报修人"><el-input v-model="form.applicantName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.applicantPhone" /></el-form-item>
        <el-form-item label="办公区">
          <el-tree-select v-model="form.areaId" :data="areaOptions" check-strictly :render-after-expand="false" style="width: 100%" @change="onAreaChange" />
        </el-form-item>
        <el-form-item label="报修类型">
          <el-select v-model="form.repairType" style="width: 100%">
            <el-option label="水电维修" value="WATER_ELEC" /><el-option label="家具维修" value="FURNITURE" /><el-option label="电脑设备" value="COMPUTER" />
          </el-select>
        </el-form-item>
        <el-form-item label="报修内容" required><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">提交补录</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { repairApi } from '@/api'
import { SOURCE_TYPE, WORK_ORDER_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const areaOptions = ref<any[]>([])
const form = reactive<any>({ source: 'PHONE', repairType: 'WATER_ELEC', areaId: null, applicantName: '', applicantPhone: '', description: '', address: '' })

function buildOptions(nodes: any[]): any[] {
  return (nodes || []).map((n) => ({ value: n.id, label: n.areaName, children: buildOptions(n.children) }))
}

function onAreaChange(id: number) {
  const find = (nodes: any[]): any => {
    for (const n of nodes) {
      if (n.id === id) return n
      const child = find(n.children || [])
      if (child) return child
    }
    return null
  }
  const area = find(areaOptions.value)
  if (area) form.areaName = area.label
}

async function load() {
  loading.value = true
  try {
    const res: any = await repairApi.supplements()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function save() {
  if (!form.description) {
    ElMessage.warning('请填写报修内容')
    return
  }
  await repairApi.supplement({ ...form })
  ElMessage.success('补录成功，已进入统一监管')
  dialog.value = false
  Object.assign(form, { source: 'PHONE', repairType: 'WATER_ELEC', areaId: null, applicantName: '', applicantPhone: '', description: '', address: '' })
  load()
}

onMounted(async () => {
  const res: any = await repairApi.areas()
  areaOptions.value = buildOptions(res.data || [])
  load()
})
</script>
