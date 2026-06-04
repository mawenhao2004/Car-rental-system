<template>
  <el-dialog
    :model-value="modelValue"
    width="640px"
    :title="dialogTitle"
    class="admin-store-dialog admin-store-close-dialog"
    @update:model-value="emit('update:modelValue', $event)"
    @closed="resetState"
  >
    <div v-if="loading" class="admin-store-close-dialog__state">正在检查关店条件…</div>
    <div v-else-if="preview" class="admin-store-close-dialog__body">
      <el-alert
        v-if="preview.alreadyClosed"
        type="info"
        :closable="false"
        show-icon
        title="该门店已永久关闭"
        :description="closedSummary"
        class="admin-store-close-dialog__alert"
      />
      <template v-else>
        <p class="admin-store-close-dialog__intro">
          永久关闭后：租客无法选择该店下单，店员无法登录；历史订单与财务记录保留。
        </p>
        <ul v-if="preview.blockers?.length" class="admin-store-close-dialog__blockers">
          <li v-for="(item, index) in preview.blockers" :key="index">{{ item }}</li>
        </ul>
        <dl class="admin-store-close-dialog__stats">
          <div><dt>未完结订单</dt><dd>{{ preview.activeOrderCount }} 笔</dd></div>
          <div><dt>已租车辆</dt><dd>{{ preview.rentedVehicleCount }} 台</dd></div>
          <div><dt>进行中还车申请</dt><dd>{{ preview.pendingReturnCount }} 条</dd></div>
          <div><dt>店内车辆</dt><dd>{{ preview.vehicleCount }} 台（待租 {{ preview.availableVehicleCount }}）</dd></div>
          <div v-if="preview.staffUsername"><dt>店员账号</dt><dd>{{ preview.staffUsername }}</dd></div>
        </dl>
        <el-form v-if="preview.canClose" label-width="120px" class="admin-store-close-dialog__form">
          <el-form-item label="关店原因" required>
            <el-input
              v-model="reason"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="例如：合同到期、场地退租、业务调整"
            />
          </el-form-item>
          <el-form-item
            v-if="preview.availableVehicleCount > 0"
            label="待租车辆调入"
            required
          >
            <el-select
              v-model="transferStoreId"
              placeholder="选择接收门店"
              style="width: 100%"
              popper-class="r304-select-dropdown"
            >
              <el-option
                v-for="store in preview.transferTargetStores || []"
                :key="store.id"
                :label="`${store.storeName}（${store.city || '—'}）`"
                :value="store.id"
              />
            </el-select>
            <p class="admin-store-staff-hint admin-store-close-dialog__hint">
              将把 {{ preview.availableVehicleCount }} 台待租车辆调至所选门店（已租/维保车辆不移动）。
            </p>
          </el-form-item>
          <el-form-item label="店员账号">
            <el-checkbox v-model="disableStaff" class="admin-store-close-dialog__checkbox">
              同时禁用该店店员登录
            </el-checkbox>
          </el-form-item>
        </el-form>
        <el-alert
          v-else
          type="warning"
          :closable="false"
          show-icon
          title="暂不满足关店条件"
          description="请先处理上方阻塞项后再试。"
          class="admin-store-close-dialog__alert"
        />
      </template>
    </div>

    <template #footer>
      <el-button class="admin-store-dialog__btn admin-store-dialog__btn--ghost" @click="emit('update:modelValue', false)">
        取消
      </el-button>
      <el-button
        v-if="preview?.alreadyClosed"
        class="admin-store-dialog__btn admin-store-dialog__btn--primary"
        type="primary"
        :loading="submitting"
        @click="handleReopen"
      >
        重新开业
      </el-button>
      <el-button
        v-else-if="preview?.canClose"
        class="admin-store-dialog__btn admin-store-dialog__btn--danger"
        type="danger"
        :loading="submitting"
        @click="handleClose"
      >
        确认永久关闭
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { closeAdminStore, fetchAdminStoreClosePreview, reopenAdminStore } from '../services/admin'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  store: { type: Object, default: null }
})

const emit = defineEmits(['update:modelValue', 'success'])

const loading = ref(false)
const submitting = ref(false)
const preview = ref(null)
const reason = ref('')
const transferStoreId = ref(null)
const disableStaff = ref(true)

const dialogTitle = computed(() => {
  const name = props.store?.storeName || '门店'
  return preview.value?.alreadyClosed ? `${name} · 已关闭` : `${name} · 永久关闭`
})

const closedSummary = computed(() => {
  if (!preview.value?.closedAt) {
    return preview.value?.closeReason || '—'
  }
  return `${preview.value.closeReason || '无'}（${preview.value.closedAt}）`
})

watch(
  () => props.modelValue,
  (visible) => {
    if (visible && props.store?.id) {
      void loadPreview()
    }
  }
)

async function loadPreview() {
  loading.value = true
  preview.value = null
  reason.value = ''
  transferStoreId.value = null
  disableStaff.value = true
  try {
    const { data } = await fetchAdminStoreClosePreview(props.store.id)
    preview.value = data.data || null
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '关店检查失败')
    emit('update:modelValue', false)
  } finally {
    loading.value = false
  }
}

function resetState() {
  preview.value = null
  reason.value = ''
  transferStoreId.value = null
}

async function handleClose() {
  const trimmed = reason.value.trim()
  if (!trimmed) {
    ElMessage.warning('请填写关店原因')
    return
  }
  if (preview.value?.availableVehicleCount > 0 && !transferStoreId.value) {
    ElMessage.warning('请选择待租车辆的接收门店')
    return
  }
  try {
    await ElMessageBox.confirm(
      '永久关闭后租客无法在该店下单，且默认禁用店员登录。确定继续？',
      '确认关店',
      { type: 'warning', confirmButtonText: '确认关闭', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  submitting.value = true
  try {
    const { data } = await closeAdminStore(props.store.id, {
      reason: trimmed,
      transferVehicleToStoreId: transferStoreId.value || null,
      disableStaff: disableStaff.value
    })
    ElMessage.success(data?.message || '门店已永久关闭')
    emit('update:modelValue', false)
    emit('success')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '关店失败')
  } finally {
    submitting.value = false
  }
}

async function handleReopen() {
  try {
    await ElMessageBox.confirm('重新开业后门店将恢复为营业状态，租客可再次选店。', '重新开业', {
      type: 'info',
      confirmButtonText: '确认开业',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  submitting.value = true
  try {
    const { data } = await reopenAdminStore(props.store.id)
    ElMessage.success(data?.message || '门店已重新开业')
    emit('update:modelValue', false)
    emit('success')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '重新开业失败')
  } finally {
    submitting.value = false
  }
}
</script>
