const { request } = require('../../utils/request')

Page({
  data: { tab: 'dispatch', applications: [], plans: [], vehicles: [], drivers: [] },
  onShow() {
    this.load()
    request('/vehicles?status=IN_STOCK').then((data) => this.setData({ vehicles: data || [] })).catch(() => {})
    request('/system/users/options?roleCode=DRIVER').then((data) => this.setData({ drivers: data || [] })).catch(() => {})
  },
  switchTab(e) {
    this.setData({ tab: e.currentTarget.dataset.tab })
  },
  load() {
    request('/vehicle/applications?page=1&size=50&status=APPROVED').then((data) => {
      this.setData({ applications: data.records || [] })
    })
    request('/vehicle/plans').then((data) => this.setData({ plans: data || [] }))
  },
  dispatch(e) {
    const applicationId = e.currentTarget.dataset.id
    if (this.data.vehicles.length === 0) {
      wx.showToast({ title: '暂无在库车辆', icon: 'none' })
      return
    }
    wx.showActionSheet({
      itemList: this.data.vehicles.map((v) => v.plateNo + ' · ' + v.brandModel),
      success: (res) => {
        const vehicle = this.data.vehicles[res.tapIndex]
        const drivers = this.data.drivers
        if (drivers.length === 0) {
          this.doDispatch(applicationId, vehicle.id, null)
          return
        }
        wx.showActionSheet({
          itemList: drivers.map((d) => d.realName),
          success: (r2) => this.doDispatch(applicationId, vehicle.id, drivers[r2.tapIndex].id),
          fail: () => this.doDispatch(applicationId, vehicle.id, null)
        })
      }
    })
  },
  doDispatch(applicationId, vehicleId, driverId) {
    request('/vehicle/dispatch', 'POST', { applicationId, vehicleId, driverId }).then(() => {
      wx.showToast({ title: '调度已下发' })
      this.load()
    })
  },
  act(e) {
    const { id, action } = e.currentTarget.dataset
    const names = { PICKUP: '提车', DEPART: '出车', RETURN: '还车' }
    wx.showModal({
      title: '确认' + names[action],
      content: '车辆状态将实时回写，确认操作？',
      success: (res) => {
        if (res.confirm) {
          request('/vehicle/plans/' + id + '/action', 'POST', { action }).then(() => {
            wx.showToast({ title: names[action] + '成功' })
            this.load()
          })
        }
      }
    })
  }
})
