const { request } = require('../../utils/request')

Page({
  data: { user: {} },
  onShow() { this.setData({ user: wx.getStorageSync('user') || {} }) },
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
