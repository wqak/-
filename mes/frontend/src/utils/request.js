import axios from 'axios'
import { Message } from 'element-ui'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
})

// 请求拦截
request.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      Message.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response && error.response.status === 401) {
      Message.error('请先登录')
      window.location.href = '/login'
    } else if (error.response && error.response.status === 403) {
      Message.error('无权限访问')
    } else {
      Message.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
