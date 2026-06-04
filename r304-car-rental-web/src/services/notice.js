import http from './http'

export function fetchLatestNotices() {
  return http.get('/notices/latest')
}

export function fetchSystemStatus() {
  return http.get('/system/status')
}
