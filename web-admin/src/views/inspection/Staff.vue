<template>
  <crud-page title="代检服务人员" subtitle="人员关联服务区域"
             :columns="columns" :fields="fields"
             :list="inspectionApi.staff" :save="inspectionApi.saveStaff" :remove="inspectionApi.deleteStaff"
             :defaults="{ status: 1 }" />
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import { inspectionApi, systemApi } from '@/api'

const areas = ref<any[]>([])
const users = ref<any[]>([])
const areaOptions = computed(() => areas.value.map((a) => ({ label: a.areaName, value: a.id })))
const userOptions = computed(() => users.value.map((u) => ({ label: `${u.realName}（${u.username}）`, value: u.id })))

const columns = [
  { prop: 'userName', label: '服务人员', minWidth: 160 },
  { prop: 'areaName', label: '服务区域', width: 140 },
  { prop: 'status', label: '状态', width: 90 },
  { prop: '__actions__', label: '操作', width: 140 }
]

const fields = computed(() => [
  { prop: 'userId', label: '选择人员', type: 'select', options: userOptions.value, required: true },
  { prop: 'userName', label: '人员姓名' },
  { prop: 'areaId', label: '服务区域', type: 'select', options: areaOptions.value },
  { prop: 'status', label: '启用', type: 'switch' }
])

onMounted(async () => {
  const [a, u]: any = await Promise.all([inspectionApi.areas(), systemApi.userOptions()])
  areas.value = a.data || []
  users.value = u.data || []
})
</script>
