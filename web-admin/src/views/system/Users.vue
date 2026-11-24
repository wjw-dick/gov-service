<template>
  <div class="page-card">
    <div class="page-title"><h2>用户管理 <span class="sub">席位配额与角色权限</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="用户名 / 姓名 / 手机" clearable style="width: 240px" @keyup.enter="load" />
      <el-tree-select v-model="query.orgId" :data="orgOptions" check-strictly :render-after-expand="false"
                      placeholder="所属组织" clearable style="width: 200px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="启用" :value="1" /><el-option label="停用" :value="0" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="username" label="用户名" width="130" />
      <el-table-column prop="realName" label="姓名" width="110" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="deptName" label="部门" width="130" />
      <el-table-column label="角色" min-width="180">
        <template #default="{ row }">
          <el-tag v-for="r in row.roles" :key="r.id" size="small" class="role-tag">{{ r.roleName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginAt" label="最近登录" width="165" />
      <el-table-column label="操作" width="270" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button text type="warning" size="small" @click="resetPassword(row)">重置密码</el-button>
          <el-button text :type="row.status === 1 ? 'danger' : 'success'" size="small" @click="toggle(row)">
            {{ row.status === 1 ? '停用' : '启用' }}
          </el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑用户' : '新增用户'" width="640px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="用户名" required><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="人员类型">
              <el-select v-model="form.userType" style="width: 100%">
                <el-option label="干警" value="STAFF" /><el-option label="维修人员" value="MAINTAINER" />
                <el-option label="驾驶员" value="DRIVER" /><el-option label="食堂人员" value="WAITER" /><el-option label="管理员" value="ADMIN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属组织">
              <el-tree-select v-model="form.orgId" :data="orgOptions" check-strictly :render-after-expand="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属区域">
              <el-select v-model="form.areaId" style="width: 100%" clearable>
                <el-option label="一区" :value="2" /><el-option label="二区" :value="3" /><el-option label="三区" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="角色">
              <el-select v-model="form.roleIds" multiple style="width: 100%">
                <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="!form.id">
            <el-form-item label="初始密码"><el-input v-model="form.password" placeholder="默认 Admin@123" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { systemApi } from '@/api'

const rows = ref<any[]>([])
const roles = ref<any[]>([])
const orgOptions = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const query = reactive<any>({ page: 1, size: 10, keyword: '', orgId: null, status: null })
const form = reactive<any>({ roleIds: [] })

function buildOrgOptions(nodes: any[]): any[] {
  return (nodes || []).map((n) => ({ value: n.id, label: n.orgName, children: buildOrgOptions(n.children) }))
}

async function load() {
  loading.value = true
  try {
    const res: any = await systemApi.users(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { username: '', realName: '', phone: '', userType: 'STAFF', orgId: null, areaId: null, status: 1, roleIds: [] })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { ...row, roleIds: (row.roles || []).map((r: any) => r.id) })
  dialog.value = true
}

async function save() {
  if (!form.username) {
    ElMessage.warning('请填写用户名')
    return
  }
  await systemApi.saveUser({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function resetPassword(row: any) {
  const { value } = await ElMessageBox.prompt('输入新密码（留空则重置为 Admin@123）', '重置密码', { inputType: 'password' })
  await systemApi.resetPassword(row.id, value || 'Admin@123')
  ElMessage.success('密码已重置')
}

async function toggle(row: any) {
  await systemApi.toggleUser(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('状态已更新')
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除用户 ${row.username}？`, '提示', { type: 'warning' })
  await systemApi.deleteUser(row.id)
  load()
}

onMounted(async () => {
  const [r, o]: any = await Promise.all([systemApi.roles(), systemApi.orgs()])
  roles.value = r.data || []
  orgOptions.value = buildOrgOptions(o.data || [])
  load()
})
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
.role-tag { margin-right: 4px; }
</style>
