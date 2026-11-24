const { request } = require('../../utils/request')

Page({
  data: { list: [], staff: [] },
  onShow() {
    this.load()
    request('/inspection/staff').then((data) => this.setData({ staff: data || [] })).catch(() => {})
  },
  load() {
    request('/inspection/applications?page=1&size=50').then((data) => {
      this.setData({ list: data.records || [] })
    })
  },
  assign(e) {
    const id = e.currentTarget.dataset.id
    if (this.data.staff.length === 0) {
      wx.showToast({ title: '未配置服务人员', icon: 'none' })
      return
    }
    wx.showActionSheet({
      itemList: this.data.staff.map((s) => s.userName + (s.areaName ? '（' + s.areaName + '）' : '')),
      success: (res) => {
        const staff = this.data.staff[res.tapIndex]
        request('/inspection/applications/' + id + '/assign', 'POST', { assigneeId: staff.userId }).then(() => {
          wx.showToast({ title: '指派成功' })
          this.load()
        })
      }
    })
  },
  complete(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '录入服务结果', editable: true, placeholderText: '维修情况与服务结果',
      success: (res) => {
        if (res.confirm) {
          request('/inspection/applications/' + id + '/complete', 'POST', { result: res.content || '已完成' }).then(() => {
            wx.showToast({ title: '已完成' })
            this.load()
          })
        }
      }
    })
  }
})
