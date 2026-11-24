<template>
  <crud-page title="食堂管理" subtitle="食堂档案与管理人员"
             :columns="columns" :fields="fields"
             :list="canteenApi.canteens" :save="canteenApi.saveCanteen" :remove="canteenApi.deleteCanteen"
             :defaults="{ scope: 'SELF', status: 1 }" />
</template>

<script setup lang="ts">
import CrudPage from '@/components/CrudPage.vue'
import { canteenApi } from '@/api'

const columns = [
  { prop: 'canteenName', label: '食堂名称', minWidth: 160 },
  { prop: 'managerName', label: '管理员', width: 150 },
  { prop: 'scope', label: '管理范围', width: 110 },
  { prop: 'status', label: '状态', width: 90 },
  { prop: '__actions__', label: '操作', width: 140 }
]

const fields = [
  { prop: 'canteenName', label: '食堂名称', required: true },
  { prop: 'managerName', label: '管理员' },
  { prop: 'scope', label: '管理范围', type: 'select', options: [{ label: '本食堂', value: 'SELF' }, { label: '全部食堂', value: 'ALL' }] },
  { prop: 'status', label: '启用', type: 'switch' }
]
</script>
