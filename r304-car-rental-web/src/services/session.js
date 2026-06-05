import {
  migrateAuthKeyFromLocalStorage,
  readAuthJson,
  removeAuthKey,
  writeAuthJson
} from './authStorage.js'

/** 旧版共用键（已废弃），首次加载时迁移到各端独立键 */
const LEGACY_SESSION_KEY = 'r304-session'
const TENANT_SESSION_KEY = 'r304-tenant-session'
const ADMIN_SESSION_KEY = 'r304-admin-session'

/** 客户端备份：30 天未使用则清除（服务端同样校验 last_active_time） */
export const TENANT_IDLE_MS = 30 * 24 * 60 * 60 * 1000

function migrateLegacySessionOnce() {
  migrateAuthKeyFromLocalStorage(LEGACY_SESSION_KEY)
  migrateAuthKeyFromLocalStorage(TENANT_SESSION_KEY)
  migrateAuthKeyFromLocalStorage(ADMIN_SESSION_KEY)

  const legacy = readAuthJson(LEGACY_SESSION_KEY)
  if (!legacy?.role) {
    return
  }
  if (legacy.role === 'user' && !readAuthJson(TENANT_SESSION_KEY)) {
    writeAuthJson(TENANT_SESSION_KEY, legacy)
  } else if (legacy.role === 'admin' && !readAuthJson(ADMIN_SESSION_KEY)) {
    writeAuthJson(ADMIN_SESSION_KEY, legacy)
  }
  removeAuthKey(LEGACY_SESSION_KEY)
}

migrateLegacySessionOnce()

function isTenantSessionExpired(session) {
  const last = session?.lastActivityAt ?? session?.loginAt
  if (last == null) {
    return false
  }
  return Date.now() - last > TENANT_IDLE_MS
}

export function getTenantSession() {
  const s = readAuthJson(TENANT_SESSION_KEY)
  if (!s || s.role !== 'user') {
    return null
  }
  if (!s.token) {
    clearTenantSession()
    return null
  }
  if (isTenantSessionExpired(s)) {
    clearTenantSession()
    return null
  }
  return s
}

export function getTenantToken() {
  return getTenantSession()?.token || ''
}

export function setTenantSession(user) {
  const now = Date.now()
  writeAuthJson(TENANT_SESSION_KEY, {
    ...user,
    role: 'user',
    loginAt: now,
    lastActivityAt: now
  })
}

export function refreshTenantSession(user) {
  const prev = getTenantSession()
  const now = Date.now()
  writeAuthJson(TENANT_SESSION_KEY, {
    ...user,
    role: 'user',
    token: user.token ?? prev?.token ?? '',
    loginAt: prev?.loginAt ?? now,
    lastActivityAt: now
  })
}

export function touchTenantSession() {
  const s = readAuthJson(TENANT_SESSION_KEY)
  if (!s || s.role !== 'user') {
    return
  }
  if (isTenantSessionExpired(s)) {
    clearTenantSession()
    return
  }
  writeAuthJson(TENANT_SESSION_KEY, { ...s, lastActivityAt: Date.now() })
}

export function clearTenantSession() {
  removeAuthKey(TENANT_SESSION_KEY)
}

export function isValidAdminSession(session) {
  if (!session || session.role !== 'admin') {
    return false
  }
  const id = Number(session.id)
  return Number.isFinite(id) && id > 0 && !!session.token
}

export function getAdminSession() {
  const session = readAuthJson(ADMIN_SESSION_KEY)
  return isValidAdminSession(session) ? session : null
}

export function getAdminToken() {
  return getAdminSession()?.token || ''
}

export function setAdminSession(session) {
  writeAuthJson(ADMIN_SESSION_KEY, { ...session, role: 'admin' })
}

export function clearAdminSession() {
  removeAuthKey(ADMIN_SESSION_KEY)
}

/** 清除无效的管理员会话，返回是否具备有效管理员登录态 */
export function resolveAdminAuthState() {
  const session = getAdminSession()
  if (session) {
    return { session, authed: true, loginOpen: false }
  }
  clearAdminSession()
  return { session: null, authed: false, loginOpen: true }
}

/** 路由守卫：按目标路径解析当前端角色 */
export function getRoleForRoute(path) {
  if (path.startsWith('/admin')) {
    return getAdminSession()?.role ?? null
  }
  if (path.startsWith('/staff')) {
    if (getAdminSession()) {
      return 'admin'
    }
    return null
  }
  if (path.startsWith('/tenant/orders') || path.startsWith('/tenant/favorites')) {
    return getTenantSession()?.role ?? null
  }
  return null
}

let tenantAuthLostHandler = null
let adminAuthLostHandler = null

export function setTenantAuthLostHandler(handler) {
  tenantAuthLostHandler = handler
}

export function notifyTenantAuthLost() {
  tenantAuthLostHandler?.()
}

export function setAdminAuthLostHandler(handler) {
  adminAuthLostHandler = handler
}

export function notifyAdminAuthLost() {
  adminAuthLostHandler?.()
}
