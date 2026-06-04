import http from './http'

export function updateAssetLocation(vehicleId, payload) {
  return http.post(`/vehicles/${vehicleId}/asset-location`, payload)
}
