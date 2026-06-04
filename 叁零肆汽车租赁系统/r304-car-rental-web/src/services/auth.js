import http from './http'

export function sendSmsCode(phone) {
  return http.post('/auth/sms/send', { phone })
}

export function sendSmsCodeForReset(phone) {
  return http.post('/auth/sms/send-for-reset', { phone })
}

export function resetTenantPassword(phone, code, newPassword) {
  return http.post('/auth/password-reset', { phone, code, newPassword })
}

export function phoneLogin(phone, password) {
  return http.post('/auth/phone-login', { phone, password })
}

export function checkPhoneExists(phone) {
  return http.post('/auth/phone-exists', { phone })
}

export function adminLogin(username, password) {
  return http.post('/auth/admin-login', { username, password })
}

export function phoneRegister(phone, code, password) {
  return http.post('/auth/phone-register', { phone, code, password })
}

export function submitRealName(realName, idCard) {
  return http.post('/auth/real-name', { realName, idCard })
}

export function tenantLogout() {
  return http.post('/auth/tenant-logout')
}

export function adminLogout() {
  return http.post('/auth/admin-logout')
}

export function staffLogin(username, password) {
  return http.post('/auth/staff-login', { username, password })
}

export function staffLogout() {
  return http.post('/auth/staff-logout')
}
