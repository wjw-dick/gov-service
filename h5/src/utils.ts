export const WORK_STATUS: Record<string, string> = {
  PENDING_APPROVAL: '待审批',
  PENDING_DISPATCH: '待派单',
  DISPATCHED: '已派单',
  PROCESSING: '处理中',
  SUSPENDED: '已挂起',
  COMPLETED: '已完成',
  EVALUATED: '已评价',
  CANCELLED: '已取消',
  REJECTED: '已驳回'
}

export const CANTEEN_STATUS: Record<string, string> = {
  RESERVED: '已预约', CANCELLED: '已取消', COMPLETED: '已完成', EVALUATED: '已评价'
}

export const HOUSEHOLD_STATUS: Record<string, string> = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }

export const INSPECTION_STATUS: Record<string, string> = {
  PENDING_DISPATCH: '待指派', ASSIGNED: '已指派', PROCESSING: '处理中', COMPLETED: '已完成'
}

export const VEHICLE_STATUS: Record<string, string> = {
  PENDING_APPROVAL: '待审批', APPROVED: '已审批', REJECTED: '已驳回', DISPATCHED: '已调度',
  IN_USE: '出车中', RETURNED: '已还车', CANCELLED: '已取消'
}

export const FEEDBACK_STATUS: Record<string, string> = { PENDING: '待分流', ROUTED: '已分流', PROCESSING: '处理中', CLOSED: '已办结' }

export function statusText(map: Record<string, string>, value?: string) {
  return value ? (map[value] || value) : '-'
}

export function statusColor(value?: string) {
  if (!value) return '#9ca3af'
  if (['COMPLETED', 'EVALUATED', 'APPROVED', 'RETURNED', 'CLOSED'].includes(value)) return '#16a34a'
  if (['PENDING_APPROVAL', 'PENDING_DISPATCH', 'PENDING', 'RESERVED', 'ASSIGNED'].includes(value)) return '#d97706'
  if (['CANCELLED', 'REJECTED', 'SUSPENDED'].includes(value)) return '#dc2626'
  return '#1d4ed8'
}
