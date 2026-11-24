<template>
  <div class="page-card">
    <div class="page-title"><h2>平台审计 <span class="sub">平台操作与登录留痕</span></h2></div>
    <el-table :data="rows" v-loading="loading" stripe border size="small">
      <el-table-column prop="createdAt" label="时间" width="165" />
      <el-table-column prop="username" label="操作人" width="130" />
      <el-table-column prop="action" label="动作" width="180" />
      <el-table-column prop="targetTenantId" label="目标租户" width="100" />
      <el-table-column prop="result" label="结果" width="90" />
      <el-table-column prop="detail" label="详情" min-width="220" show-overflow-tooltip />
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { platformApi } from '@/api'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 15, tenantId: null })

async function load() {
  loading.value = true
  try {
    const res: any = await platformApi.audits(query)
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
