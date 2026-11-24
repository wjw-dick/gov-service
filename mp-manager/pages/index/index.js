const { request } = require('../../utils/request')

Page({
  data: { user: {}, dashboard: {}, shortcuts: [
    { name: '审批中心', icon: '✅', url: '/pages/approval/index' },
    { name: '报修管理', icon: '🔧', url: '/pages/repair/index' },
    { name: '用车调度', icon: '🚐', url: '/pages/vehicle/index' },
    { name: '餐饮订单', icon: '🍱', url: '/pages/canteen/index' },
    { name: '代检指派', icon: '🚗', url: '/pages/inspection/index' }
  ] },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.reLaunch({ url: '/pages/login/login' })
      return
    }
    this.setData({ user: wx.getStorageSync('user') || {} })
    request('/system/dashboard').then((data) => this.setData({ dashboard: data || {} })).catch(() => {})
  },
  go(e) {
    wx.navigateTo({ url: e.currentTarget.dataset.url })
  }
})
