<template>
  <crud-page title="餐品分类" subtitle="按食堂维护分类"
             :columns="columns" :fields="fields"
             :list="canteenApi.categories" :save="canteenApi.saveCategory" :remove="canteenApi.deleteCategory"
             :defaults="{ sort: 1, status: 1 }" />
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import { canteenApi } from '@/api'

const canteens = ref<any[]>([])
const canteenOptions = computed(() => canteens.value.map((c) => ({ label: c.canteenName, value: c.id })))

const columns = [
  { prop: 'canteenId', label: '食堂ID', width: 100 },
  { prop: 'categoryName', label: '分类名称', minWidth: 160 },
  { prop: 'sort', label: '排序', width: 90 },
  { prop: 'status', label: '状态', width: 90 },
  { prop: '__actions__', label: '操作', width: 140 }
]

const fields = computed(() => [
  { prop: 'canteenId', label: '所属食堂', type: 'select', options: canteenOptions.value, required: true },
  { prop: 'categoryName', label: '分类名称', required: true },
  { prop: 'sort', label: '排序', type: 'number' },
  { prop: 'status', label: '启用', type: 'switch' }
])

onMounted(async () => {
  const res: any = await canteenApi.canteens()
  canteens.value = res.data || []
})
</script>
