import request from '@/utils/request'

// Visitor list (paginated)
export function getVisitorList(params) {
  return request({ url: '/visitor/list', method: 'get', params })
}

// Get visitor by id
export function getVisitorById(id) {
  return request({ url: `/visitor/${id}`, method: 'get' })
}

// Reserve visitor
export function reserveVisitor(data) {
  return request({ url: '/visitor/reserve', method: 'post', data })
}

// Check-in visitor
export function checkinVisitor(data) {
  return request({ url: '/visitor/checkin', method: 'post', data })
}

// Check-out visitor
export function checkoutVisitor(id) {
  return request({ url: `/visitor/${id}/checkout`, method: 'put' })
}

// Cancel visitor
export function cancelVisitor(id) {
  return request({ url: `/visitor/${id}/cancel`, method: 'put' })
}

// Get visitors to my house (owner)
export function getMyHouseVisitors(params) {
  return request({ url: '/visitor/my-house', method: 'get', params })
}

// Approve visitor (owner)
export function approveVisitor(id) {
  return request({ url: `/visitor/${id}/approve`, method: 'put' })
}

// Reject visitor (owner)
export function rejectVisitor(id) {
  return request({ url: `/visitor/${id}/reject`, method: 'put' })
}
