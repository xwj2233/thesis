import request from '@/utils/request'

// Login
export function login(data) {
  return request({ url: '/auth/login', method: 'post', data })
}

// Register
export function register(data) {
  return request({ url: '/auth/register', method: 'post', data })
}

// Get current user info
export function getUserInfo() {
  return request({ url: '/auth/info', method: 'get' })
}

// Change password
export function changePassword(data) {
  return request({ url: '/auth/password', method: 'put', data })
}

// User list
export function getUserList(params) {
  return request({ url: '/user/list', method: 'get', params })
}

// Get user by id
export function getUserById(id) {
  return request({ url: `/user/${id}`, method: 'get' })
}

// Create user
export function createUser(data) {
  return request({ url: '/user', method: 'post', data })
}

// Update user
export function updateUser(id, data) {
  return request({ url: `/user/${id}`, method: 'put', data })
}

// Delete user
export function deleteUser(id) {
  return request({ url: `/user/${id}`, method: 'delete' })
}
