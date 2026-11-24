<template>
  <div class="page-card">
    <div class="page-title"><h2>维修区域 <span class="sub">办公区 / 楼栋 / 楼层三级树</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate(0)">新增区域</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" row-key="id" default-expand-all
              :tree-props="{ children: 'children' }" stripe border>
      <el-table-column prop="areaName" label="区域名称" min-width="240" />
      <el-table-column label="层级" width="110">
        <template #default="{ row }">{{ levelName(row.level) }}</template>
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
          <el-button v-if="row.level !== 'FLOOR'" text type="success" size="small" @click="openCreate(row.id)">添加下级</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑区域' : '新增区域'" width="500px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="上级区域">
          <el-tree-select v-model="form.parentId" :data="parentOptions" check-strictly :render-after-expand="false"
                          style="width: 100%" placeholder="顶级区域" />
        </el-form-item>
        <el-form-item label="区域名称" required><el-input v-model="form.areaName" /></el-form-item>
        <el-form-item label="层级">
          <el-select v-model="form.level" style="width: 100%">
            <el-option label="办公区" value="AREA" /><el-option label="楼栋" value="BUILDING" /><el-option label="楼层" value="FLOOR" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { repairApi } from '@/api'

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive<any>({})

const parentOptions = computed(() => [{ id: 0, areaName: '顶级区域', children: rows.value }])

const levels: Record<string, string> = { AREA: '办公区', BUILDING: '楼栋', FLOOR: '楼层' }
const levelName = (v: string) => levels[v] || v

async function load() {
  loading.value = true
  try {
    const res: any = await repairApi.areas()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate(parentId: number) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { parentId, areaName: '', level: parentId ? 'BUILDING' : 'AREA', sort: 1, status: 1 })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (!form.areaName) {
    ElMessage.warning('请填写区域名称')
    return
  }
  await repairApi.saveArea({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('删除后不可恢复，确认删除？', '提示', { type: 'warning' })
  await repairApi.deleteArea(row.id)
  load()
}

onMounted(load)
</script>
