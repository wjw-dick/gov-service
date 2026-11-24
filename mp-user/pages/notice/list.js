const { request } = require('../../utils/request')

Page({
  data: { list: [], keyword: '' },
  onShow() { this.load() },
  load() {
    request('/app/notices?page=1&size=50&keyword=' + encodeURIComponent(this.data.keyword)).then((data) => {
      this.setData({ list: data.records || [] })
    })
  },
  onSearch(e) {
    this.setData({ keyword: e.detail.value })
    this.load()
  },
  open(e) {
    wx.navigateTo({ url: '/pages/notice/detail?id=' + e.currentTarget.dataset.id })
  }
})
