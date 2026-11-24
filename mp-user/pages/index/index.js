const { request } = require('../../utils/request')

Page({
  data: {
    user: {},
    notices: [],
    entries: [
      { name: '通知公告', icon: '🔔', url: '/pages/notice/list', tab: true },
      { name: '餐饮预约', icon: '🍱', url: '/pages/canteen/index' },
      { name: '洗衣公示', icon: '👔', url: '/pages/service/index?type=laundry' },
      { name: '户籍服务', icon: '📄', url: '/pages/service/index?type=household' },
      { name: '报修服务', icon: '🔧', url: '/pages/repair/index' },
      { name: '通信服务', icon: '☎️', url: '/pages/service/index?type=telecom' },
      { name: '公务用车', icon: '🚐', url: '/pages/service/index?type=vehicle' },
      { name: '维修代检', icon: '🚗', url: '/pages/service/index?type=inspection' },
      { name: '意见反馈', icon: '💬', url: '/pages/service/index?type=feedback' }
    ]
  },
  onShow() {
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.reLaunch({ url: '/pages/login/login' })
      return
    }
    this.setData({ user: wx.getStorageSync('user') || {} })
    request('/app/notices?page=1&size=5').then((data) => this.setData({ notices: data.records || [] }))
  },
  openNotice(e) {
    wx.navigateTo({ url: '/pages/notice/detail?id=' + e.currentTarget.dataset.id })
  },
  go(e) {
    const { url, tab } = e.currentTarget.dataset
    if (tab) wx.switchTab({ url })
    else wx.navigateTo({ url })
  },
  callRepair() {
    wx.makePhoneCall({ phoneNumber: '010-88880119' })
  }
})
