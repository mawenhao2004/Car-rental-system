import http from './http'

export function fetchTenantVehicles() {
  return http.get('/tenant/vehicles')
}

export function fetchTenantVehicle(id) {
  return http.get(`/tenant/vehicles/item/${id}`)
}

export function fetchTenantThemeVideo() {
  return http.get('/tenant/vehicles/theme-video')
}
