<template>
  <el-dialog
    :model-value="modelValue"
    width="560px"
    title="创建订单"
    class="tenant-booking-dialog"
    @close="emit('update:modelValue', false)"
  >
    <el-form label-width="100px">
      <el-form-item label="车辆">
        <span>{{ vehicle?.brand }} {{ vehicle?.modelName }}</span>
      </el-form-item>
      <el-form-item label="取车门店">
        <span>{{ vehicle?.storeName }}</span>
      </el-form-item>
      <el-form-item label="还车门店ID">
        <el-input v-model="form.returnStoreId" placeholder="默认可填当前门店ID" />
      </el-form-item>
      <el-form-item label="取车时间">
        <el-date-picker
          v-model="form.pickupTime"
          type="datetime"
          value-format="YYYY-MM-DDTHH:mm:ss"
          format="YYYY-MM-DD HH:mm:ss"
          popper-class="tenant-booking-datetime-popper"
          placeholder="请选择取车时间"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="还车时间">
        <el-date-picker
          v-model="form.returnTime"
          type="datetime"
          value-format="YYYY-MM-DDTHH:mm:ss"
          format="YYYY-MM-DD HH:mm:ss"
          popper-class="tenant-booking-datetime-popper"
          placeholder="请选择还车时间"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="租赁天数">
        <el-input v-model="form.rentDays" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button class="tenant-booking-dialog__btn tenant-booking-dialog__btn--ghost" @click="emit('update:modelValue', false)">取消</el-button>
      <el-button class="tenant-booking-dialog__btn tenant-booking-dialog__btn--primary" type="primary" @click="submit">提交订单</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createTenantOrder } from '../services/order'

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  vehicle: {
    type: Object,
    default: null
  },
  currentUser: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const form = reactive({
  returnStoreId: '',
  pickupTime: formatDateTimeLocal(new Date(Date.now() + 60 * 60 * 1000)),
  returnTime: formatDateTimeLocal(new Date(Date.now() + 24 * 60 * 60 * 1000)),
  rentDays: 1,
  remark: ''
})

watch(
  () => props.vehicle,
  (vehicle) => {
    form.returnStoreId = vehicle?.storeId || ''
  },
  { immediate: true }
)

function isVehicleRentable(vehicle) {
  return String(vehicle?.status ?? '') === '0'
}

function formatDateTimeLocal(date) {
  const d = date instanceof Date ? date : new Date(date)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

async function submit() {
  if (!props.currentUser?.id || !props.vehicle?.id) {
    ElMessage.error('缺少用户或车辆信息')
    return
  }
  if (!isVehicleRentable(props.vehicle)) {
    ElMessage.warning('当前车辆状态不可租，请选择其他车辆')
    return
  }
  if (!form.pickupTime || !form.returnTime) {
    ElMessage.warning('请先选择取车和还车时间')
    return
  }

  try {
    await createTenantOrder({
      vehicleId: props.vehicle.id,
      pickupStoreId: props.vehicle.storeId,
      returnStoreId: Number(form.returnStoreId),
      pickupTime: form.pickupTime,
      returnTime: form.returnTime,
      rentDays: Number(form.rentDays),
      remark: form.remark
    })
    ElMessage.success('订单创建成功')
    emit('success')
    emit('update:modelValue', false)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '订单创建失败')
  }
}
</script>
