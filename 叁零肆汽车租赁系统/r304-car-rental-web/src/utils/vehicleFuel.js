/** 与管理员端车辆表单「能源」选项保持一致 */
export const VEHICLE_FUEL_OPTIONS = ['汽油', '纯电', '混动', '插混', '柴油']

export function buildVehicleFuelFilterOptions(vehicles = []) {
  const extras = new Set(
    vehicles.map((vehicle) => String(vehicle.fuelType || '').trim()).filter(Boolean)
  )
  const ordered = [...VEHICLE_FUEL_OPTIONS]
  extras.forEach((fuelType) => {
    if (!ordered.includes(fuelType)) {
      ordered.push(fuelType)
    }
  })
  return [
    { label: '全部能源', value: 'ALL' },
    ...ordered.map((label) => ({ label, value: label }))
  ]
}
