import request from '@/utils/request'

// Parking list (paginated)
export function getParkingList(params) {
  return request({ url: '/parking/list', method: 'get', params })
}

// Get parking by id
export function getParkingById(id) {
  return request({ url: `/parking/${id}`, method: 'get' })
}

// Create parking
export function createParking(data) {
  return request({ url: '/parking', method: 'post', data })
}

// Update parking
export function updateParking(id, data) {
  return request({ url: `/parking/${id}`, method: 'put', data })
}

// Delete parking
export function deleteParking(id) {
  return request({ url: `/parking/${id}`, method: 'delete' })
}

// Rent parking
export function rentParking(id, data) {
  return request({ url: `/parking/${id}/rent`, method: 'put', data })
}

// Sell parking
export function sellParking(id, data) {
  return request({ url: `/parking/${id}/sell`, method: 'put', data })
}

// Return parking
export function returnParking(id) {
  return request({ url: `/parking/${id}/return`, method: 'put' })
}
