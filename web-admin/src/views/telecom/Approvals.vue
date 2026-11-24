<template>
  <approval-list title="通信审批" :list-api="telecomApi.approvals" :approve-api="telecomApi.approve" />
</template>

<script setup lang="ts">
import ApprovalList from '@/components/ApprovalList.vue'
import { telecomApi } from '@/api'
</script>
