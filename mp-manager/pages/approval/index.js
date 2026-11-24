const { request } = require('../../utils/request')

Page({
  data: { tab: 'HOUSEHOLD', list: [] },
  onShow() { this.load() },
  switchTab(e) {
    this.setData({ tab: e.currentTarget.dataset.tab })
    this.load()
  },
  load() {
    const paths = {
      HOUSEHOLD: '/household/approvals',
      TELECOM: '/telecom/approvals',
      VEHICLE: '/vehicle/approvals'
    }
    request(paths[this.data.tab]).then((data) => {
      const list = (data || []).map((item) => ({ ...item, summary: this.summary(item) }))
      this.setData({ list })
    })
  },
  summary(item) {
    const d = item.detail || {}
    if (item.bizType === 'HOUSEHOLD') return (d.itemName || '') + ' · ' + (d.content || '')
    if (item.bizType === 'VEHICLE') return (d.startPoint || '') + ' → ' + (d.endPoint || '') + '，' + (d.passengerCount || 0) + ' 人'
    return (d.title || '') + ' · ' + (d.address || '')
  },
  approve(e) {
    this.act(e.currentTarget.dataset.id, true)
  },
  reject(e) {
    this.act(e.currentTarget.dataset.id, false)
  },
  act(taskId, approved) {
    wx.showModal({
      title: approved ? '审批通过' : '审批驳回',
      editable: true,
      placeholderText: approved ? '审批意见（可选）' : '请填写驳回理由',
      success: (res) => {
        if (res.confirm) {
          if (!approved && !res.content) {
            wx.showToast({ title: '驳回必须填写理由', icon: 'none' })
            return
          }
          const paths = {
            HOUSEHOLD: '/household/approvals/',
            TELECOM: '/telecom/approvals/',
            VEHICLE: '/vehicle/approvals/'
          }
          request(paths[this.data.tab] + taskId, 'POST', { approved, remark: res.content || '' }).then(() => {
            wx.showToast({ title: '已处理' })
            this.load()
          })
        }
      }
    })
  }
})
