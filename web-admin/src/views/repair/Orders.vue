<template>
  <div class="page-card">
    <div class="page-title"><h2>维修工单 <span class="sub">统一编号 · 状态机唯一</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in WORK_ORDER_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="编号 / 标题 / 申请人" clearable style="width: 240px" @keyup.enter="load" />
      <el-checkbox v-model="query.mine" :true-value="'1'" :false-value="''" @change="load">我的申请</el-checkbox>
      <el-checkbox v-model="query.assigned" :true-value="'1'" :false-value="''" @change="load">派给我的</el-checkbox>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>
    <work-order-table :data="rows" :loading="loading" :show-type="false" @refresh="load" />
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import WorkOrderTable from '@/components/WorkOrderTable.vue'
import { repairApi } from '@/api'
import { WORK_ORDER_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, status: '', keyword: '', mine: '', assigned: '' })

async function load() {
  loading.value = true
  try {
    const res: any = await repairApi.orders(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function reset() {
  query.status = ''
  query.keyword = ''
  query.mine = ''
  query.assigned = ''
  query.page = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
