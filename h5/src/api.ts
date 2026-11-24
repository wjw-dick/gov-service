import axios from 'axios'
import { showToast } from 'vant'
import router from './router'

const http = axios.create({ baseURL: '/api/v1', timeout: 20000 })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('gov_h5_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

http.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') return response
    const body = response.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      showToast(body.message || '请求失败')
      return Promise.reject(new Error(body.message))
    }
    return body
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('gov_h5_token')
      localStorage.removeItem('gov_h5_user')
      router.push('/login')
    }
    showToast(error.response?.data?.message || '网络异常')
    return Promise.reject(error)
  }
)

export default http
