<template>
  <div class="page-card">
    <div class="page-title"><h2>组织节点 <span class="sub">一区 / 二区 / 三区为租户内组织节点</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate(0)">新增组织</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" row-key="id" :tree-props="{ children: 'children' }" default-expand-all stripe border>
      <el-table-column prop="orgName" label="组织名称" min-width="240" />
      <el-table-column label="类型" width="120">
        <template #default="{ row }">{{ typeName(row.orgType) }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.orgType !== 'FLOOR'" text type="success" size="small" @click="openCreate(row.id)">添加下级</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑组织' : '新增组织'" width="520px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="上级组织">
          <el-tree-select v-model="form.parentId" :data="parentOptions" check-strictly :render-after-expand="false" style="width: 100%" />
        </el-form-item>
        <el-form-item label="组织名称" required><el-input v-model="form.orgName" /></el-form-item>
        <el-form-item label="组织类型">
          <el-select v-model="form.orgType" style="width: 100%">
            <el-option label="单位" value="ORG" /><el-option label="办公区" value="AREA" />
            <el-option label="楼栋" value="BUILDING" /><el-option label="楼层" value="FLOOR" /><el-option label="部门" value="DEPT" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" style="width: 100%" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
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
const loading = ref(false)
const dialog = ref(false)
const form = reactive<any>({})
const parentOptions = ref<any[]>([])

const types: Record<string, string> = { ORG: '单位', AREA: '办公区', BUILDING: '楼栋', FLOOR: '楼层', DEPT: '部门' }
const typeName = (v: string) => types[v] || v

async function load() {
  loading.value = true
  try {
    const res: any = await systemApi.orgs()
    rows.value = res.data || []
    parentOptions.value = [{ value: 0, label: '顶级组织', children: buildOptions(rows.value) }]
  } finally {
    loading.value = false
  }
}

function buildOptions(nodes: any[]): any[] {
  return (nodes || []).map((n) => ({ value: n.id, label: n.orgName, children: buildOptions(n.children) }))
}

function openCreate(parentId: number) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { parentId, orgName: '', orgType: 'DEPT', sort: 1, status: 1 })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  await systemApi.saveOrg({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除该组织节点？', '提示', { type: 'warning' })
  await systemApi.deleteOrg(row.id)
  load()
}

onMounted(load)
</script>
