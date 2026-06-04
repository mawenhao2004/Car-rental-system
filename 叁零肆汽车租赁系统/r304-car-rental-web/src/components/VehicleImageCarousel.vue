<template>
  <div class="vehicle-image-carousel" :style="{ height }">
    <el-carousel
      v-if="urls.length > 1"
      class="vehicle-image-carousel__el"
      :height="height"
      :interval="interval"
      :autoplay="effectiveAutoplay"
      arrow="always"
      indicator-position="none"
      trigger="click"
      :pause-on-hover="true"
    >
      <el-carousel-item v-for="(src, i) in urls" :key="i">
        <img :src="src" :alt="`${altBase} ${i + 1}/${urls.length}`" class="vehicle-image-carousel__img" loading="lazy" />
      </el-carousel-item>
    </el-carousel>
    <img
      v-else
      :src="urls[0]"
      :alt="altBase"
      class="vehicle-image-carousel__img vehicle-image-carousel__img--single"
      loading="lazy"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { getVehicleGalleryUrls } from '../utils/vehicleGallery'

const props = defineProps({
  vehicle: {
    type: Object,
    required: true
  },
  defaultImage: {
    type: String,
    required: true
  },
  /** 例如 '220px'；详情页可用 '100%'（父级须有明确高度） */
  height: {
    type: String,
    default: '220px'
  },
  interval: {
    type: Number,
    default: 2000
  },
  autoplay: {
    type: Boolean,
    default: true
  }
})

const urls = computed(() => getVehicleGalleryUrls(props.vehicle, props.defaultImage))

const altBase = computed(() => String(props.vehicle?.modelName || '车辆'))

const reduceMotion = ref(false)
let motionMql

onMounted(() => {
  motionMql = window.matchMedia('(prefers-reduced-motion: reduce)')
  reduceMotion.value = motionMql.matches
  motionMql.addEventListener('change', onMotionChange)
})

onUnmounted(() => {
  motionMql?.removeEventListener('change', onMotionChange)
})

function onMotionChange() {
  reduceMotion.value = motionMql?.matches ?? false
}

const effectiveAutoplay = computed(
  () => props.autoplay && !reduceMotion.value && urls.value.length > 1
)
</script>

<style scoped>
.vehicle-image-carousel {
  position: relative;
  width: 100%;
  overflow: hidden;
  border-radius: inherit;
}

.vehicle-image-carousel__el {
  width: 100%;
}

.vehicle-image-carousel__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.vehicle-image-carousel__img--single {
  height: 100%;
}

:deep(.el-carousel__arrow) {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: rgba(8, 14, 24, 0.45);
  border: 1px solid rgba(255, 255, 255, 0.22);
  color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(8px);
}

:deep(.el-carousel__arrow:hover) {
  background: rgba(20, 40, 72, 0.65);
  border-color: rgba(200, 230, 255, 0.45);
}

:deep(.el-carousel__container) {
  border-radius: inherit;
}
</style>
