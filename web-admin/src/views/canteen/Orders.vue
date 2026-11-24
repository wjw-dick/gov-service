<template>
  <div class="page-card">
    <div class="page-title"><h2>餐饮订单 <span class="sub">按食堂权限隔离</span></h2></div>
    <div class="toolbar">
      <el-select v-model="query.canteenId" placeholder="食堂" clearable style="width: 160px" @change="load">
        <el-option v-for="c in canteens" :key="c.id" :label="c.canteenName" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in CANTEEN_ORDER_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="orderNo" label="预约编号" width="160" />
      <el-table-column prop="dishName" label="餐品" min-width="150" />
      <el-table-column prop="userName" label="预约人" width="110" />
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="amount" label="金额" width="100" />
      <el-table-column prop="scheduleDate" label="用餐日期" width="120" />
      <el-table-column label="餐次" width="90">
        <template #default="{ row }">{{ mealType(row.mealType) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><status-tag :status="row.status" :map="CANTEEN_ORDER_STATUS" /></template>
      </el-table-column>
      <el-table-column prop="createdAt" label="提交时间" width="165" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 'RESERVED'" text type="success" size="small" @click="complete(row)">标记完成</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import StatusTag from '@/components/StatusTag.vue'
import { canteenApi } from '@/api'
import { CANTEEN_ORDER_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const canteens = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive<any>({ page: 1, size: 10, canteenId: null, status: '' })
const mealTypes: Record<string, string> = { BREAKFAST: '早餐', LUNCH: '午餐', DINNER: '晚餐' }
const mealType = (v: string) => mealTypes[v] || v

async function load() {
  loading.value = true
  try {
    const res: any = await canteenApi.orders(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function complete(row: any) {
  await canteenApi.completeOrder(row.id)
  ElMessage.success('已标记完成')
  load()
}

onMounted(async () => {
  const res: any = await canteenApi.canteens()
  canteens.value = res.data || []
  load()
})
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
