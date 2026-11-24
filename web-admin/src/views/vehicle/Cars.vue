<template>
  <crud-page title="车辆台账" subtitle="在库 / 维修 / 使用三态与状态锁"
             :columns="columns" :fields="fields"
             :list="vehicleApi.vehicles" :save="vehicleApi.saveVehicle" :remove="vehicleApi.deleteVehicle"
             :defaults="{ seats: 5, status: 'IN_STOCK' }" />
</template>

<script setup lang="ts">
import CrudPage from '@/components/CrudPage.vue'
import { vehicleApi } from '@/api'

const columns = [
  { prop: 'plateNo', label: '车牌号', width: 140 },
  { prop: 'brandModel', label: '品牌型号', minWidth: 150 },
  { prop: 'seats', label: '座位数', width: 90 },
  { prop: 'status', label: '状态', width: 100 },
  { prop: 'driverName', label: '默认司机', width: 130 },
  { prop: 'location', label: '当前位置', minWidth: 130 },
  { prop: '__actions__', label: '操作', width: 140 }
]

const fields = [
  { prop: 'plateNo', label: '车牌号', required: true },
  { prop: 'brandModel', label: '品牌型号' },
  { prop: 'seats', label: '座位数', type: 'number' },
  { prop: 'status', label: '车辆状态', type: 'select', options: [{ label: '在库', value: 'IN_STOCK' }, { label: '维修', value: 'REPAIR' }, { label: '使用中', value: 'IN_USE' }] },
  { prop: 'driverName', label: '默认司机' },
  { prop: 'location', label: '当前位置' }
]
</script>
