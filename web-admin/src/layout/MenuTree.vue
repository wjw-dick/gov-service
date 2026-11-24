<template>
  <template v-for="item in items" :key="item.id || item.path">
    <el-sub-menu v-if="item.children && item.children.length" :index="'group-' + (item.path || item.id)">
      <template #title>
        <el-icon><component :is="iconOf(item.icon)" /></el-icon>
        <span>{{ item.name }}</span>
      </template>
      <menu-tree :items="item.children" />
    </el-sub-menu>
    <el-menu-item v-else-if="item.path" :index="item.path">
      <el-icon><component :is="iconOf(item.icon)" /></el-icon>
      <template #title><span>{{ item.name }}</span></template>
    </el-menu-item>
  </template>
</template>

<script setup lang="ts">
import { HomeFilled, Bell, Dish, Brush, Document, Tools, Phone, Van, Aim, ChatDotRound, TrendCharts, Setting, List, Menu as MenuIcon } from '@element-plus/icons-vue'

defineOptions({ name: 'MenuTree' })
defineProps<{ items: any[] }>()

const icons: Record<string, any> = {
  HomeFilled, Bell, Dish, Brush, Document, Tools, Phone, Van, Aim, ChatDotRound, TrendCharts, Setting, List
}

function iconOf(name?: string) {
  return (name && icons[name]) || MenuIcon
}
</script>
