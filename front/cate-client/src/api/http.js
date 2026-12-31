import axios from 'axios'
import {Notification} from 'element-ui'

axios.defaults.timeout = 5000
axios.defaults.withCredentials = true
axios.defaults.headers.post['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8'
axios.defaults.baseURL = process.env.CATE_API_BASE || '/api'

axios.interceptors.request.use(config => {
  const token = localStorage.getItem('satoken')
  if (token) config.headers.satoken = token
  return config
})

axios.interceptors.response.use(response => {
  if (response.config.url.endsWith('/consumer/login') && response.headers.satoken) {
    localStorage.setItem('satoken', response.headers.satoken)
  }
  return response
}, error => {
  const response = error.response
  if (response && response.status === 401) {
    localStorage.removeItem('satoken')
    window.location.replace('/#/login-in')
    window.location.reload()
  } else if (response && response.status === 403) {
    Notification.error({title: response.data.msg || '没有操作权限'})
  }
  return Promise.reject(response || error)
})

export const get = (url, params = {}) => axios.get(url, {params}).then(response => response.data)
export const post = (url, data = {}) => axios.post(url, data).then(response => response.data)
