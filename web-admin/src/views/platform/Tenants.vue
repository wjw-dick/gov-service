<template>
  <div class="page-card">
    <div class="page-title"><h2>租户管理 <span class="sub">开通 / 停用 / 恢复 / 续期 / 归档</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">开通租户</el-button>
    </div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="单位编码 / 名称" clearable style="width: 240px" @keyup.enter="load" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(v, k) in TENANT_STATUS" :key="k" :label="v" :value="k" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="tenantCode" label="单位编码" width="130" />
      <el-table-column prop="tenantName" label="单位名称" min-width="160" />
      <el-table-column prop="planName" label="套餐" width="110" />
      <el-table-column label="状态" width="95">
        <template #default="{ row }"><status-tag :status="row.status" :map="TENANT_STATUS" /></template>
      </el-table-column>
      <el-table-column label="席位" width="100">
        <template #default="{ row }">{{ row.seatUsed }} / {{ row.seatLimit }}</template>
      </el-table-column>
      <el-table-column label="组织" width="100">
        <template #default="{ row }">{{ row.orgUsed }} / {{ row.orgLimit }}</template>
      </el-table-column>
      <el-table-column label="存储" width="110">
        <template #default="{ row }">{{ row.storageMb || 0 }} MB / {{ row.storageQuotaGb }} GB</template>
      </el-table-column>
      <el-table-column prop="expireAt" label="到期时间" width="165" />
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="['SUSPENDED','EXPIRED'].includes(row.status)" text type="success" size="small"
                     @click="changeStatus(row, 'ACTIVE')">恢复</el-button>
          <el-button v-else text type="warning" size="small" @click="changeStatus(row, 'SUSPENDED')">停用</el-button>
          <el-button text type="primary" size="small" @click="renew(row)">续期</el-button>
          <el-button text type="danger" size="small" @click="archive(row)">归档</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager"><el-pagination layout="total, prev, pager, next" :total="total" :page-size="query.size"
                                       v-model:current-page="query.page" @current-change="load" /></div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑租户' : '开通租户'" width="680px" destroy-on-close>
      <el-alert v-if="!form.id" type="info" :closable="false" show-icon class="section-gap"
                title="开通后自动初始化：默认角色、菜单、参数、存储目录、一区/二区/三区组织节点与主管理员账号。" />
      <el-form :model="form" label-width="110px" class="section-gap">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="单位编码" required><el-input v-model="form.tenantCode" :disabled="!!form.id" placeholder="如 yuanbenji" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="单位名称" required><el-input v-model="form.tenantName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="联系人"><el-input v-model="form.contactName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="套餐">
              <el-select v-model="form.planId" style="width: 100%">
                <el-option v-for="p in plans" :key="p.id" :label="p.planName" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12"><el-form-item label="席位上限"><el-input-number v-model="form.seatLimit" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="组织上限"><el-input-number v-model="form.orgLimit" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="存储配额 GB"><el-input-number v-model="form.storageQuotaGb" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12" v-if="!form.id"><el-form-item label="管理员账号"><el-input v-model="form.adminUsername" placeholder="admin" /></el-form-item></el-col>
          <el-col :span="12" v-if="!form.id"><el-form-item label="初始密码"><el-input v-model="form.adminPassword" placeholder="Admin@123" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'
import { platformApi } from '@/api'
import { TENANT_STATUS } from '@/utils/labels'

const rows = ref<any[]>([])
const plans = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const query = reactive<any>({ page: 1, size: 10, keyword: '', status: '' })
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await platformApi.tenants(query)
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { tenantCode: '', tenantName: '', contactName: '', contactPhone: '', planId: plans.value[0]?.id,
    seatLimit: 100, orgLimit: 20, storageQuotaGb: 20, adminUsername: 'admin', adminPassword: 'Admin@123' })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (!form.tenantCode || !form.tenantName) {
    ElMessage.warning('请填写单位编码与名称')
    return
  }
  if (form.id) {
    await platformApi.updateTenant(form.id, form)
  } else {
    await platformApi.createTenant(form)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function changeStatus(row: any, status: string) {
  if (status === 'SUSPENDED') {
    await ElMessageBox.confirm('停用后该租户将无法登录，数据保留。确认停用？', '提示', { type: 'warning' })
  }
  await platformApi.changeStatus(row.id, status)
  ElMessage.success('状态已更新')
  load()
}

async function renew(row: any) {
  const { value } = await ElMessageBox.prompt('续期月数', '租户续期', { inputValue: '12' })
  await platformApi.renew(row.id, Number(value || 12))
  ElMessage.success('续期成功')
  load()
}

async function archive(row: any) {
  await ElMessageBox.confirm('归档后租户进入到期状态，数据保留 90 天。确认归档？', '提示', { type: 'warning' })
  await platformApi.deleteTenant(row.id)
  ElMessage.success('已归档')
  load()
}

onMounted(async () => {
  const res: any = await platformApi.plans()
  plans.value = res.data || []
  load()
})
</script>

<style scoped>
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
