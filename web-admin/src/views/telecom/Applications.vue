<template>
  <div class="page-card">
    <div class="page-title"><h2>通信申请 <span class="sub">装 / 移 / 改 / 撤统一工单</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px" @change="load">
        <el-option v-for="(v, k) in WORK_ORDER_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="编号 / 标题 / 申请人" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <work-order-table :data="rows" :loading="loading" :show-type="false" @refresh="load" />
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import WorkOrderTable from '@/components/WorkOrderTable.vue'
import { telecomApi } from '@/api'
import { WORK_ORDER_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, status: '', keyword: '' })

async function load() {
  loading.value = true
  try {
    const res: any = await telecomApi.records(query)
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
