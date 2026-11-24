<template>
  <div class="page-card">
    <div class="page-title"><h2>审计日志 <span class="sub">只读 · 留存 ≥ 6 个月</span></h2></div>
    <div class="toolbar">
      <el-input v-model="query.module" placeholder="模块" clearable style="width: 160px" />
      <el-input v-model="query.username" placeholder="操作人" clearable style="width: 160px" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border size="small">
      <el-table-column prop="createdAt" label="时间" width="165" />
      <el-table-column prop="username" label="操作人" width="120" />
      <el-table-column prop="module" label="模块" width="110" />
      <el-table-column prop="action" label="动作" width="160" />
      <el-table-column prop="target" label="对象" min-width="180" show-overflow-tooltip />
      <el-table-column prop="result" label="结果" width="90" />
      <el-table-column prop="ip" label="IP" width="130" />
      <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { systemApi } from '@/api'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 15, module: '', username: '' })

async function load() {
  loading.value = true
  try {
    const res: any = await systemApi.audits(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
