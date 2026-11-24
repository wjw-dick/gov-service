<template>
  <div class="page-card">
    <div class="page-title">
      <h2>{{ title }} <span class="sub" v-if="subtitle">{{ subtitle }}</span></h2>
      <div>
        <el-button v-if="canCreate" type="primary" :icon="Plus" @click="openCreate">新增</el-button>
      </div>
    </div>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索" clearable style="width: 240px" :prefix-icon="Search" />
      <div class="spacer" />
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <el-table :data="filtered" v-loading="loading" stripe border size="default">
      <el-table-column v-for="col in columns" :key="col.prop" :prop="col.prop" :label="col.label"
                       :width="col.width" :min-width="col.minWidth" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="col.prop === '__actions__'">
            <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" text type="danger" size="small" @click="removeRow(row)">删除</el-button>
          </span>
          <slot v-else-if="col.prop" :name="col.prop" :row="row">{{ display(row, col) }}</slot>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑' + title : '新增' + title" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="110px">
        <el-form-item v-for="field in fields" :key="field.prop" :label="field.label"
                      :rules="field.required ? [{ required: true, message: '请填写' + field.label, trigger: 'blur' }] : []">
          <el-input v-if="!field.type || field.type === 'input'" v-model="form[field.prop]" :placeholder="field.placeholder" />
          <el-input v-else-if="field.type === 'textarea'" v-model="form[field.prop]" type="textarea" :rows="3" />
          <el-input-number v-else-if="field.type === 'number'" v-model="form[field.prop]" :min="field.min ?? 0" :max="field.max" style="width: 100%" />
          <el-select v-else-if="field.type === 'select'" v-model="form[field.prop]" style="width: 100%" clearable>
            <el-option v-for="opt in field.options || []" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
          <el-date-picker v-else-if="field.type === 'date'" v-model="form[field.prop]" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          <el-date-picker v-else-if="field.type === 'datetime'" v-model="form[field.prop]" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
          <el-switch v-else-if="field.type === 'switch'" v-model="form[field.prop]" :active-value="1" :inactive-value="0" />
          <el-input v-else-if="field.type === 'password'" v-model="form[field.prop]" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'

interface Column { prop: string; label: string; width?: number | string; minWidth?: number | string }
interface Field { prop: string; label: string; type?: string; options?: { label: string; value: any }[]; required?: boolean; placeholder?: string; min?: number; max?: number }

const props = withDefaults(defineProps<{
  title: string
  subtitle?: string
  columns: Column[]
  fields: Field[]
  list: () => Promise<any>
  save: (data: any) => Promise<any>
  remove?: (id: number) => Promise<any>
  defaults?: Record<string, any>
  canCreate?: boolean
  canDelete?: boolean
  rowKey?: string
}>(), { canCreate: true, canDelete: true, rowKey: 'id' })

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const keyword = ref('')
const dialogVisible = ref(false)
const editing = ref(false)
const form = reactive<Record<string, any>>({})
const formRef = ref()

const filtered = computed(() => {
  if (!keyword.value) return rows.value
  const k = keyword.value.toLowerCase()
  return rows.value.filter((row) => JSON.stringify(row).toLowerCase().includes(k))
})

function display(row: any, col: Column) {
  const value = row[col.prop]
  return value === null || value === undefined || value === '' ? '-' : value
}

async function load() {
  loading.value = true
  try {
    const res: any = await props.list()
    rows.value = res.data || []
  } catch {
    rows.value = []
  } finally {
    loading.value = false
  }
}

function resetForm(row?: any) {
  Object.keys(form).forEach((key) => delete form[key])
  Object.assign(form, props.defaults || {})
  if (row) {
    Object.assign(form, row)
  }
}

function openCreate() {
  editing.value = false
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = true
  resetForm(row)
  dialogVisible.value = true
}

async function submit() {
  if (formRef.value) {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    await props.save({ ...form })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch {
    // ignore
  } finally {
    saving.value = false
  }
}

async function removeRow(row: any) {
  if (!props.remove) return
  await ElMessageBox.confirm('删除后不可恢复，确认删除？', '提示', { type: 'warning' })
  await props.remove(row[props.rowKey])
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
defineExpose({ load })
</script>
