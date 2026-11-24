<template>
  <div class="page-card">
    <div class="page-title"><h2>通知公告 <span class="sub">定时发布 / 定时撤销 / 发布记录</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建公告</el-button>
    </div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in NOTICE_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="标题 / 编号" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="noticeNo" label="公告编号" width="160" />
      <el-table-column prop="title" label="标题" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="NOTICE_STATUS" /></template>
      </el-table-column>
      <el-table-column prop="publishAt" label="发布时间" width="165" />
      <el-table-column prop="revokeAt" label="定时撤销" width="165" />
      <el-table-column prop="createdByName" label="发布人" width="110" />
      <el-table-column label="操作" width="270" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status !== 'PUBLISHED'" text type="success" size="small" @click="publish(row)">立即发布</el-button>
          <el-button v-if="row.status === 'PUBLISHED'" text type="warning" size="small" @click="revoke(row)">撤销</el-button>
          <el-button text type="info" size="small" @click="showRead(row)">已读统计</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑公告' : '新建公告'" width="760px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题" required><el-input v-model="form.title" maxlength="200" show-word-limit /></el-form-item>
        <el-form-item label="正文"><el-input v-model="form.content" type="textarea" :rows="8" placeholder="支持 HTML 富文本" /></el-form-item>
        <el-form-item label="附件"><el-input v-model="form.attachments" placeholder="附件名称或地址" /></el-form-item>
        <el-form-item label="发布范围">
          <el-select v-model="form.scope" style="width: 100%">
            <el-option label="全院" value="ALL" />
            <el-option label="一区" value="AREA_1" />
            <el-option label="二区" value="AREA_2" />
            <el-option label="三区" value="AREA_3" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布时间">
          <el-date-picker v-model="form.publishAt" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="留空则立即发布" style="width: 100%" />
        </el-form-item>
        <el-form-item label="定时撤销">
          <el-date-picker v-model="form.revokeAt" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="可留空" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="DRAFT">保存草稿</el-radio>
            <el-radio value="PUBLISHED">立即发布</el-radio>
            <el-radio value="SCHEDULED">定时发布</el-radio>
          </el-radio-group>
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
import StatusTag from '@/components/StatusTag.vue'
import { noticeApi } from '@/api'
import { NOTICE_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await noticeApi.page(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function reset() {
  query.status = ''
  query.keyword = ''
  query.page = 1
  load()
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { title: '', content: '', scope: 'ALL', status: 'PUBLISHED', publishAt: null, revokeAt: null, attachments: '' })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (!form.title) {
    ElMessage.warning('请填写公告标题')
    return
  }
  await noticeApi.save({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function publish(row: any) {
  await noticeApi.publish(row.id)
  ElMessage.success('已发布')
  load()
}

async function revoke(row: any) {
  await ElMessageBox.confirm('撤销后申请端将不再展示，确认撤销？', '提示', { type: 'warning' })
  await noticeApi.revoke(row.id)
  ElMessage.success('已撤销')
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除该公告？', '提示', { type: 'warning' })
  await noticeApi.remove(row.id)
  load()
}

async function showRead(row: any) {
  const res: any = await noticeApi.readCount(row.id)
  ElMessage.info(`《${row.title}》已读 ${res.data} 人`)
}

onMounted(load)
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
