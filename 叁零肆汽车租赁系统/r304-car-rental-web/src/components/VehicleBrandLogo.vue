<template>
  <span
    class="vehicle-brand-logo"
    :class="{
      'vehicle-brand-logo--card': variant === 'card',
      'vehicle-brand-logo--detail': variant === 'detail'
    }"
    role="img"
    :aria-label="ariaLabel"
  >
    <img v-if="displayUrl" :src="displayUrl" class="vehicle-brand-logo__img" alt="" />
    <span v-else class="vehicle-brand-logo__fallback">{{ initial }}</span>
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { brandInitial } from '../utils/vehicleBrandLogo'
import { resolveVehicleImageUrl } from '../utils/vehicleGallery'

const props = defineProps({
  brand: {
    type: String,
    default: ''
  },
/** 后台配置的 ae_vehicle.brand_logo：上传 URL */
  brandLogo: {
    type: String,
    default: ''
  },
  /** 列表卡图区左下角 | 详情信息区标题旁 */
  variant: {
    type: String,
    default: 'card',
    validator: (v) => v === 'card' || v === 'detail'
  }
})

const trimmedLogo = computed(() => String(props.brandLogo || '').trim())

const customImageUrl = computed(() => {
  const t = trimmedLogo.value
  if (!t) return null
  return resolveVehicleImageUrl(t, '')
})

const displayUrl = computed(() => {
  return customImageUrl.value
})

const initial = computed(() => brandInitial(props.brand))
const ariaLabel = computed(() => `${props.brand || '车辆'}品牌标识`)
</script>

<style scoped>
.vehicle-brand-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.35),
    inset 0 1px 0 rgba(255, 255, 255, 0.12);
}

.vehicle-brand-logo__img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.vehicle-brand-logo__fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.02em;
  color: rgba(245, 248, 255, 0.95);
  background: linear-gradient(145deg, rgba(36, 48, 72, 0.9), rgba(12, 18, 28, 0.92));
}

.vehicle-brand-logo--card {
  position: absolute;
  left: 14px;
  bottom: 14px;
  z-index: 3;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(10px) saturate(140%);
  -webkit-backdrop-filter: blur(10px) saturate(140%);
}

.vehicle-brand-logo--detail {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  flex-shrink: 0;
}
</style>
