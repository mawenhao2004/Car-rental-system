/**
 * Login tokens use sessionStorage: closing the browser tab ends the session.
 * Non-auth keys (compare basket, sync stamps) stay on localStorage.
 */

export function readAuthJson(key) {
  try {
    return JSON.parse(sessionStorage.getItem(key) || 'null')
  } catch {
    return null
  }
}

export function writeAuthJson(key, value) {
  sessionStorage.setItem(key, JSON.stringify(value))
}

export function removeAuthKey(key) {
  sessionStorage.removeItem(key)
}

/** One-time move from legacy localStorage auth keys. */
export function migrateAuthKeyFromLocalStorage(key) {
  try {
    const legacy = localStorage.getItem(key)
    if (legacy && !sessionStorage.getItem(key)) {
      sessionStorage.setItem(key, legacy)
    }
    if (legacy) {
      localStorage.removeItem(key)
    }
  } catch {
    // ignore quota / private mode
  }
}
