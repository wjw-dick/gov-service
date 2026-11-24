<template>
  <div class="page-card">
    <div class="page-title"><h2>平台公告 <span class="sub">按租户 / 套餐定向推送</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建公告</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="title" label="标题" min-width="240" />
      <el-table-column prop="targetType" label="推送范围" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'info'" size="small">{{ row.status === 'PUBLISHED' ? '已发布' : '草稿' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishAt" label="发布时间" width="165" />
      <el-table-column label="操作" width="230">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status !== 'PUBLISHED'" text type="success" size="small" @click="publish(row)">发布</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑公告' : '新建公告'" width="620px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="6" placeholder="支持 HTML" /></el-form-item>
        <el-form-item label="推送范围">
          <el-select v-model="form.targetType" style="width: 100%">
            <el-option label="全部租户" value="ALL" /><el-option label="按套餐" value="PLAN" /><el-option label="指定租户" value="TENANT" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标 ID"><el-input v-model="form.targetIds" placeholder="套餐 ID 或租户 ID，多个用逗号分隔" /></el-form-item>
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
    const res: any = await platformApi.announcements()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { title: '', content: '', targetType: 'ALL', targetIds: '' })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  await platformApi.saveAnnouncement({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function publish(row: any) {
  await platformApi.publishAnnouncement(row.id)
  ElMessage.success('已发布')
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除该公告？', '提示', { type: 'warning' })
  await platformApi.deleteAnnouncement(row.id)
  load()
}

onMounted(load)
</script>
