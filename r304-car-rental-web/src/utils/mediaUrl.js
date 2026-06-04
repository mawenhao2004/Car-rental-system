const SITE_UPLOAD_PREFIX = '/api/uploads/site/'
const VEHICLE_UPLOAD_PREFIX = '/api/uploads/vehicles/'
const VIDEO_UPLOAD_PREFIX = '/api/uploads/videos/'
const UPLOAD_FILENAME_PATTERN = /^[^/\\]+\.(jpe?g|png|webp|gif|ico|svg)$/i

function extractFilename(value) {
  const normalized = String(value || '').replace(/\\/g, '/')
  const idx = normalized.lastIndexOf('/')
  return idx >= 0 ? normalized.slice(idx + 1) : normalized
}

/**
 * Normalize configured media URLs for <img> / favicon.
 * Bare filenames and legacy wrong /api/admin/dashboard/*.png paths are corrected.
 */
export function resolveMediaUrl(raw) {
  const value = String(raw || '').trim()
  if (!value) return ''
  if (value.startsWith('http://') || value.startsWith('https://')) return value
  if (value.startsWith('/api/uploads/')) return value
  if (value.startsWith('/assets/')) return value
  if (value.startsWith('/api/admin/dashboard/')) {
    const filename = extractFilename(value)
    if (UPLOAD_FILENAME_PATTERN.test(filename)) {
      return SITE_UPLOAD_PREFIX + filename
    }
  }
  if (value.startsWith('/')) return value
  const filename = extractFilename(value)
  if (UPLOAD_FILENAME_PATTERN.test(filename)) {
    if (filename.startsWith('favicon-') || filename.startsWith('brand-logo-')) {
      return SITE_UPLOAD_PREFIX + filename
    }
    return SITE_UPLOAD_PREFIX + filename
  }
  return value.startsWith('/') ? value : `/${value.replace(/^\/+/, '')}`
}

export function resolveVehicleImageUrl(part, defaultUrl = '') {
  const c = String(part || '').trim()
  if (!c) return defaultUrl
  if (c.startsWith('http://') || c.startsWith('https://')) return c
  if (c.startsWith('/api/uploads/')) return c
  if (c.startsWith('/assets/')) return c
  if (c.startsWith('/api/')) return c
  if (c.startsWith('/')) {
    const bare = c.slice(1)
    if (UPLOAD_FILENAME_PATTERN.test(bare)) {
      return VEHICLE_UPLOAD_PREFIX + bare
    }
    return c
  }
  if (c.startsWith('api/uploads/vehicles/')) return `/${c}`
  if (c.startsWith('uploads/vehicles/')) return `/api/${c}`
  if (UPLOAD_FILENAME_PATTERN.test(c)) return VEHICLE_UPLOAD_PREFIX + c
  if (c.startsWith('assets/')) return `/${c}`
  return `/${c.replace(/^\/+/, '')}`
}

export function resolveVideoUrl(raw) {
  const value = String(raw || '').trim()
  if (!value) return ''
  if (value.startsWith('http://') || value.startsWith('https://')) return value
  if (value.startsWith('/api/uploads/videos/')) return value
  if (value.startsWith('/assets/')) return value
  if (value.startsWith('/')) return value
  if (/^[^/\\]+\.(mp4|webm|ogg|mov)$/i.test(value)) {
    return VIDEO_UPLOAD_PREFIX + value
  }
  return value
}
