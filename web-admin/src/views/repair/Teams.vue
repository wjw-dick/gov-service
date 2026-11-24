<template>
  <div>
    <el-tabs v-model="tab" class="page-card">
      <el-tab-pane label="班组管理" name="teams">
        <div class="page-title"><h2>维修班组 <span class="sub">班组关联报修中心</span></h2>
          <el-button type="primary" :icon="Plus" @click="teamDialog = true">新增班组</el-button>
        </div>
        <el-table :data="teams" stripe border>
          <el-table-column prop="teamName" label="班组名称" min-width="180" />
          <el-table-column prop="centerName" label="所属中心" width="160" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140">
            <template #default="{ row }">
              <el-button text type="primary" size="small" @click="editTeam(row)">编辑</el-button>
              <el-button text type="danger" size="small" @click="removeTeam(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="人员管理" name="staff">
        <div class="page-title"><h2>维修人员 <span class="sub">人员关联班组与区域</span></h2>
          <el-button type="primary" :icon="Plus" @click="openStaff()">新增人员</el-button>
        </div>
        <el-table :data="staffList" stripe border>
          <el-table-column prop="userName" label="姓名" width="160" />
          <el-table-column prop="teamName" label="班组" width="160" />
          <el-table-column prop="areaName" label="区域" width="140" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140">
            <template #default="{ row }">
              <el-button text type="primary" size="small" @click="openStaff(row)">编辑</el-button>
              <el-button text type="danger" size="small" @click="removeStaff(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="teamDialog" :title="teamForm.id ? '编辑班组' : '新增班组'" width="480px" destroy-on-close>
      <el-form :model="teamForm" label-width="100px">
        <el-form-item label="班组名称" required><el-input v-model="teamForm.teamName" /></el-form-item>
        <el-form-item label="所属中心"><el-input v-model="teamForm.centerName" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="teamForm.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="teamDialog = false">取消</el-button><el-button type="primary" @click="saveTeam">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="staffDialog" :title="staffForm.id ? '编辑人员' : '新增人员'" width="520px" destroy-on-close>
      <el-form :model="staffForm" label-width="100px">
        <el-form-item label="选择人员" required>
          <el-select v-model="staffForm.userId" filterable style="width: 100%" @change="onUserChange">
            <el-option v-for="u in users" :key="u.id" :label="`${u.realName}（${u.username}）`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班组">
          <el-select v-model="staffForm.teamId" style="width: 100%" clearable>
            <el-option v-for="t in teams" :key="t.id" :label="t.teamName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责区域">
          <el-tree-select v-model="staffForm.areaId" :data="areaOptions" check-strictly :render-after-expand="false" style="width: 100%" clearable />
        </el-form-item>
        <el-form-item label="启用"><el-switch v-model="staffForm.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="staffDialog = false">取消</el-button><el-button type="primary" @click="saveStaff">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { repairApi, systemApi } from '@/api'

const tab = ref('teams')
const teams = ref<any[]>([])
const staffList = ref<any[]>([])
const users = ref<any[]>([])
const areaTree = ref<any[]>([])
const teamDialog = ref(false)
const staffDialog = ref(false)
const teamForm = reactive<any>({})
const staffForm = reactive<any>({})
const areaOptions = ref<any[]>([])

async function load() {
  const [t, s, u, a]: any = await Promise.all([
    repairApi.teams(), repairApi.staff(), systemApi.userOptions(), repairApi.areas()
  ])
  teams.value = t.data || []
  staffList.value = s.data || []
  users.value = u.data || []
  areaTree.value = a.data || []
  areaOptions.value = buildOptions(areaTree.value)
}

function buildOptions(nodes: any[]): any[] {
  return (nodes || []).map((n) => ({ value: n.id, label: n.areaName, children: buildOptions(n.children) }))
}

function editTeam(row: any) {
  Object.keys(teamForm).forEach((k) => delete teamForm[k])
  Object.assign(teamForm, row)
  teamDialog.value = true
}

function openStaff(row?: any) {
  Object.keys(staffForm).forEach((k) => delete staffForm[k])
  Object.assign(staffForm, row || { status: 1 })
  staffDialog.value = true
}

function onUserChange(id: number) {
  const user = users.value.find((u) => u.id === id)
  if (user) staffForm.userName = user.realName
}

async function saveTeam() {
  await repairApi.saveTeam({ ...teamForm })
  ElMessage.success('保存成功')
  teamDialog.value = false
  if (teamForm.id) Object.keys(teamForm).forEach((k) => delete teamForm[k])
  load()
}

async function saveStaff() {
  await repairApi.saveStaff({ ...staffForm })
  ElMessage.success('保存成功')
  staffDialog.value = false
  load()
}

async function removeTeam(row: any) {
  await ElMessageBox.confirm('确认删除该班组？', '提示', { type: 'warning' })
  await repairApi.deleteTeam(row.id)
  load()
}

async function removeStaff(row: any) {
  await ElMessageBox.confirm('确认删除该人员？', '提示', { type: 'warning' })
  await repairApi.deleteStaff(row.id)
  load()
}

onMounted(load)
</script>
