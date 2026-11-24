<template>
  <el-tag :type="tagType(status)" size="small" effect="light">{{ label(map, status) }}</el-tag>
</template>

<script setup lang="ts">
import { label, tagType } from '@/utils/labels'

defineProps<{ status?: string; map: Record<string, string> }>()
</script>
