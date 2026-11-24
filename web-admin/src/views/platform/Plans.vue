<template>
  <div class="page-card">
    <div class="page-title"><h2>套餐与配额 <span class="sub">席位 / 组织节点 / 存储 / 短信 / API</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增套餐</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="planName" label="套餐名称" width="140" />
      <el-table-column prop="planCode" label="编码" width="130" />
      <el-table-column prop="pricePerSeat" label="席位单价" width="110" />
      <el-table-column prop="pricePerGb" label="存储单价/GB" width="130" />
      <el-table-column prop="seatLimit" label="席位上限" width="100" />
      <el-table-column prop="orgLimit" label="组织上限" width="100" />
      <el-table-column prop="storageQuotaGb" label="存储 GB" width="100" />
      <el-table-column prop="trialDays" label="试用天数" width="100" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑套餐' : '新增套餐'" width="640px" destroy-on-close>
      <el-form :model="form" label-width="120px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="套餐名称" required><el-input v-model="form.planName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="套餐编码" required><el-input v-model="form.planCode" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="席位单价"><el-input-number v-model="form.pricePerSeat" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="存储单价/GB"><el-input-number v-model="form.pricePerGb" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="席位数"><el-input-number v-model="form.seatLimit" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="组织节点数"><el-input-number v-model="form.orgLimit" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="存储配额 GB"><el-input-number v-model="form.storageQuotaGb" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="短信额度"><el-input-number v-model="form.smsQuota" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="API 额度"><el-input-number v-model="form.apiQuota" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="试用天数"><el-input-number v-model="form.trialDays" :min="0" style="width: 100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { platformApi } from '@/api'

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await platformApi.plans()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { planName: '', planCode: '', pricePerSeat: 120, pricePerGb: 20, seatLimit: 100, orgLimit: 20, storageQuotaGb: 20, smsQuota: 10000, apiQuota: 100000, trialDays: 14, remark: '' })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  await platformApi.savePlan({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除该套餐？', '提示', { type: 'warning' })
  await platformApi.deletePlan(row.id)
  load()
}

onMounted(load)
</script>
