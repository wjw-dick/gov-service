<template>
  <div class="page-card">
    <div class="page-title"><h2>全局参数 <span class="sub">保存后即时生效</span></h2>
      <el-button type="primary" :icon="Check" @click="save">保存全部</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="paramKey" label="参数键" width="230" />
      <el-table-column label="参数值" min-width="260">
        <template #default="{ row }"><el-input v-model="row.paramValue" /></template>
      </el-table-column>
      <el-table-column prop="remark" label="说明" min-width="220" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { systemApi } from '@/api'

const rows = ref<any[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res: any = await systemApi.params()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function save() {
  await systemApi.saveParams(rows.value)
  ElMessage.success('参数已保存并生效')
  load()
}

onMounted(load)
</script>
