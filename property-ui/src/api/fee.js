import request from '@/utils/request'

// Fee type list
export function getFeeTypeList() {
  return request({ url: '/fee/feeType/list', method: 'get' })
}

// Fee bill list (paginated)
export function getFeeBillList(params) {
  return request({ url: '/fee/list', method: 'get', params })
}

// Get fee bill by id
export function getFeeBillById(id) {
  return request({ url: `/fee/${id}`, method: 'get' })
}

// Generate fee bill
export function generateFeeBill(data) {
  return request({ url: '/fee/generate', method: 'post', data })
}

// Pay fee bill
export function payFeeBill(id, data) {
  return request({ url: `/fee/${id}/pay`, method: 'put', data })
}

// My bills
export function getMyBills(params) {
  return request({ url: '/fee/my', method: 'get', params })
}

// Arrears statistics
export function getArrears() {
  return request({ url: '/fee/arrears', method: 'get' })
}

// Export bills
export function exportBills(params) {
  return request({
    url: '/fee/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// Create fee type
export function createFeeType(data) {
  return request({ url: '/fee/feeType', method: 'post', data })
}

// Delete fee type
export function deleteFeeType(id) {
  return request({ url: `/fee/feeType/${id}`, method: 'delete' })
}
