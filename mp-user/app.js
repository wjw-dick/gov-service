App({
  globalData: {
    baseUrl: 'http://127.0.0.1:8080/api/v1',
    token: '',
    user: null
  },
  onLaunch() {
    this.globalData.token = wx.getStorageSync('token') || ''
    this.globalData.user = wx.getStorageSync('user') || null
  }
})
