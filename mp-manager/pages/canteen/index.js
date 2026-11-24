const { request } = require('../../utils/request')

Page({
  data: { list: [] },
  onShow() { this.load() },
  load() {
    request('/canteen/orders?page=1&size=50&status=RESERVED').then((data) => {
      this.setData({ list: data.records || [] })
    })
  },
  complete(e) {
    const id = e.currentTarget.dataset.id
    request('/canteen/orders/' + id + '/complete', 'POST').then(() => {
      wx.showToast({ title: '已标记完成' })
      this.load()
    })
  }
})
