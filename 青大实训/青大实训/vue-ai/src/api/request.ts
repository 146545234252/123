import axios from 'axios'
import type { AxiosError } from 'axios'
import { getCurrentUser } from '@/utils/auth'

// 后端服务地址，与登录/注册页面保持一致；可通过 VITE_API_BASE_URL 覆盖（便于测试环境）
export const API_BASE_URL =
  (import.meta.env.VITE_API_BASE_URL as string | undefined)?.replace(/\/+$/, '') ||
  'http://localhost:8080'

const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
})

// 统一附加当前登录账号（URL 编码，兼容中文用户名），后端据此校验登录态与角色
request.interceptors.request.use((config) => {
  const username = getCurrentUser()?.username
  if (username) {
    config.headers = config.headers || {}
    config.headers['X-Username'] = encodeURIComponent(username)
  }
  return config
})

// 统一把网络异常、超时、HTTP 错误转成可读的中文提示，业务错误由 api 层处理
request.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    let message = '网络异常，请检查后端服务是否已启动'
    if (error.code === 'ECONNABORTED') {
      message = '请求超时，请稍后重试'
    } else if (error.response) {
      message = `请求失败（${error.response.status}），请稍后重试`
    }
    return Promise.reject(new Error(message))
  }
)

export default request
