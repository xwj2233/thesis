import axios from 'axios'

// 独立的 axios 实例，不携带 token，不做 401 跳转
const publicService = axios.create({
  baseURL: '/api',
  timeout: 15000
})

publicService.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    return Promise.reject(error)
  }
)

export function getPublicNotices(params) {
  return publicService.get('/public/notices', { params })
}

export function getPublicRepairs(params) {
  return publicService.get('/public/repairs', { params })
}

export function getPublicFeeSummary() {
  return publicService.get('/public/fee-summary')
}

export function getPublicComplaints(params) {
  return publicService.get('/public/complaints', { params })
}
