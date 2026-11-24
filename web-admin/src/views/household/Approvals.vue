<template>
  <approval-list title="户籍审批" :list-api="householdApi.approvals" :approve-api="householdApi.approve" />
</template>

<script setup lang="ts">
import ApprovalList from '@/components/ApprovalList.vue'
import { householdApi } from '@/api'
</script>
