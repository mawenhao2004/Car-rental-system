<template>
  <el-dialog
    :model-value="modelValue"
    width="520px"
    title="资产调度"
    class="staff-dispatch-dialog"
    @close="emit('update:modelValue', false)"
  >
    <el-form label-width="100px">
      <el-form-item label="车辆">
        <span>{{ vehicle?.brand }} {{ vehicle?.modelName }}</span>
      </el-form-item>
      <el-form-item label="调度动作">
        <el-select v-model="form.action" popper-class="staff-select-dropdown">
          <el-option label="调配到指定门店" value="STAY" />
          <el-option label="标记回港中" value="RETURN" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="form.action === 'STAY'" label="目标门店">
        <el-select
          v-model="form.targetStoreId"
          placeholder="请选择目标门店"
          filterable
          popper-class="staff-select-dropdown"
        >
          <el-option
            v-for="store in stores"
            :key="store.id"
            :label="`${store.storeName}（库存 ${store.vehicleCount || 0}）`"
            :value="store.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item v-else label="说明">
        <span>车辆将被标记为回港中，不需要指定目标门店。</span>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button class="staff-dispatch-dialog__btn staff-dispatch-dialog__btn--ghost" @click="emit('update:modelValue', false)">取消</el-button>
      <el-button class="staff-dispatch-dialog__btn staff-dispatch-dialog__btn--primary" type="primary" @click="submit">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { updateAssetLocation } from '../services/asset'

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  vehicle: {
    type: Object,
    default: null
  },
  stores: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const form = reactive({
  action: 'STAY',
  targetStoreId: null
})

async function submit() {
  if (!props.vehicle?.vehicleId || !props.vehicle?.orderId) {
    ElMessage.error('缺少订单信息，无法调度')
    return
  }
  if (form.action === 'STAY' && !form.targetStoreId) {
    ElMessage.warning('请选择目标门店')
    return
  }

  try {
    const actionText = form.action === 'RETURN' ? '标记回港中' : '调配到指定门店'
    await ElMessageBox.confirm(`确认执行“${actionText}”吗？`, '调度确认', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'staff-dispatch-confirm'
    })

    const targetStore = props.stores.find((item) => item.id === form.targetStoreId) || null

    await updateAssetLocation(props.vehicle.vehicleId, {
      orderId: props.vehicle.orderId,
      action: form.action,
      targetStoreId: form.action === 'STAY' ? Number(form.targetStoreId) : null
    })
    ElMessage.success('调度更新成功')
    emit('success', {
      action: form.action,
      actionText,
      targetStoreId: targetStore?.id || null,
      targetStoreName: targetStore?.storeName || '',
      vehicleId: props.vehicle.vehicleId,
      plateNo: props.vehicle.plateNo,
      brand: props.vehicle.brand,
      modelName: props.vehicle.modelName,
      orderId: props.vehicle.orderId,
      createdAt: new Date().toISOString()
    })
    emit('update:modelValue', false)
  } catch (error) {
    if (error === 'cancel') {
      return
    }
    ElMessage.error(error?.response?.data?.message || '调度更新失败')
  }
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) {
      form.action = 'STAY'
      form.targetStoreId = null
      return
    }
    form.targetStoreId = props.vehicle?.storeId || null
  }
)
</script>
