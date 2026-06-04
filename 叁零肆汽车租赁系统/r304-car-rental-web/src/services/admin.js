import http from './http'

export function fetchAdminDashboard() {
  return http.get('/admin/dashboard')
}

export function fetchAdminOrders(params) {
  return http.get('/admin/dashboard/orders', { params })
}

export function fetchAdminFinances(params) {
  return http.get('/admin/dashboard/finances', { params })
}

export function downloadAdminFinanceExport(storeIds) {
  return http.get('/admin/dashboard/finances/export', {
    params: storeIds && storeIds.length ? { storeIds } : undefined,
    responseType: 'blob'
  })
}

export function uploadAdminFinanceImport(file) {
  const body = new FormData()
  body.append('file', file)
  return http.post('/admin/dashboard/finances/import', body)
}

export function fetchAdminStoreRevenue() {
  return http.get('/admin/dashboard/store-revenue')
}

export function fetchAdminStoreDetail(storeId) {
  return http.get(`/admin/dashboard/stores/${storeId}/detail`)
}

export function fetchAdminRevenueTrend(granularity) {
  return http.get('/admin/dashboard/trends/revenue', { params: { granularity } })
}

export function fetchAdminVehicleCosts(params) {
  return http.get('/admin/dashboard/costs', { params })
}

export function saveAdminVehicleCost(payload) {
  return http.post('/admin/dashboard/costs', payload)
}

export function fetchAdminReturnRequests() {
  return http.get('/admin/dashboard/return-requests')
}

export function fetchAdminUsers() {
  return http.get('/admin/dashboard/users')
}

export function fetchAdminStoreUsers() {
  return http.get('/admin/dashboard/store-users')
}

export function fetchAdminStores() {
  return http.get('/admin/dashboard/stores')
}

export function fetchAdminStoreClosePreview(storeId) {
  return http.get(`/admin/dashboard/stores/${storeId}/close-preview`)
}

export function closeAdminStore(storeId, payload) {
  return http.post(`/admin/dashboard/stores/${storeId}/close`, payload)
}

export function reopenAdminStore(storeId) {
  return http.post(`/admin/dashboard/stores/${storeId}/reopen`)
}

export function fetchAdminStoreBusinessLogs(storeId) {
  return http.get(`/admin/dashboard/stores/${storeId}/business-logs`)
}

export function fetchAdminVehicles() {
  return http.get('/admin/dashboard/vehicles')
}

export function fetchAdminDispatchRequests() {
  return http.get('/admin/dashboard/dispatch-requests')
}

export function createAdminDispatchRequest(payload) {
  return http.post('/admin/dashboard/dispatch-requests', payload)
}

export function reviewAdminDispatchRequest(requestId, payload) {
  return http.post(`/admin/dashboard/dispatch-requests/${requestId}/review`, payload)
}

export function fetchAdminMaintenanceRequests() {
  return http.get('/admin/dashboard/maintenance-requests')
}

export function createAdminMaintenanceRequest(payload) {
  return http.post('/admin/dashboard/maintenance-requests', payload)
}

export function reviewAdminMaintenanceRequest(requestId, payload) {
  return http.post(`/admin/dashboard/maintenance-requests/${requestId}/review`, payload)
}

export function fetchAdminVehicleBrandLogos() {
  return http.get('/admin/dashboard/vehicles/brand-logos')
}

export function fetchAdminNotices() {
  return http.get('/admin/dashboard/notices')
}

export function fetchAdminNoticeDisplayLimit() {
  return http.get('/admin/dashboard/notices/display-limit')
}

export function fetchAdminTenantHomeVideo() {
  return http.get('/admin/dashboard/tenant-home-video')
}

export function fetchAdminSiteFavicon() {
  return http.get('/admin/dashboard/site-favicon')
}

export function updateAdminSiteFavicon(faviconUrl) {
  return http.post('/admin/dashboard/site-favicon', null, {
    params: { faviconUrl }
  })
}

export function fetchAdminSiteBrandLogo() {
  return http.get('/admin/dashboard/site-brand-logo')
}

export function updateAdminSiteBrandLogo(logoUrl) {
  return http.post('/admin/dashboard/site-brand-logo', null, {
    params: { logoUrl }
  })
}

export function fetchAdminSystemIntro() {
  return http.get('/admin/dashboard/system-intro')
}

export function saveAdminUser(payload) {
  return http.post('/admin/dashboard/users', payload)
}

export function updateAdminUserStatus(userId, status) {
  return http.post(`/admin/dashboard/users/${userId}/status`, null, {
    params: { status }
  })
}

export function saveAdminStore(payload) {
  return http.post('/admin/dashboard/stores', payload)
}

export function saveAdminVehicle(payload) {
  return http.post('/admin/dashboard/vehicles', payload)
}

export function replaceAdminVehicleBrandLogo(payload) {
  return http.post('/admin/dashboard/vehicles/brand-logo/replace', payload)
}

export function saveAdminNotice(payload) {
  return http.post('/admin/dashboard/notices', payload)
}

export function updateAdminNoticeStatus(noticeId, status) {
  return http.post(`/admin/dashboard/notices/${noticeId}/status`, null, {
    params: { status }
  })
}

export function updateAdminNoticeDisplayLimit(limit) {
  return http.post('/admin/dashboard/notices/display-limit', null, {
    params: { limit }
  })
}

export function updateAdminTenantHomeVideo(videoUrl) {
  return http.post('/admin/dashboard/tenant-home-video', null, {
    params: { videoUrl }
  })
}

export function updateAdminSystemIntro(introText) {
  return http.post('/admin/dashboard/system-intro', null, {
    params: { introText }
  })
}

export function updateAdminSystemMaintenanceStatus(status) {
  return http.post('/admin/dashboard/system/maintenance', null, {
    params: { status }
  })
}
