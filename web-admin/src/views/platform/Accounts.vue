<template>
  <div class="page-card">
    <div class="page-title"><h2>平台账号 <span class="sub">超管 / 运营 / 财务三平台角色</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增账号</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="username" label="账号" width="140" />
      <el-table-column prop="realName" label="姓名" width="130" />
      <el-table-column label="平台角色" width="140">
        <template #default="{ row }">{{ roleName(row.roleCode) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginAt" label="最近登录" width="165" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑账号' : '新增账号'" width="520px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="账号" required><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="平台角色">
          <el-select v-model="form.roleCode" style="width: 100%">
            <el-option label="平台超管" value="PLATFORM_SUPER" />
            <el-option label="平台运营" value="PLATFORM_OPS" />
            <el-option label="平台财务" value="PLATFORM_FINANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password placeholder="留空则不修改" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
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

const roles: Record<string, string> = { PLATFORM_SUPER: '平台超管', PLATFORM_OPS: '平台运营', PLATFORM_FINANCE: '平台财务' }
const roleName = (code: string) => roles[code] || code

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await platformApi.accounts()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { username: '', realName: '', roleCode: 'PLATFORM_OPS', password: '', status: 1 })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { ...row, password: '' })
  dialog.value = true
}

async function save() {
  await platformApi.saveAccount({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除平台账号 ${row.username}？`, '提示', { type: 'warning' })
  await platformApi.deleteAccount(row.id)
  load()
}

onMounted(load)
</script>
