export const WORK_ORDER_STATUS: Record<string, string> = {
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

export const BUSINESS_TYPE: Record<string, string> = {
  REPAIR: '报修',
  TELECOM: '通信',
  VEHICLE: '用车',
  INSPECTION: '维修代检'
}

export const SOURCE_TYPE: Record<string, string> = {
  APP: '申请端',
  PHONE: '电话',
  SUPPLEMENT: '补录'
}

export const NOTICE_STATUS: Record<string, string> = {
  DRAFT: '草稿',
  SCHEDULED: '待发布',
  PUBLISHED: '已发布',
  REVOKED: '已撤销'
}

export const CANTEEN_ORDER_STATUS: Record<string, string> = {
  RESERVED: '已预约',
  CANCELLED: '已取消',
  COMPLETED: '已完成',
  EVALUATED: '已评价'
}

export const VEHICLE_STATUS: Record<string, string> = {
  IN_STOCK: '在库',
  IN_USE: '使用中',
  REPAIR: '维修'
}

export const VEHICLE_APP_STATUS: Record<string, string> = {
  PENDING_APPROVAL: '待审批',
  APPROVED: '已审批',
  REJECTED: '已驳回',
  DISPATCHED: '已调度',
  IN_USE: '出车中',
  RETURNED: '已还车',
  CANCELLED: '已取消'
}

export const TENANT_STATUS: Record<string, string> = {
  TRIAL: '试用',
  ACTIVE: '正常',
  OVERDUE: '欠费',
  SUSPENDED: '停用',
  EXPIRED: '到期'
}

export const BILL_STATUS: Record<string, string> = {
  UNPAID: '待支付',
  PAID: '已支付',
  OVERDUE: '逾期'
}

export const HOUSEHOLD_STATUS: Record<string, string> = {
  PENDING: '待审批',
  APPROVED: '已通过',
  REJECTED: '已驳回'
}

export const INSPECTION_STATUS: Record<string, string> = {
  PENDING_DISPATCH: '待指派',
  ASSIGNED: '已指派',
  PROCESSING: '处理中',
  COMPLETED: '已完成'
}

export const FEEDBACK_STATUS: Record<string, string> = {
  PENDING: '待分流',
  ROUTED: '已分流',
  PROCESSING: '处理中',
  CLOSED: '已办结'
}

export const DATA_SCOPE: Record<string, string> = {
  ALL: '全院',
  AREA: '本区域',
  DEPT: '本部门'
}

export function label(map: Record<string, string>, value?: string) {
  if (!value) return '-'
  return map[value] || value
}

export function tagType(status?: string) {
  switch (status) {
    case 'COMPLETED':
    case 'EVALUATED':
    case 'PUBLISHED':
    case 'PAID':
    case 'ACTIVE':
    case 'APPROVED':
    case 'RETURNED':
    case 'CLOSED':
      return 'success'
    case 'PENDING_DISPATCH':
    case 'PENDING_APPROVAL':
    case 'PENDING':
    case 'SCHEDULED':
    case 'UNPAID':
    case 'TRIAL':
    case 'ROUTED':
      return 'warning'
    case 'SUSPENDED':
    case 'CANCELLED':
    case 'REJECTED':
    case 'REVOKED':
    case 'EXPIRED':
    case 'OVERDUE':
      return 'danger'
    case 'PROCESSING':
    case 'DISPATCHED':
    case 'ASSIGNED':
    case 'RESERVED':
    case 'IN_USE':
      return 'primary'
    default:
      return 'info'
  }
}

export function money(value: any) {
  if (value === null || value === undefined) return '-'
  return Number(value).toFixed(2)
}

export function shortDateTime(value?: string) {
  return value ? value.replace('T', ' ').slice(0, 16) : '-'
}
