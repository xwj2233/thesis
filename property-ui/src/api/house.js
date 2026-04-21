import request from '@/utils/request'

// Building list (paginated)
export function getBuildingList(params) {
  return request({ url: '/building/list', method: 'get', params })
}

// All buildings (for dropdown)
export function getAllBuildings() {
  return request({ url: '/building/all', method: 'get' })
}

// Get building by id
export function getBuildingById(id) {
  return request({ url: `/building/${id}`, method: 'get' })
}

// Create building
export function createBuilding(data) {
  return request({ url: '/building', method: 'post', data })
}

// Update building
export function updateBuilding(id, data) {
  return request({ url: `/building/${id}`, method: 'put', data })
}

// Delete building
export function deleteBuilding(id) {
  return request({ url: `/building/${id}`, method: 'delete' })
}

// House list (paginated)
export function getHouseList(params) {
  return request({ url: '/house/list', method: 'get', params })
}

// Get house by id
export function getHouseById(id) {
  return request({ url: `/house/${id}`, method: 'get' })
}

// Create house
export function createHouse(data) {
  return request({ url: '/house', method: 'post', data })
}

// Update house
export function updateHouse(id, data) {
  return request({ url: `/house/${id}`, method: 'put', data })
}

// Delete house
export function deleteHouse(id) {
  return request({ url: `/house/${id}`, method: 'delete' })
}

// Bind owner to house
export function bindOwner(id, data) {
  return request({ url: `/house/${id}/bindOwner`, method: 'put', data })
}
