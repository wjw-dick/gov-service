import http from './api'

export const authApi = {
  login: (payload: any) => http.post('/auth/login', payload),
  me: () => http.get('/auth/me'),
  logout: () => http.post('/auth/logout'),
  notices: (params: any) => http.get('/app/notices', { params }),
  notice: (id: number) => http.get(`/app/notices/${id}`),
  markRead: (id: number) => http.post(`/app/notices/${id}/read`)
}

export const repairApi = {
  apply: (data: any) => http.post('/app/repair', data),
  my: () => http.get('/workorders', { params: { page: 1, size: 100, mine: '1', businessType: 'REPAIR' } }),
  cancel: (id: number, reason: string) => http.post(`/workorders/${id}/cancel`, { reason }),
  evaluate: (id: number, data: any) => http.post(`/workorders/${id}/evaluate`, data),
  detail: (id: number) => http.get(`/workorders/${id}`)
}

export const canteenApi = {
  schedules: (params: any) => http.get('/app/canteen/schedules', { params }),
  reserve: (data: any) => http.post('/app/canteen/reserve', data),
  myOrders: () => http.get('/app/canteen/orders'),
  cancel: (id: number, reason: string) => http.post(`/app/canteen/orders/${id}/cancel`, { reason }),
  evaluate: (id: number, data: any) => http.post(`/app/canteen/orders/${id}/evaluate`, data)
}

export const householdApi = {
  items: () => http.get('/app/household/items'),
  apply: (data: any) => http.post('/app/household/applications', data),
  my: () => http.get('/app/household/applications')
}

export const telecomApi = {
  apply: (data: any) => http.post('/app/telecom/applications', data),
  my: () => http.get('/app/telecom/applications'),
  evaluate: (workOrderId: number, data: any) => http.post(`/workorders/${workOrderId}/evaluate`, data)
}

export const vehicleApi = {
  apply: (data: any) => http.post('/app/vehicle/applications', data),
  my: () => http.get('/app/vehicle/applications'),
  evaluate: (workOrderId: number, data: any) => http.post(`/workorders/${workOrderId}/evaluate`, data)
}

export const inspectionApi = {
  apply: (data: any) => http.post('/app/inspection/applications', data),
  my: () => http.get('/app/inspection/applications'),
  evaluate: (workOrderId: number, data: any) => http.post(`/workorders/${workOrderId}/evaluate`, data)
}

export const laundryApi = {
  list: () => http.get('/app/laundry')
}

export const feedbackApi = {
  apply: (data: any) => http.post('/app/feedback', data),
  my: () => http.get('/app/feedback')
}

export const systemApi = {
  notifications: (params: any) => http.get('/system/notifications', { params }),
  readNotify: (id: number) => http.put(`/system/notifications/${id}/read`),
  dicts: (type: string) => http.get('/system/dicts', { params: { type } })
}

export const fileApi = {
  upload: (form: FormData) => http.post('/files/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
