const { request, uploadFile } = require('../../utils/request')

const titles = {
  household: '户籍服务', telecom: '通信服务', vehicle: '公务用车',
  inspection: '维修代检', feedback: '意见反馈', laundry: '洗衣服务'
}

const statusMaps = {
  household: { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' },
  telecom: { PENDING_APPROVAL: '待审批', PENDING_DISPATCH: '待派单', DISPATCHED: '已派单', PROCESSING: '处理中', COMPLETED: '已完成', EVALUATED: '已评价', REJECTED: '已驳回', CANCELLED: '已取消' },
  vehicle: { PENDING_APPROVAL: '待审批', APPROVED: '已审批', REJECTED: '已驳回', DISPATCHED: '已调度', IN_USE: '出车中', RETURNED: '已还车', CANCELLED: '已取消' },
  inspection: { PENDING_DISPATCH: '待指派', ASSIGNED: '已指派', PROCESSING: '处理中', COMPLETED: '已完成' },
  feedback: { PENDING: '待分流', ROUTED: '已分流', PROCESSING: '处理中', CLOSED: '已办结' }
}

Page({
  data: {
    type: 'household',
    title: '',
    tab: 'apply',
    householdItems: [],
    itemIndex: 0,
    telecomTypes: ['装电话', '移电话', '改电话', '撤电话'],
    telecomValues: ['INSTALL', 'MOVE', 'MODIFY', 'REMOVE'],
    telecomIndex: 0,
    categories: ['餐饮服务', '车辆服务', '维修服务', '其他建议'],
    categoryIndex: 0,
    form: {},
    images: [],
    list: [],
    laundry: []
  },
  onLoad(options) {
    const type = options.type || 'household'
    this.setData({ type, title: titles[type] || '服务' })
    wx.setNavigationBarTitle({ title: titles[type] || '服务' })
    if (type === 'laundry') {
      request('/app/laundry').then((data) => this.setData({ laundry: data || [] }))
    }
    if (type === 'household') {
      request('/app/household/items').then((data) => this.setData({ householdItems: data || [] }))
    }
    this.loadMy()
  },
  switchTab(e) { this.setData({ tab: e.currentTarget.dataset.tab }) },
  onInput(e) { this.setData({ ['form.' + e.currentTarget.dataset.field]: e.detail.value }) },
  onHouseholdItem(e) { this.setData({ itemIndex: Number(e.detail.value) }) },
  onTelecomType(e) { this.setData({ telecomIndex: Number(e.detail.value) }) },
  onCategory(e) { this.setData({ categoryIndex: Number(e.detail.value) }) },
  onDate(e) { this.setData({ 'form.startDate': e.detail.value }) },
  onTime(e) { this.setData({ 'form.startTimeClock': e.detail.value }) },
  onApplyType(e) { this.setData({ 'form.applyType': e.currentTarget.dataset.value }) },
  chooseImage() {
    wx.chooseMedia({
      count: 4, mediaType: ['image'],
      success: (res) => {
        res.tempFiles.forEach((file) => {
          uploadFile(file.tempFilePath, this.data.type, this.data.type === 'household').then((data) => {
            this.setData({ images: this.data.images.concat(data.url) })
          })
        })
      }
    })
  },
  submit() {
    const { type, form } = this.data
    const attachments = this.data.images.join(',')
    let path = ''
    let payload = {}
    if (type === 'household') {
      const item = this.data.householdItems[this.data.itemIndex]
      if (!item || !form.content) return wx.showToast({ title: '请选择事项并填写内容', icon: 'none' })
      path = '/app/household/applications'
      payload = { itemId: item.id, content: form.content, attachments }
    } else if (type === 'telecom') {
      path = '/app/telecom/applications'
      payload = {
        telecomType: this.data.telecomValues[this.data.telecomIndex],
        telecomTypeName: this.data.telecomTypes[this.data.telecomIndex],
        address: form.address, applicantPhone: form.applicantPhone, description: form.description
      }
    } else if (type === 'vehicle') {
      if (!form.startPoint || !form.endPoint) return wx.showToast({ title: '请填写起点与终点', icon: 'none' })
      path = '/app/vehicle/applications'
      payload = {
        startPoint: form.startPoint, endPoint: form.endPoint,
        startTime: (form.startDate || '') + ' ' + (form.startTimeClock || '08:00') + ':00',
        durationHours: form.durationHours || 2, passengerCount: form.passengerCount || 1,
        passengers: form.passengers, reason: form.reason
      }
    } else if (type === 'inspection') {
      if (!form.plateNo) return wx.showToast({ title: '请填写车牌号', icon: 'none' })
      path = '/app/inspection/applications'
      payload = { applyType: form.applyType || 'INSPECTION', plateNo: form.plateNo, description: form.description }
    } else if (type === 'feedback') {
      if (!form.content) return wx.showToast({ title: '请填写意见建议', icon: 'none' })
      path = '/app/feedback'
      payload = { category: this.data.categories[this.data.categoryIndex], content: form.content, attachments }
    } else {
      return
    }
    request(path, 'POST', payload).then(() => {
      wx.showToast({ title: '提交成功' })
      this.setData({ tab: 'my', form: {}, images: [] })
      this.loadMy()
    })
  },
  loadMy() {
    const { type } = this.data
    const paths = {
      household: '/app/household/applications',
      telecom: '/app/telecom/applications',
      vehicle: '/app/vehicle/applications',
      inspection: '/app/inspection/applications',
      feedback: '/app/feedback'
    }
    if (!paths[type]) return
    request(paths[type]).then((data) => {
      const map = statusMaps[type] || {}
      const list = (data || []).map((item) => ({
        id: item.id,
        no: item.applicationNo || item.workOrderNo || item.feedbackNo,
        title: item.itemName || item.title || (item.startPoint ? item.startPoint + ' → ' + item.endPoint : item.plateNo || item.category),
        statusName: map[item.status] || item.status,
        time: item.createdAt
      }))
      this.setData({ list })
    })
  }
})
