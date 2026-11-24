<template>
  <approval-list title="用车审批" :list-api="vehicleApi.approvals" :approve-api="vehicleApi.approve" />
</template>

<script setup lang="ts">
import ApprovalList from '@/components/ApprovalList.vue'
import { vehicleApi } from '@/api'
</script>
