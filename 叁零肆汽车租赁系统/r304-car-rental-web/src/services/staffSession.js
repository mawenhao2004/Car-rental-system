import {
  migrateAuthKeyFromLocalStorage,
  readAuthJson,
  removeAuthKey,
  writeAuthJson
} from './authStorage.js'

const STAFF_SESSION_KEY = 'r304-staff-session'

migrateAuthKeyFromLocalStorage(STAFF_SESSION_KEY)

export function getStaffSession() {
  return readAuthJson(STAFF_SESSION_KEY)
}

export function setStaffSession(session) {
  writeAuthJson(STAFF_SESSION_KEY, session)
}

export function clearStaffSession() {
  removeAuthKey(STAFF_SESSION_KEY)
}

export function getStaffToken() {
  return getStaffSession()?.token || ''
}

let staffAuthLostHandler = null

/** 店员端挂载时注册，401 等场景下与 clearStaffSession 联动刷新界面 */
export function setStaffAuthLostHandler(handler) {
  staffAuthLostHandler = handler
}

export function notifyStaffAuthLost() {
  staffAuthLostHandler?.()
}
