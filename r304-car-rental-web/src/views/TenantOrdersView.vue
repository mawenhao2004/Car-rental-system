<template>
  <section class="tenant-orders">
    <header class="tenant-orders__header">
      <div>
        <p class="staff-page__label">TENANT CENTER</p>
        <h1>我的订单</h1>
      </div>
      <router-link class="tenant-page__orders-link" to="/tenant">返回首页</router-link>
    </header>

    <div class="admin-page__table">
      <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--tenant-orders">
        <span>订单号</span>
        <span>车辆</span>
        <span>门店</span>
        <span>状态</span>
        <span>应收</span>
        <span>时间</span>
        <span>操作</span>
      </div>
      <div
        v-for="item in orders"
        :key="item.id"
        class="admin-page__table-row admin-page__table-row--tenant-orders"
      >
        <span>{{ item.orderNo }}</span>
        <span>{{ item.vehicleName }}</span>
        <span>{{ item.pickupStoreName }} → {{ item.returnStoreName }}</span>
        <span>
          <el-tag
            class="tenant-orders__order-status-chip"
            :class="orderStatusClass(item)"
            effect="plain"
          >
            {{ displayOrderStatusText(item) }}
          </el-tag>
        </span>
        <span>¥{{ item.payableAmount }}</span>
        <span>{{ item.pickupTime }} 至 {{ item.returnTime }}</span>
        <span class="admin-page__ops tenant-orders__ops">
          <template v-if="item.orderStatus === '0'">
            <el-button type="primary" link @click="payOrder(item.id)">立即支付</el-button>
            <el-button type="danger" link @click="cancelOrder(item)">取消订单</el-button>
          </template>
          <el-button
            v-else-if="canCreateReturnRequest(item)"
            type="primary"
            link
            @click="openReturnDialog(item)"
          >
            申请还车
          </el-button>
          <el-button
            v-else-if="String(item.orderStatus) === '1'"
            type="info"
            link
            disabled
          >
            待取车不可还车
          </el-button>
          <el-button
            v-else-if="canPayPenalty(item)"
            type="danger"
            link
            @click="openPenaltyDialog(item)"
          >
            缴纳罚金（¥{{ item.outstandingPenaltyAmount || 0 }}）
          </el-button>
          <el-tag
            v-else-if="returnRequestMap[item.id]"
            class="tenant-orders__status-chip"
            :class="returnStatusClass(returnRequestMap[item.id])"
            effect="plain"
          >
            {{ returnStatusText(returnRequestMap[item.id]) }}
          </el-tag>
          <span v-else>-</span>
        </span>
      </div>
    </div>

    <TenantSiteFooter />

    <el-dialog
      v-model="payDialogVisible"
      title="选择支付方式"
      width="420px"
      class="tenant-pay-dialog"
      @close="resetPayDialog"
    >
      <el-form label-width="96px">
        <el-form-item label="支付方式">
          <el-radio-group v-model="selectedPayMethod" class="tenant-pay-dialog__methods">
            <el-radio label="alipay">支付宝</el-radio>
            <el-radio label="wechat">微信支付</el-radio>
            <el-radio label="bank">银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="tenant-pay-dialog__btn tenant-pay-dialog__btn--ghost" @click="payDialogVisible = false">
          取消
        </el-button>
        <el-button
          class="tenant-pay-dialog__btn tenant-pay-dialog__btn--primary"
          type="primary"
          :loading="paying"
          @click="confirmPay"
        >
          确认支付
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="returnDialogVisible"
      title="申请还车"
      width="520px"
      class="tenant-pay-dialog"
      @close="resetReturnDialog"
    >
      <el-form label-width="108px">
        <el-form-item label="订单号">
          <span>{{ selectedReturnOrder?.orderNo || '-' }}</span>
        </el-form-item>
        <el-form-item label="还车类型">
          <el-radio-group v-model="returnForm.returnType" class="tenant-pay-dialog__methods">
            <el-radio label="LOCAL">本地还车</el-radio>
            <el-radio label="REMOTE">异地还车</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="returnForm.returnType === 'REMOTE'" label="目标城市">
          <el-input v-model="returnForm.desiredCity" placeholder="例如：南京市" />
        </el-form-item>
        <el-form-item v-if="returnForm.returnType === 'REMOTE'" label="详细地址">
          <el-input v-model="returnForm.desiredAddress" placeholder="例如：雨花台区铁心桥地铁站附近" />
        </el-form-item>
        <el-form-item label="申请说明">
          <el-input v-model="returnForm.tenantRemark" type="textarea" :rows="3" maxlength="200" placeholder="可填写还车时间、车辆状态、异地原因等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="tenant-pay-dialog__btn tenant-pay-dialog__btn--ghost" @click="returnDialogVisible = false">取消</el-button>
        <el-button class="tenant-pay-dialog__btn tenant-pay-dialog__btn--primary" :loading="returnSubmitting" @click="submitReturnRequest">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="penaltyDialogVisible"
      title="缴纳罚金"
      width="420px"
      class="tenant-pay-dialog"
      @close="resetPenaltyDialog"
    >
      <el-form label-width="108px">
        <el-form-item label="订单号">
          <span>{{ selectedPenaltyOrder?.orderNo || '-' }}</span>
        </el-form-item>
        <el-form-item label="待缴金额">
          <span>¥{{ selectedPenaltyOrder?.outstandingPenaltyAmount || 0 }}</span>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-radio-group v-model="selectedPenaltyMethod" class="tenant-pay-dialog__methods">
            <el-radio label="alipay">支付宝</el-radio>
            <el-radio label="wechat">微信支付</el-radio>
            <el-radio label="bank">银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="tenant-pay-dialog__btn tenant-pay-dialog__btn--ghost" @click="penaltyDialogVisible = false">
          取消
        </el-button>
        <el-button
          class="tenant-pay-dialog__btn tenant-pay-dialog__btn--primary"
          :loading="penaltyPaying"
          @click="confirmPenaltyPay"
        >
          确认缴纳
        </el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.tenant-orders__ops {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 0.25rem 0.5rem;
  align-items: center;
}
</style>

<script setup>
import TenantSiteFooter from '../components/TenantSiteFooter.vue'
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  cancelTenantOrder,
  createTenantReturnRequest,
  fetchTenantOrders,
  fetchTenantReturnRequests,
  payTenantOrder,
  payTenantPenalty
} from '../services/order'
import { getTenantSession } from '../services/session'

const router = useRouter()
const orders = ref([])

function tenantUserId() {
  return getTenantSession()?.id
}
const payDialogVisible = ref(false)
const selectedPayMethod = ref('alipay')
const payingOrderId = ref(null)
const paying = ref(false)
const returnDialogVisible = ref(false)
const returnSubmitting = ref(false)
const selectedReturnOrder = ref(null)
const penaltyDialogVisible = ref(false)
const penaltyPaying = ref(false)
const selectedPenaltyOrder = ref(null)
const selectedPenaltyMethod = ref('alipay')
const returnRequests = ref([])
const returnRequestMap = ref({})
const returnForm = ref({
  returnType: 'LOCAL',
  targetStoreId: null,
  desiredCity: '',
  desiredAddress: '',
  tenantRemark: ''
})
const VEHICLE_SYNC_EVENT = 'tenant-vehicles:refresh'
const VEHICLE_SYNC_KEY = 'tenantVehiclesDirtyAt'
const ORDER_SYNC_INTERVAL_MS = 15000
let orderSyncTimer = null

const orderStatusTextMap = {
  0: '待支付',
  1: '待取车',
  2: '租赁中',
  3: '待核验',
  4: '已完成',
  5: '已取消'
}

onMounted(async () => {
  if (!getTenantSession()) {
    ElMessage.warning('请先登录；超过 30 天未使用需重新登录')
    router.replace('/tenant')
    return
  }
  await Promise.all([loadOrders(), loadReturnRequests()])
  orderSyncTimer = window.setInterval(() => {
    if (document.visibilityState === 'visible') {
      void Promise.all([loadOrders(), loadReturnRequests()])
    }
  }, ORDER_SYNC_INTERVAL_MS)
})

onBeforeUnmount(() => {
  if (orderSyncTimer) {
    window.clearInterval(orderSyncTimer)
    orderSyncTimer = null
  }
})

async function loadOrders() {
  try {
    const { data } = await fetchTenantOrders()
    orders.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '订单列表加载失败')
  }
}

async function loadReturnRequests() {
  if (!tenantUserId()) return
  try {
    const { data } = await fetchTenantReturnRequests()
    returnRequests.value = data.data || []
    const map = {}
    for (const item of returnRequests.value) {
      if (!map[item.orderId]) {
        map[item.orderId] = item
      }
    }
    returnRequestMap.value = map
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '还车申请列表加载失败')
  }
}

function payOrder(orderId) {
  payingOrderId.value = orderId
  selectedPayMethod.value = 'alipay'
  payDialogVisible.value = true
}

async function cancelOrder(item) {
  if (!item?.id) {
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定取消订单 ${item.orderNo} 吗？取消后需重新下单。`,
      '取消订单',
      {
        type: 'warning',
        confirmButtonText: '确认取消',
        cancelButtonText: '暂不取消',
        customClass: 'tenant-confirm-dialog',
        modalClass: 'tenant-confirm-dialog-overlay'
      }
    )
  } catch {
    return
  }
  try {
    const { data } = await cancelTenantOrder(item.id)
    ElMessage.success(data?.message || '订单已取消')
    await loadOrders()
    notifyVehicleStatusChanged()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '取消订单失败')
  }
}

function payMethodText(method) {
  if (method === 'wechat') return '微信支付'
  if (method === 'bank') return '银行卡'
  return '支付宝'
}

function resetPayDialog() {
  payingOrderId.value = null
  selectedPayMethod.value = 'alipay'
  paying.value = false
}

function notifyVehicleStatusChanged() {
  const stamp = String(Date.now())
  localStorage.setItem(VEHICLE_SYNC_KEY, stamp)
  window.dispatchEvent(new CustomEvent(VEHICLE_SYNC_EVENT, { detail: stamp }))
}

function canCreateReturnRequest(item) {
  const orderStatus = String(item?.orderStatus ?? '')
  // 仅在“租赁中”允许发起还车申请；待取车/待核验等状态不可申请
  if (orderStatus !== '2') {
    return false
  }
  const req = returnRequestMap.value[item.id]
  if (!req) return true
  return req.status === 'REJECTED'
}

function returnStatusText(request) {
  const status = request?.status
  const pickupStoreName = request?.pickupStoreName || '租车门店'
  const targetStoreName = request?.targetStoreName || '目标门店'
  const map = {
    LOCAL_PENDING_AUDIT: `本地还车待${pickupStoreName}审核`,
    REMOTE_PENDING_ASSIGN: `异地还车待${pickupStoreName}分配承接门店`,
    REMOTE_PENDING_A_AUDIT: `异地还车待${pickupStoreName}审核`,
    REMOTE_PENDING_B_CONFIRM: `异地还车待${targetStoreName}确认`,
    COMPLETED: '已还车',
    REJECTED: '申请已驳回'
  }
  return map[status] || status
}

function returnStatusClass(request) {
  const status = request?.status
  if (status === 'COMPLETED') return 'tenant-orders__status-chip--done'
  if (status === 'REJECTED') return 'tenant-orders__status-chip--reject'
  return 'tenant-orders__status-chip--pending'
}

function displayOrderStatusText(item) {
  const req = returnRequestMap.value[item?.id]
  if (String(item?.orderStatus) === '4') {
    return '已结算完成'
  }
  if (String(item?.orderStatus) === '3') {
    if (Number(item?.outstandingPenaltyAmount || 0) > 0) {
      return '待缴纳罚金'
    }
    if (Number(item?.settlementStatus) === 2) {
      return '待店员结算完成'
    }
  }
  if (req?.status === 'COMPLETED') {
    return '已还车待结算'
  }
  if (req?.status === 'LOCAL_PENDING_AUDIT' || req?.status === 'REMOTE_PENDING_A_AUDIT' || req?.status === 'REMOTE_PENDING_B_CONFIRM') {
    return '还车审核中'
  }
  if (req?.status === 'REMOTE_PENDING_ASSIGN') {
    return '异地门店分配中'
  }
  if (req?.status === 'REJECTED') {
    return '还车申请被驳回'
  }
  return orderStatusTextMap[item?.orderStatus] || item?.orderStatus
}

function orderStatusClass(item) {
  if (String(item?.orderStatus) === '4') return 'tenant-orders__order-status-chip--success'
  if (String(item?.orderStatus) === '3' && Number(item?.outstandingPenaltyAmount || 0) > 0) {
    return 'tenant-orders__order-status-chip--danger'
  }
  if (String(item?.orderStatus) === '3' && Number(item?.settlementStatus) === 2) {
    return 'tenant-orders__order-status-chip--settling'
  }
  const req = returnRequestMap.value[item?.id]
  if (req?.status === 'COMPLETED') return 'tenant-orders__order-status-chip--settling'
  if (req?.status === 'REJECTED') return 'tenant-orders__order-status-chip--danger'
  if (
    req?.status === 'LOCAL_PENDING_AUDIT' ||
    req?.status === 'REMOTE_PENDING_A_AUDIT' ||
    req?.status === 'REMOTE_PENDING_ASSIGN' ||
    req?.status === 'REMOTE_PENDING_B_CONFIRM'
  ) {
    return 'tenant-orders__order-status-chip--review'
  }

  const orderStatus = String(item?.orderStatus ?? '')
  if (orderStatus === '0') return 'tenant-orders__order-status-chip--warn'
  if (orderStatus === '1') return 'tenant-orders__order-status-chip--info'
  if (orderStatus === '2') return 'tenant-orders__order-status-chip--active'
  if (orderStatus === '3') return 'tenant-orders__order-status-chip--review'
  if (orderStatus === '4') return 'tenant-orders__order-status-chip--success'
  if (orderStatus === '5') return 'tenant-orders__order-status-chip--danger'
  return 'tenant-orders__order-status-chip--default'
}

function openReturnDialog(order) {
  selectedReturnOrder.value = order
  returnForm.value = {
    returnType: 'LOCAL',
    targetStoreId: null,
    desiredCity: '',
    desiredAddress: '',
    tenantRemark: ''
  }
  returnDialogVisible.value = true
}

function canPayPenalty(item) {
  return String(item?.orderStatus) === '3' && Number(item?.outstandingPenaltyAmount || 0) > 0
}

function openPenaltyDialog(order) {
  selectedPenaltyOrder.value = order
  selectedPenaltyMethod.value = 'alipay'
  penaltyDialogVisible.value = true
}

function resetPenaltyDialog() {
  selectedPenaltyOrder.value = null
  selectedPenaltyMethod.value = 'alipay'
  penaltyPaying.value = false
}

function resetReturnDialog() {
  selectedReturnOrder.value = null
  returnForm.value = {
    returnType: 'LOCAL',
    targetStoreId: null,
    desiredCity: '',
    desiredAddress: '',
    tenantRemark: ''
  }
  returnSubmitting.value = false
}

async function submitReturnRequest() {
  if (!selectedReturnOrder.value?.id) {
    ElMessage.warning('未找到订单')
    return
  }
  if (
    returnForm.value.returnType === 'REMOTE' &&
    !String(returnForm.value.desiredCity || '').trim() &&
    !String(returnForm.value.desiredAddress || '').trim()
  ) {
    ElMessage.warning('异地还车请填写目标城市或详细地址')
    return
  }
  try {
    returnSubmitting.value = true
    await createTenantReturnRequest(selectedReturnOrder.value.id, {
      returnType: returnForm.value.returnType,
      targetStoreId: null,
      desiredCity: returnForm.value.returnType === 'REMOTE' ? String(returnForm.value.desiredCity || '').trim() : null,
      desiredAddress: returnForm.value.returnType === 'REMOTE' ? String(returnForm.value.desiredAddress || '').trim() : null,
      tenantRemark: returnForm.value.tenantRemark
    })
    ElMessage.success('还车申请已提交，请等待店员审核')
    returnDialogVisible.value = false
    await Promise.all([loadOrders(), loadReturnRequests()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '提交还车申请失败')
  } finally {
    returnSubmitting.value = false
  }
}

async function confirmPay() {
  if (!payingOrderId.value) {
    ElMessage.warning('未找到待支付订单')
    return
  }
  try {
    paying.value = true
    await payTenantOrder(payingOrderId.value, selectedPayMethod.value)
    ElMessage.success(`${payMethodText(selectedPayMethod.value)}支付成功`)
    payDialogVisible.value = false
    notifyVehicleStatusChanged()
    await Promise.all([loadOrders(), loadReturnRequests()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '支付失败')
  } finally {
    paying.value = false
  }
}

async function confirmPenaltyPay() {
  if (!selectedPenaltyOrder.value?.id) {
    ElMessage.warning('未找到待缴罚金订单')
    return
  }
  try {
    penaltyPaying.value = true
    await payTenantPenalty(selectedPenaltyOrder.value.id, {
      paymentMethod: selectedPenaltyMethod.value
    })
    ElMessage.success(`${payMethodText(selectedPenaltyMethod.value)}罚金缴纳成功`)
    penaltyDialogVisible.value = false
    await Promise.all([loadOrders(), loadReturnRequests()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '罚金缴纳失败')
  } finally {
    penaltyPaying.value = false
  }
}
</script>
