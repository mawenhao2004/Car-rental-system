/**
 * 车辆封面支持多张：在 ae_vehicle.cover_image 中用英文逗号、竖线或分号分隔多个路径。
 */
export { resolveMediaUrl, resolveVehicleImageUrl, resolveVideoUrl } from './mediaUrl.js'

import { resolveVehicleImageUrl } from './mediaUrl.js'

export function getVehicleGalleryUrls(vehicle, defaultUrl) {
  const raw = String(vehicle?.coverImage ?? '').trim()
  if (!raw) return [defaultUrl]
  const parts = raw.split(/[,|;\n，]+/).map((s) => s.trim()).filter(Boolean)
  if (!parts.length) return [defaultUrl]
  return parts.map((p) => resolveVehicleImageUrl(p, defaultUrl))
}
