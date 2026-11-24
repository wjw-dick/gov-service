<template>
  <div class="page-card">
    <div class="page-title"><h2>洗衣服务 <span class="sub">本期仅图文公示，无预约入口</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增服务内容</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="title" label="服务名称" min-width="160" />
      <el-table-column prop="category" label="类别" width="110" />
      <el-table-column prop="price" label="价格" width="110" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : (row.status === 'REVOKED' ? 'danger' : 'info')" size="small">
            {{ row.status === 'PUBLISHED' ? '已发布' : row.status === 'REVOKED' ? '已撤回' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishedAt" label="发布时间" width="165" />
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status !== 'PUBLISHED'" text type="success" size="small" @click="publish(row)">发布</el-button>
          <el-button v-if="row.status === 'PUBLISHED'" text type="warning" size="small" @click="revoke(row)">撤回</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑服务内容' : '新增服务内容'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="服务名称" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类别"><el-input v-model="form.category" placeholder="干洗 / 水洗" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="form.price" placeholder="如 15 元/件" /></el-form-item>
        <el-form-item label="图文说明"><el-input v-model="form.description" type="textarea" :rows="5" placeholder="支持 HTML" /></el-form-item>
        <el-form-item label="图片"><el-input v-model="form.images" placeholder="图片地址，多个用逗号分隔" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { laundryApi } from '@/api'

const rows = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await laundryApi.page({ page: 1, size: 100 })
    rows.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { title: '', category: '', price: '', description: '', images: '' })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  await laundryApi.save({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function publish(row: any) {
  await laundryApi.publish(row.id)
  ElMessage.success('已发布')
  load()
}

async function revoke(row: any) {
  await ElMessageBox.confirm('撤回后申请端将不再展示，确认撤回？', '提示', { type: 'warning' })
  await laundryApi.revoke(row.id)
  ElMessage.success('已撤回')
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除该服务内容？', '提示', { type: 'warning' })
  await laundryApi.remove(row.id)
  load()
}

onMounted(load)
</script>
