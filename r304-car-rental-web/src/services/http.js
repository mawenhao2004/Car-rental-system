import axios from 'axios'
import { clearStaffSession, getStaffToken, notifyStaffAuthLost } from './staffSession'
import {
  clearAdminSession,
  clearTenantSession,
  getAdminToken,
  getTenantToken,
  notifyAdminAuthLost,
  notifyTenantAuthLost
} from './session'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

function attachAuthHeader(config) {
  const url = config.url || ''
  const staffToken = getStaffToken()
  if (staffToken && (url.startsWith('/staff') || url === '/auth/staff-logout')) {
    config.headers.Authorization = `Bearer ${staffToken}`
    return config
  }
  if (url.startsWith('/admin/') || url === '/auth/admin-logout') {
    const adminToken = getAdminToken()
    if (adminToken) {
      config.headers.Authorization = `Bearer ${adminToken}`
    }
    return config
  }
  if (url.startsWith('/tenant/') || url === '/auth/real-name' || url === '/auth/tenant-logout') {
    const tenantToken = getTenantToken()
    if (tenantToken) {
      config.headers.Authorization = `Bearer ${tenantToken}`
    }
  }
  return config
}

http.interceptors.request.use((config) => attachAuthHeader(config))

http.interceptors.response.use(
  (res) => res,
  (error) => {
    const url = error.config?.url || ''
    const status = error.response?.status
    if (status === 429) {
      const message = error.response?.data?.message || '操作过于频繁，请稍后再试'
      return Promise.reject(Object.assign(error, { friendlyMessage: message }))
    }
    if (status !== 401) {
      return Promise.reject(error)
    }
    if (url.startsWith('/staff') && getStaffToken()) {
      clearStaffSession()
      notifyStaffAuthLost()
    } else if (url.startsWith('/admin/') && getAdminToken()) {
      clearAdminSession()
      notifyAdminAuthLost()
    } else if ((url.startsWith('/tenant/') || url === '/auth/real-name') && getTenantToken()) {
      clearTenantSession()
      notifyTenantAuthLost()
    }
    return Promise.reject(error)
  }
)

export default http
