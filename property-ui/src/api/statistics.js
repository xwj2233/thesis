import request from '@/utils/request'

// Dashboard data
export function getDashboard() {
  return request({ url: '/statistics/dashboard', method: 'get' })
}

// Repair statistics
export function getRepairStats() {
  return request({ url: '/statistics/repair', method: 'get' })
}

// Fee statistics
export function getFeeStats() {
  return request({ url: '/statistics/fee', method: 'get' })
}

// Complaint statistics
export function getComplaintStats() {
  return request({ url: '/statistics/complaint', method: 'get' })
}

// Parking statistics
export function getParkingStats() {
  return request({ url: '/statistics/parking', method: 'get' })
}
