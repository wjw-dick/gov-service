<template>
  <crud-page title="餐品管理" subtitle="名称、规格、价格与供应状态"
             :columns="columns" :fields="fields"
             :list="canteenApi.dishes" :save="canteenApi.saveDish" :remove="canteenApi.deleteDish"
             :defaults="{ status: 1, price: 0 }" />
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import { canteenApi } from '@/api'

const canteens = ref<any[]>([])
const categories = ref<any[]>([])

const canteenOptions = computed(() => canteens.value.map((c) => ({ label: c.canteenName, value: c.id })))
const categoryOptions = computed(() => categories.value.map((c) => ({ label: c.categoryName, value: c.id })))

const columns = [
  { prop: 'dishName', label: '餐品名称', minWidth: 160 },
  { prop: 'spec', label: '规格', width: 90 },
  { prop: 'price', label: '价格', width: 100 },
  { prop: 'canteenId', label: '食堂ID', width: 90 },
  { prop: 'categoryId', label: '分类ID', width: 90 },
  { prop: 'status', label: '供应', width: 80 },
  { prop: '__actions__', label: '操作', width: 140 }
]

const fields = computed(() => [
  { prop: 'canteenId', label: '所属食堂', type: 'select', options: canteenOptions.value, required: true },
  { prop: 'categoryId', label: '所属分类', type: 'select', options: categoryOptions.value },
  { prop: 'dishName', label: '餐品名称', required: true },
  { prop: 'spec', label: '规格' },
  { prop: 'price', label: '价格（元）', type: 'number', min: 0 },
  { prop: 'image', label: '图片地址' },
  { prop: 'status', label: '供应中', type: 'switch' }
])

onMounted(async () => {
  const [c, k]: any = await Promise.all([canteenApi.canteens(), canteenApi.categories({})])
  canteens.value = c.data || []
  categories.value = k.data || []
})
</script>
