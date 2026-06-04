<template>
  <el-dialog
    :model-value="modelValue"
    class="compare-dialog"
    width="92%"
    align-center
    append-to-body
    destroy-on-close
    @close="emit('update:modelValue', false)"
  >
    <template #header>
      <div class="compare-dialog__header">
        <p>车辆对比</p>
        <span>并排查看日租金、押金、座位、能源、门店与车牌，便于快速决策。</span>
      </div>
    </template>

    <div v-if="vehicles.length" class="compare-table-scroll">
      <div class="compare-table">
        <div class="compare-table__row compare-table__row--head" :style="{ gridTemplateColumns: colTemplate }">
          <div class="compare-table__label">项目</div>
          <div
            v-for="vehicle in vehicles"
            :key="'h-' + vehicle.id"
            class="compare-table__cell compare-table__cell--vehicle"
          >
            <div class="compare-table__thumb">
              <img :src="coverUrl(vehicle)" :alt="vehicle.modelName" />
            </div>
            <strong>{{ vehicle.brand }}</strong>
            <span class="compare-table__model">{{ vehicle.modelName }}</span>
          </div>
        </div>
        <div v-for="row in rows" :key="row.key" class="compare-table__row" :style="{ gridTemplateColumns: colTemplate }">
          <div class="compare-table__label">{{ row.label }}</div>
          <div v-for="vehicle in vehicles" :key="row.key + '-' + vehicle.id" class="compare-table__cell">
            {{ row.value(vehicle) }}
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="compare-dialog__footer">
        <el-button class="compare-dialog__close" round @click="emit('update:modelValue', false)">关闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'
import defaultVehicleImage from '../assets/images/default-vehicle.png'
import { getVehicleGalleryUrls } from '../utils/vehicleGallery'

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  vehicles: {
    type: Array,
    required: true
  }
})

const emit = defineEmits(['update:modelValue'])

const colTemplate = computed(
  () => `minmax(108px, 132px) repeat(${props.vehicles.length}, minmax(140px, 1fr))`
)

const rows = computed(() => [
  {
    key: 'price',
    label: '日租金',
    value: (v) => `¥${v.dailyPrice ?? '-'}`
  },
  {
    key: 'dep',
    label: '押金',
    value: (v) => `¥${v.depositAmount ?? '-'}`
  },
  {
    key: 'seat',
    label: '座位数',
    value: (v) => v.seatCount ?? '-'
  },
  {
    key: 'fuel',
    label: '能源类型',
    value: (v) => v.fuelType || '-'
  },
  {
    key: 'store',
    label: '所属门店',
    value: (v) => v.storeName || '-'
  },
  {
    key: 'plate',
    label: '车牌号',
    value: (v) => v.plateNo || '-'
  },
  {
    key: 'remark',
    label: '详细信息',
    value: (v) => v.remark || '-'
  }
])

function coverUrl(v) {
  const list = getVehicleGalleryUrls(v, defaultVehicleImage)
  return list[0] || defaultVehicleImage
}
</script>
