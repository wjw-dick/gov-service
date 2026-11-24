<template>
  <crud-page title="代检服务区域" subtitle="服务人员按区域接单"
             :columns="columns" :fields="fields"
             :list="inspectionApi.areas" :save="inspectionApi.saveArea" :remove="inspectionApi.deleteArea"
             :defaults="{ status: 1 }" />
</template>

<script setup lang="ts">
import CrudPage from '@/components/CrudPage.vue'
import { inspectionApi } from '@/api'

const columns = [
  { prop: 'areaName', label: '区域名称', minWidth: 180 },
  { prop: 'status', label: '状态', width: 90 },
  { prop: '__actions__', label: '操作', width: 140 }
]
const fields = [
  { prop: 'areaName', label: '区域名称', required: true },
  { prop: 'status', label: '启用', type: 'switch' }
]
</script>
