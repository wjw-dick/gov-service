<template>
  <div class="page-card">
    <div class="page-title"><h2>餐饮评价 <span class="sub">同一订单仅一次有效评价</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.score" placeholder="评分" clearable style="width: 130px" @change="load">
        <el-option v-for="s in [5, 4, 3, 2, 1]" :key="s" :label="s + ' 星'" :value="s" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="orderNo" label="预约编号" width="160" />
      <el-table-column prop="dishName" label="餐品" min-width="140" />
      <el-table-column prop="userName" label="评价人" width="110" />
      <el-table-column label="评分" width="150">
        <template #default="{ row }"><el-rate :model-value="row.score" disabled /></template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" min-width="220" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="评价时间" width="165" />
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { canteenApi } from '@/api'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, score: null })

async function load() {
  loading.value = true
  try {
    const res: any = await canteenApi.evaluations(query)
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
