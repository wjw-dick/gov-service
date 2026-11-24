<template>
  <div class="page-card">
    <div class="page-title"><h2>餐饮日程 <span class="sub">可预订量与发布 / 撤回</span></h2>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增日程</el-button>
    </div>
    <div class="toolbar">
      <el-select v-model="query.canteenId" placeholder="食堂" clearable style="width: 160px" @change="load">
        <el-option v-for="c in canteens" :key="c.id" :label="c.canteenName" :value="c.id" />
      </el-select>
      <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="供应日期" clearable @change="load" />
      <el-button @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe border>
      <el-table-column prop="scheduleDate" label="供应日期" width="130" />
      <el-table-column label="餐次" width="90">
        <template #default="{ row }">{{ mealType(row.mealType) }}</template>
      </el-table-column>
      <el-table-column label="场景" width="120">
        <template #default="{ row }">{{ scene(row.scene) }}</template>
      </el-table-column>
      <el-table-column label="可预订 / 已订" width="150">
        <template #default="{ row }">{{ row.booked }} / {{ row.capacity }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="160" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'danger'" size="small">{{ row.status === 'PUBLISHED' ? '已发布' : '已撤回' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="210">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="row.status === 'PUBLISHED'" text type="warning" size="small" @click="revoke(row)">撤回</el-button>
          <el-button text type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑日程' : '新增日程'" width="560px" destroy-on-close>
      <el-form :model="form" label-width="110px">
        <el-form-item label="所属食堂" required>
          <el-select v-model="form.canteenId" style="width: 100%">
            <el-option v-for="c in canteens" :key="c.id" :label="c.canteenName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应日期" required>
          <el-date-picker v-model="form.scheduleDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="餐次">
          <el-select v-model="form.mealType" style="width: 100%">
            <el-option label="早餐" value="BREAKFAST" /><el-option label="午餐" value="LUNCH" /><el-option label="晚餐" value="DINNER" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约场景">
          <el-select v-model="form.scene" style="width: 100%">
            <el-option label="工作日盒饭" value="WORKDAY_BOX" />
            <el-option label="轻食" value="LIGHT_FOOD" />
            <el-option label="面包房" value="BAKERY" />
            <el-option label="公务用餐" value="OFFICIAL" />
            <el-option label="周末晚餐" value="WEEKEND_DINNER" />
          </el-select>
        </el-form-item>
        <el-form-item label="可预订量"><el-input-number v-model="form.capacity" :min="0" style="width: 100%" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="已发布" value="PUBLISHED" /><el-option label="已撤回" value="REVOKED" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { canteenApi } from '@/api'

const rows = ref<any[]>([])
const canteens = ref<any[]>([])
const loading = ref(false)
const dialog = ref(false)
const query = reactive<any>({ canteenId: null, date: '' })
const form = reactive<any>({})

const mealTypes: Record<string, string> = { BREAKFAST: '早餐', LUNCH: '午餐', DINNER: '晚餐' }
const scenes: Record<string, string> = {
  WORKDAY_BOX: '工作日盒饭', LIGHT_FOOD: '轻食', BAKERY: '面包房', OFFICIAL: '公务用餐', WEEKEND_DINNER: '周末晚餐'
}
const mealType = (v: string) => mealTypes[v] || v
const scene = (v: string) => scenes[v] || v

async function load() {
  loading.value = true
  try {
    const res: any = await canteenApi.schedules(query)
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, { canteenId: canteens.value[0]?.id, scheduleDate: new Date().toISOString().slice(0, 10),
    mealType: 'LUNCH', scene: 'WORKDAY_BOX', capacity: 100, status: 'PUBLISHED', remark: '' })
  dialog.value = true
}

function openEdit(row: any) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (!form.canteenId || !form.scheduleDate) {
    ElMessage.warning('请选择食堂与供应日期')
    return
  }
  await canteenApi.saveSchedule({ ...form })
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function revoke(row: any) {
  await ElMessageBox.confirm('撤回后停止新预约，已生成订单保留。确认撤回？', '提示', { type: 'warning' })
  await canteenApi.revokeSchedule(row.id)
  ElMessage.success('已撤回')
  load()
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除该日程？', '提示', { type: 'warning' })
  await canteenApi.deleteSchedule(row.id)
  load()
}

onMounted(async () => {
  const res: any = await canteenApi.canteens()
  canteens.value = res.data || []
  load()
})
</script>
