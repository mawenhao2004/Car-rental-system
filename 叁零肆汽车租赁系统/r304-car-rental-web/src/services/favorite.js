import http from './http'

export function fetchTenantFavoriteIds() {
  return http.get('/tenant/favorites/ids')
}

export function fetchTenantFavoriteVehicles() {
  return http.get('/tenant/favorites/vehicles')
}

export function toggleTenantFavorite(vehicleId) {
  return http.post(`/tenant/favorites/${vehicleId}/toggle`)
}
