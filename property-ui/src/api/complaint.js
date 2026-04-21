import request from '@/utils/request'

// Complaint list (paginated)
export function getComplaintList(params) {
  return request({ url: '/complaint/list', method: 'get', params })
}

// Get complaint by id
export function getComplaintById(id) {
  return request({ url: `/complaint/${id}`, method: 'get' })
}

// Submit complaint
export function createComplaint(data) {
  return request({ url: '/complaint', method: 'post', data })
}

// Accept complaint
export function acceptComplaint(id, data) {
  return request({ url: `/complaint/${id}/accept`, method: 'put', data })
}

// Handle complaint
export function handleComplaint(id, data) {
  return request({ url: `/complaint/${id}/handle`, method: 'put', data })
}

// Close complaint
export function closeComplaint(id) {
  return request({ url: `/complaint/${id}/close`, method: 'put' })
}

// Rate complaint
export function rateComplaint(id, data) {
  return request({ url: `/complaint/${id}/rating`, method: 'put', data })
}

// My complaints
export function getMyComplaints(params) {
  return request({ url: '/complaint/my', method: 'get', params })
}
