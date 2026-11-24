<template>
  <div class="page-card">
    <div class="page-title"><h2>多端入口 <span class="sub">小程序码 / H5 链接 / APP 内嵌地址</span></h2></div>
    <div class="entry-grid">
      <div class="entry-card">
        <div class="entry-title">申请端 · 小程序</div>
        <div class="qr-placeholder">小程序码<br />（发布后生成）</div>
        <div class="muted">AppID 配置后由平台生成并支持失效重发</div>
      </div>
      <div class="entry-card">
        <div class="entry-title">申请端 · H5</div>
        <div class="link mono">{{ h5Url }}</div>
        <el-button size="small" type="primary" @click="copy(h5Url)">复制链接</el-button>
        <div class="muted">可嵌入院内移动办公 APP WebView</div>
      </div>
      <div class="entry-card">
        <div class="entry-title">移动管理端 · 小程序</div>
        <div class="qr-placeholder">小程序码<br />（发布后生成）</div>
        <div class="muted">移动审批、派单、调度与订单处理</div>
      </div>
      <div class="entry-card">
        <div class="entry-title">PC 管理端</div>
        <div class="link mono">{{ pcUrl }}</div>
        <el-button size="small" type="primary" @click="copy(pcUrl)">复制链接</el-button>
        <div class="muted">支持国产浏览器与统一身份认证</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'

const h5Url = window.location.origin.replace(':5173', ':5175')
const pcUrl = window.location.origin

async function copy(text: string) {
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制')
  } catch {
    ElMessage.warning('请手动复制：' + text)
  }
}
</script>

<style scoped>
.entry-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.entry-card { border: 1px solid #e5e7eb; border-radius: 10px; padding: 18px; background: #fbfcfe; }
.entry-title { font-weight: 600; margin-bottom: 12px; }
.qr-placeholder { width: 150px; height: 150px; border: 1px dashed #9ca3af; display: flex; align-items: center; justify-content: center; text-align: center; color: #9ca3af; font-size: 12px; margin-bottom: 10px; border-radius: 8px; }
.link { background: #fff; border: 1px solid #e5e7eb; border-radius: 6px; padding: 8px 10px; font-size: 12px; margin-bottom: 10px; word-break: break-all; }
</style>
