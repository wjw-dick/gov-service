<template>
  <div class="notfound">
    <h1>404</h1>
    <p>页面不存在或已被移除</p>
    <el-button type="primary" @click="router.push('/dashboard')">返回工作台</el-button>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<style scoped>
.notfound { height: 100vh; display: flex; flex-direction: column; align-items: center; justify-content: center; background: #f3f6fb; }
.notfound h1 { font-size: 76px; margin: 0; color: #1d4ed8; }
.notfound p { color: #6b7280; margin: 10px 0 20px; }
</style>
