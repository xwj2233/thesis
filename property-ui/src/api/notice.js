import request from '@/utils/request'

// Notice list (paginated)
export function getNoticeList(params) {
  return request({ url: '/notice/list', method: 'get', params })
}

// Get notice by id
export function getNoticeById(id) {
  return request({ url: `/notice/${id}`, method: 'get' })
}

// Create notice
export function createNotice(data) {
  return request({ url: '/notice', method: 'post', data })
}

// Update notice
export function updateNotice(id, data) {
  return request({ url: `/notice/${id}`, method: 'put', data })
}

// Delete notice
export function deleteNotice(id) {
  return request({ url: `/notice/${id}`, method: 'delete' })
}

// Publish / unpublish notice
export function updateNoticeStatus(id, data) {
  return request({ url: `/notice/${id}/status`, method: 'put', data })
}

// Toggle top
export function toggleNoticeTop(id) {
  return request({ url: `/notice/${id}/top`, method: 'put' })
}

// Mark as read
export function markNoticeRead(id) {
  return request({ url: `/notice/${id}/read`, method: 'post' })
}

// Unread count
export function getUnreadCount() {
  return request({ url: '/notice/unread/count', method: 'get' })
}
