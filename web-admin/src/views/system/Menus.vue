<template>
  <div class="page-card">
    <div class="page-title"><h2>菜单可视化 <span class="sub">四端菜单同源 · 整树保存实时生效</span></h2>
      <div>
        <el-button @click="saveTree">整树保存</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreate(0)">新增菜单</el-button>
      </div>
    </div>
    <div class="toolbar">
      <el-radio-group v-model="endType" @change="load">
        <el-radio-button value="PC">PC 管理端</el-radio-button>
        <el-radio-button value="MP_MANAGER">移动管理端</el-radio-button>
        <el-radio-button value="MP_USER">申请端小程序</el-radio-button>
        <el-radio-button value="H5">申请端 H5</el-radio-button>
      </el-radio-group>
    </div>
    <el-table :data="rows" v-loading="loading" row-key="id" :tree-props="{ children: 'children' }" default-expand-all stripe border>
      <el-table-column prop="menuName" label="菜单名称" min-width="220" />
      <el-table-column prop="menuType" label="类型" width="90" />
      <el-table-column prop="path" label="路由" min-width="180" />
      <el-table-column prop="perms" label="权限标识" min-width="170" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="可见" width="80">
        <template #default="{ row }">{{ row.visible === 1 ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.menuType !== 'BUTTON'" text type="success" size="small" @click="openCreate(row.id)">添加下级</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑菜单' : '新增菜单'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="菜单名称" required><el-input v-model="form.menuName" /></el-form-item>
        <el-form-item label="菜单类型">
          <el-radio-group v-model="form.menuType">
            <el-radio value="DIR">目录</el-radio><el-radio value="MENU">菜单</el-radio><el-radio value="BUTTON">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="所属端">
          <el-select v-model="form.endType" style="width: 100%">
            <el-option label="PC 管理端" value="PC" /><el-option label="移动管理端" value="MP_MANAGER" />
            <el-option label="申请端小程序" value="MP_USER" /><el-option label="申请端 H5" value="H5" />
          </el-select>
        </el-form-item>
        <el-form-item label="路由地址"><el-input v-model="form.path" /></el-form-item>
        <el-form-item label="组件路径"><el-input v-model="form.component" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.perms" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="如 HomeFilled" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="可见"><el-switch v-model="form.visible" :active-value="1" :inactive-value="0" /></el-form-item>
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
const endType = ref('PC')
const dialog = ref(false)
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await systemApi.menus({ endType: endType.value, tree: true })
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate(parentId: number) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { parentId, menuName: '', menuType: parentId ? 'MENU' : 'DIR', endType: endType.value,
    path: '', component: '', perms: '', icon: '', sort: 1, visible: 1, status: 1 })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (!form.menuName) {
    ElMessage.warning('请填写菜单名称')
    return
  }
  await systemApi.saveMenu({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('删除后相关角色将失去该菜单权限，确认删除？', '提示', { type: 'warning' })
  await systemApi.deleteMenu(row.id)
  load()
}

async function saveTree() {
  const flatten = (nodes: any[]): any[] => nodes.flatMap((n) => [{ id: n.id, menuName: n.menuName, parentId: n.parentId, sort: n.sort, visible: n.visible }, ...flatten(n.children || [])])
  await systemApi.saveMenuTree(flatten(rows.value))
  ElMessage.success('整树已保存并即时生效')
}

onMounted(load)
</script>
