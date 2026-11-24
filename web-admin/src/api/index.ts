import http from './http'

export const authApi = {
  login: (payload: any) => http.post('/auth/login', payload),
  platformLogin: (payload: any) => http.post('/platform/auth/login', payload),
  logout: () => http.post('/auth/logout'),
  me: () => http.get('/auth/me'),
  menus: (endType = 'PC') => http.get('/auth/menus', { params: { endType } })
}

export const systemApi = {
  dashboard: () => http.get('/system/dashboard'),
  tenant: () => http.get('/system/tenant'),
  users: (params: any) => http.get('/system/users', { params }),
  saveUser: (data: any) => (data.id ? http.put(`/system/users/${data.id}`, data) : http.post('/system/users', data)),
  deleteUser: (id: number) => http.delete(`/system/users/${id}`),
  resetPassword: (id: number, password: string) => http.post(`/system/users/${id}/reset-password`, { password }),
  toggleUser: (id: number, status: number) => http.put(`/system/users/${id}/status`, { status }),
  roles: () => http.get('/system/roles'),
  saveRole: (data: any) => (data.id ? http.put(`/system/roles/${data.id}`, data) : http.post('/system/roles', data)),
  deleteRole: (id: number) => http.delete(`/system/roles/${id}`),
  menus: (params?: any) => http.get('/system/menus', { params }),
  saveMenu: (data: any) => (data.id ? http.put(`/system/menus/${data.id}`, data) : http.post('/system/menus', data)),
  deleteMenu: (id: number) => http.delete(`/system/menus/${id}`),
  saveMenuTree: (nodes: any[]) => http.post('/system/menus/save-tree', nodes),
  orgs: () => http.get('/system/orgs'),
  saveOrg: (data: any) => (data.id ? http.put(`/system/orgs/${data.id}`, data) : http.post('/system/orgs', data)),
  deleteOrg: (id: number) => http.delete(`/system/orgs/${id}`),
  params: () => http.get('/system/params'),
  saveParams: (data: any[]) => http.put('/system/params', data),
  config: (type: string) => http.get(`/system/config/${type}`),
  saveConfig: (type: string, configJson: string) => http.put(`/system/config/${type}`, { configJson }),
  testConfig: (driver: string) => http.post('/system/config/test', { driver }),
  audits: (params: any) => http.get('/system/audits', { params }),
  notifications: (params: any) => http.get('/system/notifications', { params }),
  readNotify: (id: number) => http.put(`/system/notifications/${id}/read`),
  dicts: (type?: string) => http.get('/system/dicts', { params: { type } }),
  userOptions: (roleCode?: string) => http.get('/system/users/options', { params: { roleCode } })
}

export const platformApi = {
  dashboard: () => http.get('/platform/dashboard'),
  tenants: (params: any) => http.get('/platform/tenants', { params }),
  tenant: (id: number) => http.get(`/platform/tenants/${id}`),
  createTenant: (data: any) => http.post('/platform/tenants', data),
  updateTenant: (id: number, data: any) => http.put(`/platform/tenants/${id}`, data),
  changeStatus: (id: number, status: string, remark?: string) => http.put(`/platform/tenants/${id}/status`, { status, remark }),
  renew: (id: number, months: number) => http.post(`/platform/tenants/${id}/renew`, { months }),
  deleteTenant: (id: number) => http.delete(`/platform/tenants/${id}`),
  plans: () => http.get('/platform/plans'),
  savePlan: (data: any) => (data.id ? http.put(`/platform/plans/${data.id}`, data) : http.post('/platform/plans', data)),
  deletePlan: (id: number) => http.delete(`/platform/plans/${id}`),
  bills: (params: any) => http.get('/platform/bills', { params }),
  generateBills: (data: any) => http.post('/platform/bills/generate', data),
  payBill: (id: number) => http.post(`/platform/bills/${id}/pay`),
  exportBills: (params: any) => http.get('/platform/bills/export', { params, responseType: 'blob' }),
  announcements: () => http.get('/platform/announcements'),
  saveAnnouncement: (data: any) => (data.id ? http.put(`/platform/announcements/${data.id}`, data) : http.post('/platform/announcements', data)),
  publishAnnouncement: (id: number) => http.post(`/platform/announcements/${id}/publish`),
  deleteAnnouncement: (id: number) => http.delete(`/platform/announcements/${id}`),
  audits: (params: any) => http.get('/platform/audits', { params }),
  accounts: () => http.get('/platform/accounts'),
  saveAccount: (data: any) => (data.id ? http.put(`/platform/accounts/${data.id}`, data) : http.post('/platform/accounts', data)),
  deleteAccount: (id: number) => http.delete(`/platform/accounts/${id}`)
}

export const noticeApi = {
  page: (params: any) => http.get('/notices', { params }),
  save: (data: any) => (data.id ? http.put(`/notices/${data.id}`, data) : http.post('/notices', data)),
  publish: (id: number) => http.post(`/notices/${id}/publish`),
  revoke: (id: number) => http.post(`/notices/${id}/revoke`),
  remove: (id: number) => http.delete(`/notices/${id}`),
  readCount: (id: number) => http.get(`/notices/${id}/read-count`)
}

export const canteenApi = {
  canteens: () => http.get('/canteens'),
  saveCanteen: (data: any) => (data.id ? http.put(`/canteens/${data.id}`, data) : http.post('/canteens', data)),
  deleteCanteen: (id: number) => http.delete(`/canteens/${id}`),
  categories: (params: any) => http.get('/dish-categories', { params }),
  saveCategory: (data: any) => (data.id ? http.put(`/dish-categories/${data.id}`, data) : http.post('/dish-categories', data)),
  deleteCategory: (id: number) => http.delete(`/dish-categories/${id}`),
  dishes: (params: any) => http.get('/dishes', { params }),
  saveDish: (data: any) => (data.id ? http.put(`/dishes/${data.id}`, data) : http.post('/dishes', data)),
  deleteDish: (id: number) => http.delete(`/dishes/${id}`),
  schedules: (params: any) => http.get('/meal-schedules', { params }),
  saveSchedule: (data: any) => (data.id ? http.put(`/meal-schedules/${data.id}`, data) : http.post('/meal-schedules', data)),
  revokeSchedule: (id: number) => http.post(`/meal-schedules/${id}/revoke`),
  deleteSchedule: (id: number) => http.delete(`/meal-schedules/${id}`),
  orders: (params: any) => http.get('/canteen/orders', { params }),
  completeOrder: (id: number) => http.post(`/canteen/orders/${id}/complete`),
  evaluations: (params: any) => http.get('/canteen/evaluations', { params })
}

export const laundryApi = {
  page: (params: any) => http.get('/laundry', { params }),
  save: (data: any) => (data.id ? http.put(`/laundry/${data.id}`, data) : http.post('/laundry', data)),
  publish: (id: number) => http.post(`/laundry/${id}/publish`),
  revoke: (id: number) => http.post(`/laundry/${id}/revoke`),
  remove: (id: number) => http.delete(`/laundry/${id}`)
}

export const householdApi = {
  items: () => http.get('/household/items'),
  saveItem: (data: any) => (data.id ? http.put(`/household/items/${data.id}`, data) : http.post('/household/items', data)),
  deleteItem: (id: number) => http.delete(`/household/items/${id}`),
  applications: (params: any) => http.get('/household/applications', { params }),
  approvals: () => http.get('/household/approvals'),
  approve: (taskId: number, data: any) => http.post(`/household/approvals/${taskId}`, data),
  stats: () => http.get('/household/stats'),
  returnApplication: (id: number) => http.post(`/household/applications/${id}/return`)
}

export const repairApi = {
  areas: () => http.get('/repair/areas'),
  saveArea: (data: any) => (data.id ? http.put(`/repair/areas/${data.id}`, data) : http.post('/repair/areas', data)),
  deleteArea: (id: number) => http.delete(`/repair/areas/${id}`),
  teams: () => http.get('/repair/teams'),
  saveTeam: (data: any) => (data.id ? http.put(`/repair/teams/${data.id}`, data) : http.post('/repair/teams', data)),
  deleteTeam: (id: number) => http.delete(`/repair/teams/${id}`),
  staff: () => http.get('/repair/staff'),
  saveStaff: (data: any) => (data.id ? http.put(`/repair/staff/${data.id}`, data) : http.post('/repair/staff', data)),
  deleteStaff: (id: number) => http.delete(`/repair/staff/${id}`),
  orders: (params: any) => http.get('/repair/orders', { params }),
  monitor: (params: any) => http.get('/repair/monitor', { params }),
  hours: () => http.get('/repair/hours'),
  supplement: (data: any) => http.post('/repair/supplement', data),
  supplements: () => http.get('/repair/supplements')
}

export const telecomApi = {
  records: (params: any) => http.get('/telecom/applications', { params }),
  approvals: () => http.get('/telecom/approvals'),
  approve: (taskId: number, data: any) => http.post(`/telecom/approvals/${taskId}`, data),
  stats: () => http.get('/telecom/stats')
}

export const vehicleApi = {
  vehicles: (params?: any) => http.get('/vehicles', { params }),
  saveVehicle: (data: any) => (data.id ? http.put(`/vehicles/${data.id}`, data) : http.post('/vehicles', data)),
  deleteVehicle: (id: number) => http.delete(`/vehicles/${id}`),
  applications: (params: any) => http.get('/vehicle/applications', { params }),
  approvals: () => http.get('/vehicle/approvals'),
  approve: (taskId: number, data: any) => http.post(`/vehicle/approvals/${taskId}`, data),
  dispatch: (data: any) => http.post('/vehicle/dispatch', data),
  plans: () => http.get('/vehicle/plans'),
  planAction: (applicationId: number, action: string) => http.post(`/vehicle/plans/${applicationId}/action`, { action }),
  stats: () => http.get('/vehicle/stats')
}

export const inspectionApi = {
  areas: () => http.get('/inspection/areas'),
  saveArea: (data: any) => (data.id ? http.put(`/inspection/areas/${data.id}`, data) : http.post('/inspection/areas', data)),
  deleteArea: (id: number) => http.delete(`/inspection/areas/${id}`),
  staff: () => http.get('/inspection/staff'),
  saveStaff: (data: any) => (data.id ? http.put(`/inspection/staff/${data.id}`, data) : http.post('/inspection/staff', data)),
  deleteStaff: (id: number) => http.delete(`/inspection/staff/${id}`),
  applications: (params: any) => http.get('/inspection/applications', { params }),
  assign: (id: number, assigneeId: number) => http.post(`/inspection/applications/${id}/assign`, { assigneeId }),
  complete: (id: number, result: string) => http.post(`/inspection/applications/${id}/complete`, { result }),
  orders: () => http.get('/inspection/orders')
}

export const feedbackApi = {
  page: (params: any) => http.get('/feedback', { params }),
  route: (id: number, data: any) => http.post(`/feedback/${id}/route`, data),
  summary: () => http.get('/feedback/summary'),
  rules: () => http.get('/feedback/rules'),
  saveRule: (data: any) => (data.id ? http.put(`/feedback/rules/${data.id}`, data) : http.post('/feedback/rules', data)),
  deleteRule: (id: number) => http.delete(`/feedback/rules/${id}`),
  exportCsv: (params: any) => http.get('/feedback/export', { params, responseType: 'blob' })
}

export const workorderApi = {
  page: (params: any) => http.get('/workorders', { params }),
  monitor: (params: any) => http.get('/workorders/monitor', { params }),
  detail: (id: number) => http.get(`/workorders/${id}`),
  dispatch: (id: number, data: any) => http.post(`/workorders/${id}/dispatch`, data),
  batchDispatch: (data: any) => http.post('/workorders/batch-dispatch', data),
  transfer: (id: number, data: any) => http.post(`/workorders/${id}/transfer`, data),
  suspend: (id: number, data: any) => http.post(`/workorders/${id}/suspend`, data),
  resume: (id: number) => http.post(`/workorders/${id}/resume`),
  complete: (id: number, data: any) => http.post(`/workorders/${id}/complete`, data),
  cancel: (id: number, data: any) => http.post(`/workorders/${id}/cancel`, data),
  evaluate: (id: number, data: any) => http.post(`/workorders/${id}/evaluate`, data),
  summary: () => http.get('/workorders/summary'),
  hours: () => http.get('/workorders/hours')
}

export const reportApi = {
  summary: () => http.get('/reports/summary'),
  exportOrders: (params: any) => http.get('/reports/workorders/export', { params, responseType: 'blob' })
}

export const fileApi = {
  upload: (form: FormData) => http.post('/files/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
