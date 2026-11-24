<template>
  <div class="page-card">
    <div class="page-title"><h2>角色权限 <span class="sub">菜单与按钮权限、数据权限三级</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="roleName" label="角色名称" width="150" />
      <el-table-column prop="roleCode" label="角色编码" width="170" />
      <el-table-column label="数据权限" width="110">
        <template #default="{ row }">{{ DATA_SCOPE[row.dataScope] || row.dataScope }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="说明" min-width="220" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑角色' : '新增角色'" width="720px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="角色名称" required><el-input v-model="form.roleName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="角色编码" required><el-input v-model="form.roleCode" :disabled="!!form.id" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="数据权限">
              <el-select v-model="form.dataScope" style="width: 100%">
                <el-option label="全院" value="ALL" /><el-option label="本区域" value="AREA" /><el-option label="本部门" value="DEPT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12"><el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="说明"><el-input v-model="form.remark" /></el-form-item>
        <el-form-item label="菜单权限">
          <div class="menu-tree-box">
            <el-tree ref="treeRef" :data="menuTree" show-checkbox node-key="id" :props="{ label: 'menuName', children: 'children' }"
                     :default-checked-keys="form.menuIds || []" check-strictly />
          </div>
        </el-form-item>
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
import { DATA_SCOPE } from '@/utils/labels'

const rows = ref<any[]>([])
const menuTree = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const treeRef = ref()
const form = reactive<any>({ menuIds: [] })

async function load() {
  loading.value = true
  try {
    const [r, m]: any = await Promise.all([systemApi.roles(), systemApi.menus({ endType: 'PC', tree: true })])
    rows.value = r.data || []
    menuTree.value = m.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { roleName: '', roleCode: '', dataScope: 'DEPT', status: 1, remark: '', menuIds: [] })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { ...row, menuIds: row.menuIds || [] })
  dialog.value = true
}

async function save() {
  if (!form.roleName || !form.roleCode) {
    ElMessage.warning('请填写角色名称与编码')
    return
  }
  const checked = treeRef.value?.getCheckedKeys(false) || []
  const half = treeRef.value?.getHalfCheckedKeys() || []
  await systemApi.saveRole({ ...form, menuIds: [...checked, ...half] })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除角色 ${row.roleName}？`, '提示', { type: 'warning' })
  await systemApi.deleteRole(row.id)
  load()
}

onMounted(load)
</script>

<style scoped>
.menu-tree-box { width: 100%; max-height: 320px; overflow: auto; border: 1px solid #e5e7eb; border-radius: 6px; padding: 8px; }
</style>
