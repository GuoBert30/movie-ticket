import axios, { type AxiosInstance, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'

const instance: AxiosInstance = axios.create({
  baseURL,
  timeout: 30000
})

instance.interceptors.request.use(
  config => {
    const userStore = useUserStore()

    const token = userStore.token
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

instance.interceptors.response.use(
  (response: AxiosResponse) => {
    const { code, message, data } = response.data
    if (code === 200) {
      if (data && typeof data === 'object' && 'records' in data) {
        return {
          ...data,
          list: data.records
        }
      }
      return data
    } else {
      const errorMsg = message || '请求失败'
      ElMessage.error(errorMsg)
      return Promise.reject(new Error(errorMsg))
    }
  },
  error => {
    if (error.response) {
      const { status, data } = error.response
      const errorMsg = data?.message || data?.error || '请求失败'
      switch (status) {
        case 401:
          ElMessage.error('未授权,请重新登录')
          const userStore = useUserStore()
          userStore.logout()
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error('拒绝访问')
          break
        case 404:
          ElMessage.error('请求资源不存在')
          break
        case 500:
          ElMessage.error(errorMsg)
          break
        default:
          ElMessage.error(errorMsg)
      }
      return Promise.reject(new Error(errorMsg))
    } else {
      ElMessage.error('网络错误')
      return Promise.reject(new Error('网络错误'))
    }
  }
)

export default instance
