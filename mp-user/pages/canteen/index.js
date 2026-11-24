const { request } = require('../../utils/request')

Page({
  data: {
    activeDay: 0,
    days: [],
    schedules: [],
    myOrders: [],
    showMine: false
  },
  onLoad() {
    const days = []
    for (let i = 0; i < 4; i++) {
      const date = new Date()
      date.setDate(date.getDate() + i)
      days.push({ label: i === 0 ? '今天' : i === 1 ? '明天' : (date.getMonth() + 1) + '/' + date.getDate(), value: date.toISOString().slice(0, 10) })
    }
    this.setData({ days })
    this.load()
    this.loadMine()
  },
  switchDay(e) {
    this.setData({ activeDay: Number(e.currentTarget.dataset.index) })
    this.load()
  },
  toggleMine() { this.setData({ showMine: !this.data.showMine }) },
  load() {
    const date = this.data.days[this.data.activeDay].value
    request('/app/canteen/schedules?date=' + date).then((data) => this.setData({ schedules: data || [] }))
  },
  loadMine() {
    request('/app/canteen/orders').then((data) => this.setData({ myOrders: data || [] }))
  },
  reserve(e) {
    const schedule = e.currentTarget.dataset.item
    const dish = (schedule.dishes || [])[0]
    wx.showModal({
      title: '确认预约',
      content: `${schedule.canteenName} ${schedule.scheduleDate} ${dish ? dish.dishName : ''}`,
      success: (res) => {
        if (res.confirm) {
          request('/app/canteen/reserve', 'POST', { scheduleId: schedule.id, dishId: dish ? dish.id : null, quantity: 1 }).then(() => {
            wx.showToast({ title: '预约成功' })
            this.load()
            this.loadMine()
          })
        }
      }
    })
  },
  cancelOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消预约', editable: true, placeholderText: '请填写取消原因',
      success: (res) => {
        if (res.confirm) {
          request('/app/canteen/orders/' + id + '/cancel', 'POST', { reason: res.content || '用户取消' }).then(() => {
            wx.showToast({ title: '已取消' })
            this.loadMine()
            this.load()
          })
        }
      }
    })
  }
})
