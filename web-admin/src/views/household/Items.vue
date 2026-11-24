<template>
  <crud-page title="户籍服务事项" subtitle="事项类型与审批角色"
             :columns="columns" :fields="fields"
             :list="householdApi.items" :save="householdApi.saveItem" :remove="householdApi.deleteItem"
             :defaults="{ needAttachment: 1, approverRole: 'APPROVER', status: 1 }" />
</template>

<script setup lang="ts">
import CrudPage from '@/components/CrudPage.vue'
import { householdApi } from '@/api'

const columns = [
  { prop: 'itemName', label: '事项名称', minWidth: 180 },
  { prop: 'needAttachment', label: '需附件', width: 100 },
  { prop: 'approverRole', label: '审批角色', width: 130 },
  { prop: 'status', label: '状态', width: 90 },
  { prop: '__actions__', label: '操作', width: 140 }
]

const fields = [
  { prop: 'itemName', label: '事项名称', required: true },
  { prop: 'needAttachment', label: '需上传证明材料', type: 'switch' },
  { prop: 'approverRole', label: '审批角色', type: 'select', options: [{ label: '审批人员', value: 'APPROVER' }, { label: '部门领导', value: 'DEPT_LEADER' }] },
  { prop: 'status', label: '启用', type: 'switch' }
]
</script>
