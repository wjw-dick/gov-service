const { request, uploadFile } = require('../../utils/request')

const statusMap = { PENDING_APPROVAL: '待审批', PENDING_DISPATCH: '待派单', DISPATCHED: '已派单', PROCESSING: '处理中', SUSPENDED: '已挂起', COMPLETED: '已完成', EVALUATED: '已评价', CANCELLED: '已取消', REJECTED: '已驳回' }

Page({
  data: {
    tab: 'apply',
    areas: ['一区', '二区', '三区'],
    areaIndex: 0,
    types: ['水电维修', '家具维修', '电脑设备'],
    typeIndex: 0,
    form: { address: '', applicantPhone: '', description: '' },
    images: [],
    list: []
  },
  onShow() { this.loadMy() },
  switchTab(e) { this.setData({ tab: e.currentTarget.dataset.tab }) },
  onInput(e) { this.setData({ ['form.' + e.currentTarget.dataset.field]: e.detail.value }) },
  onArea(e) { this.setData({ areaIndex: Number(e.detail.value) }) },
  onType(e) { this.setData({ typeIndex: Number(e.detail.value) }) },
  chooseImage() {
    wx.chooseMedia({
      count: 4,
      mediaType: ['image'],
      success: (res) => {
        res.tempFiles.forEach((file) => {
          uploadFile(file.tempFilePath, 'workorder').then((data) => {
            const images = this.data.images.concat(data.url)
            this.setData({ images })
          })
        })
      }
    })
  },
  submit() {
    const { form, areas, areaIndex, typeIndex } = this.data
    const typeValues = ['WATER_ELEC', 'FURNITURE', 'COMPUTER']
    if (!form.description) {
      wx.showToast({ title: '请填写问题描述', icon: 'none' })
      return
    }
    request('/app/repair', 'POST', {
      ...form,
      areaId: areaIndex + 1,
      areaName: areas[areaIndex],
      repairType: typeValues[typeIndex],
      images: this.data.images.join(',')
    }).then(() => {
      wx.showToast({ title: '报修已提交' })
      this.setData({ tab: 'my', form: { address: '', applicantPhone: '', description: '' }, images: [] })
      this.loadMy()
    })
  },
  loadMy() {
    request('/workorders?page=1&size=50&mine=1&businessType=REPAIR').then((data) => {
      const list = (data.records || []).map((item) => ({ ...item, statusName: statusMap[item.status] || item.status }))
      this.setData({ list })
    })
  },
  cancel(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消报修', editable: true, placeholderText: '请填写取消原因',
      success: (res) => {
        if (res.confirm) {
          request('/workorders/' + id + '/cancel', 'POST', { reason: res.content || '用户取消' }).then(() => {
            wx.showToast({ title: '已取消' })
            this.loadMy()
          })
        }
      }
    })
  },
  evaluate(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '服务评价', editable: true, placeholderText: '请输入 1-5 分及评价内容',
      success: (res) => {
        if (res.confirm) {
          request('/workorders/' + id + '/evaluate', 'POST', { score: 5, content: res.content || '' }).then(() => {
            wx.showToast({ title: '评价成功' })
            this.loadMy()
          })
        }
      }
    })
  }
})
