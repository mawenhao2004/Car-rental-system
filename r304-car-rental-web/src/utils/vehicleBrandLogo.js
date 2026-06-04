/**
 * @param {string | null | undefined} brand
 * @returns {string} 用于无图标时的单字展示
 */
export function brandInitial(brand) {
  const s = String(brand || '').trim()
  return s ? s.charAt(0) : '?'
}

/**
 * 后台车辆品牌 logo 预设项。
 * value 为空代表“未选择预设”占位。
 */
export const BRAND_LOGO_PRESET_OPTIONS = [
  { label: '未选择预设', value: '' },
  { label: '奔驰 (Mercedes)', value: 'mercedes' },
  { label: '宝马 (BMW)', value: 'bmw' },
  { label: '奥迪 (Audi)', value: 'audi' },
  { label: '保时捷 (Porsche)', value: 'porsche' },
  { label: '路虎 (Land Rover)', value: 'landrover' },
  { label: '特斯拉 (Tesla)', value: 'tesla' },
  { label: '法拉利 (Ferrari)', value: 'ferrari' },
  { label: '兰博基尼 (Lamborghini)', value: 'lamborghini' },
  { label: '劳斯莱斯 (Rolls-Royce)', value: 'rollsroyce' },
  { label: '宾利 (Bentley)', value: 'bentley' }
]

const PRESET_SET = new Set(
  BRAND_LOGO_PRESET_OPTIONS.map((item) => String(item.value || '').trim().toLowerCase()).filter(Boolean)
)

/**
 * 校验是否为内置预设品牌 logo slug。
 * @param {string | null | undefined} value
 * @returns {boolean}
 */
export function isPresetBrandLogoSlug(value) {
  const slug = String(value || '').trim().toLowerCase()
  return PRESET_SET.has(slug)
}
