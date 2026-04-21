import request from '@/utils/request'

// Repair list (paginated)
export function getRepairList(params) {
  return request({ url: '/repair/list', method: 'get', params })
}

// Get repair by id
export function getRepairById(id) {
  return request({ url: `/repair/${id}`, method: 'get' })
}

// Submit repair
export function createRepair(data) {
  return request({ url: '/repair', method: 'post', data })
}

// Assign repair
export function assignRepair(id, data) {
  return request({ url: `/repair/${id}/assign`, method: 'put', data })
}

// Complete repair
export function completeRepair(id, data) {
  return request({ url: `/repair/${id}/complete`, method: 'put', data })
}

// Rate repair
export function rateRepair(id, data) {
  return request({ url: `/repair/${id}/rating`, method: 'put', data })
}

// Cancel repair
export function cancelRepair(id) {
  return request({ url: `/repair/${id}/cancel`, method: 'put' })
}

// My repairs
export function getMyRepairs(params) {
  return request({ url: '/repair/my', method: 'get', params })
}
