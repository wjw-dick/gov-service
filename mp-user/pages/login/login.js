const { request } = require('../../utils/request')

Page({
  data: { tenantCode: 'yuanbenji', username: '', password: '', loading: false },
  onInput(e) {
    this.setData({ [e.currentTarget.dataset.field]: e.detail.value })
  },
  login() {
    if (!this.data.username || !this.data.password) {
      wx.showToast({ title: '请输入用户名和密码', icon: 'none' })
      return
    }
    this.setData({ loading: true })
    request('/auth/login', 'POST', {
      tenantCode: this.data.tenantCode,
      username: this.data.username,
      password: this.data.password
    }).then((data) => {
      wx.setStorageSync('token', data.token)
      wx.setStorageSync('user', data.user)
      getApp().globalData.token = data.token
      getApp().globalData.user = data.user
      wx.switchTab({ url: '/pages/index/index' })
    }).finally(() => this.setData({ loading: false }))
  }
})
