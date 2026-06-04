import http from './http'

export function fetchStaffDispatchLogs(limit = 120) {
  return http.get('/staff/dispatch-logs', { params: { limit } })
}

export function appendStaffDispatchLog(payload) {
  return http.post('/staff/dispatch-logs', payload)
}
