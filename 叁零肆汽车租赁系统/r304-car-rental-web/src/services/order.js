import http from './http'

export function createTenantOrder(payload) {
  return http.post('/tenant/vehicles/orders', payload)
}

export function fetchTenantOrders() {
  return http.get('/tenant/vehicles/orders/me')
}

export function payTenantOrder(orderId, paymentMethod) {
  return http.post(`/tenant/vehicles/orders/${orderId}/pay`, { paymentMethod })
}

export function cancelTenantOrder(orderId) {
  return http.post(`/tenant/vehicles/orders/${orderId}/cancel`)
}

export function fetchTenantStoreOptions() {
  return http.get('/tenant/vehicles/stores')
}

export function createTenantReturnRequest(orderId, payload) {
  return http.post(`/tenant/vehicles/orders/${orderId}/return-request`, payload)
}

export function fetchTenantReturnRequests() {
  return http.get('/tenant/vehicles/orders/me/return-requests')
}

export function fetchStaffReturnRequests() {
  return http.get('/staff/return-requests')
}

export function processStaffReturnRequest(requestId, payload) {
  return http.post(`/staff/return-requests/${requestId}/process`, payload)
}

export function fetchStaffWaitPickupOrders() {
  return http.get('/staff/orders/wait-pickup')
}

export function confirmStaffOrderPickup(orderId) {
  return http.post(`/staff/orders/${orderId}/pickup-confirm`)
}

export function fetchStaffSettlements() {
  return http.get('/staff/settlements')
}

export function submitStaffSettlement(orderId, payload) {
  return http.post(`/staff/settlements/${orderId}/submit`, payload)
}

export function finalizeStaffSettlement(orderId) {
  return http.post(`/staff/settlements/${orderId}/finalize`)
}

export function uploadStaffSettlementImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/staff/settlements/upload', formData)
}

export function payTenantPenalty(orderId, payload) {
  return http.post(`/tenant/vehicles/orders/${orderId}/penalty/pay`, payload)
}
