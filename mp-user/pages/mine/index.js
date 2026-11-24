const { request } = require('../../utils/request')

Page({
  data: { user: {}, notifies: [] },
  onShow() {
    this.setData({ user: wx.getStorageSync('user') || {} })
    request('/system/notifications?page=1&size=20&readFlag=0').then((data) => {
      this.setData({ notifies: data.records || [] })
    }).catch(() => {})
  },
  markRead(e) {
    const id = e.currentTarget.dataset.id
    request('/system/notifications/' + id + '/read', 'PUT').then(() => {
      this.setData({ notifies: this.data.notifies.filter((n) => n.id !== id) })
    })
  },
  go(e) {
    const url = e.currentTarget.dataset.url
    wx.navigateTo({ url })
  },
  logout() {
    wx.showModal({
      title: '提示', content: '确认退出登录？',
      success: (res) => {
        if (res.confirm) {
          request('/auth/logout', 'POST').catch(() => {})
          wx.removeStorageSync('token')
          wx.removeStorageSync('user')
          wx.reLaunch({ url: '/pages/login/login' })
        }
      }
    })
  }
})
