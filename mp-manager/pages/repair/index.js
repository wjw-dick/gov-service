const { request } = require('../../utils/request')

const statusMap = { PENDING_APPROVAL: '待审批', PENDING_DISPATCH: '待派单', DISPATCHED: '已派单', PROCESSING: '处理中', SUSPENDED: '已挂起', COMPLETED: '已完成', EVALUATED: '已评价', CANCELLED: '已取消', REJECTED: '已驳回' }

Page({
  data: { list: [], assignees: [] },
  onShow() {
    this.load()
    request('/system/users/options?roleCode=MAINTAINER').then((data) => this.setData({ assignees: data || [] })).catch(() => {})
  },
  load() {
    request('/repair/orders?page=1&size=50').then((data) => {
      const list = (data.records || []).map((item) => ({ ...item, statusName: statusMap[item.status] || item.status }))
      this.setData({ list })
    })
  },
  dispatch(e) {
    const id = e.currentTarget.dataset.id
    const names = this.data.assignees.map((u) => u.realName)
    if (names.length === 0) {
      wx.showToast({ title: '未配置维修人员', icon: 'none' })
      return
    }
    wx.showActionSheet({
      itemList: names,
      success: (res) => {
        const assignee = this.data.assignees[res.tapIndex]
        request('/workorders/' + id + '/dispatch', 'POST', { assigneeId: assignee.id }).then(() => {
          wx.showToast({ title: '已派单' })
          this.load()
        })
      }
    })
  },
  suspend(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '挂起工单', editable: true, placeholderText: '请填写挂起原因',
      success: (res) => {
        if (res.confirm) {
          request('/workorders/' + id + '/suspend', 'POST', { reason: res.content || '现场原因' }).then(() => {
            wx.showToast({ title: '已挂起' })
            this.load()
          })
        }
      }
    })
  },
  resume(e) {
    const id = e.currentTarget.dataset.id
    request('/workorders/' + id + '/resume', 'POST').then(() => {
      wx.showToast({ title: '已恢复' })
      this.load()
    })
  },
  complete(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '完成工单', editable: true, placeholderText: '请填写处理结果',
      success: (res) => {
        if (res.confirm) {
          request('/workorders/' + id + '/complete', 'POST', { result: res.content || '处理完成' }).then(() => {
            wx.showToast({ title: '已完单' })
            this.load()
          })
        }
      }
    })
  }
})
