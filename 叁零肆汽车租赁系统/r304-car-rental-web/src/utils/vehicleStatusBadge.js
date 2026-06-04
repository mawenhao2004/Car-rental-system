/**
 * 车辆状态角标样式类（与 ae_dict vehicle_status 取值一致：0–6）
 * @param {string | number | null | undefined} status
 * @returns {string}
 */
export function vehicleStatusBadgeClass(status) {
  const k = String(status ?? '').trim()
  if (k === '0' || k === '1' || k === '2' || k === '3' || k === '4' || k === '5' || k === '6') {
    return `vehicle-card__badge--s${k}`
  }
  return 'vehicle-card__badge--unknown'
}
