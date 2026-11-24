const app = getApp()

function request(path, method = 'GET', data = {}, upload = false) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: app.globalData.baseUrl + path,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        Authorization: 'Bearer ' + (app.globalData.token || wx.getStorageSync('token') || '')
      },
      success(res) {
        if (res.statusCode === 401) {
          wx.removeStorageSync('token')
          wx.reLaunch({ url: '/pages/login/login' })
          reject(new Error('登录已失效'))
          return
        }
        const body = res.data
        if (body && body.code === 0) {
          resolve(body.data)
        } else {
          wx.showToast({ title: (body && body.message) || '请求失败', icon: 'none' })
          reject(new Error(body && body.message))
        }
      },
      fail(err) {
        wx.showToast({ title: '网络异常', icon: 'none' })
        reject(err)
      }
    })
  })
}

function uploadFile(filePath, bizType, sensitive) {
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: app.globalData.baseUrl + '/files/upload',
      filePath,
      name: 'file',
      formData: { bizType: bizType || 'common', sensitive: sensitive ? 'true' : 'false' },
      header: { Authorization: 'Bearer ' + (app.globalData.token || wx.getStorageSync('token') || '') },
      success(res) {
        try {
          const body = JSON.parse(res.data)
          if (body.code === 0) resolve(body.data)
          else reject(new Error(body.message))
        } catch (e) {
          reject(e)
        }
      },
      fail: reject
    })
  })
}

module.exports = { request, uploadFile }
