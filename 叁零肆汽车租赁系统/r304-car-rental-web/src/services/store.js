import http from './http'

export function fetchStoreMapData() {
  return http.get('/staff/stores/map')
}

export function fetchStaffVehicleBrands() {
  return http.get('/staff/stores/brands')
}

export function fetchStaffStoreBusinessStatus() {
  return http.get('/staff/stores/business-status')
}

export function updateStaffStoreBusinessStatus(status) {
  return http.post('/staff/stores/business-status', null, { params: { status } })
}
