import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const http = axios.create({ baseURL: '/api/v1', timeout: 20000 })

http.interceptors.request.use((config) => {
  const url = config.url || ''
  const platform = url.startsWith('/platform')
  const token = localStorage.getItem(platform ? 'gov_platform_token' : 'gov_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response
    }
    const body = response.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  (error) => {
    const status = error.response?.status
    const platform = (error.config?.url || '').startsWith('/platform')
    if (status === 401) {
      localStorage.removeItem(platform ? 'gov_platform_token' : 'gov_token')
      if (platform) {
        router.push('/platform/login')
      } else {
        router.push('/login')
      }
    }
    const message = error.response?.data?.message || error.message || '网络异常'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default http
