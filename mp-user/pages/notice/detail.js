const { request } = require('../../utils/request')

Page({
  data: { notice: null },
  onLoad(options) {
    request('/app/notices/' + options.id).then((data) => {
      this.setData({ notice: data.notice })
      request('/app/notices/' + options.id + '/read', 'POST').catch(() => {})
    })
  }
})
