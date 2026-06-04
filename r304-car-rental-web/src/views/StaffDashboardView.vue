<template>
  <section class="staff-page">
    <StaffLoginDialog v-if="!staffAuthed" v-model="staffLoginOpen" @success="onStaffLoginSuccess" />

    <template v-else>
    <aside class="staff-page__sidebar">
      <p class="staff-page__label">STAFF CONSOLE</p>
      <h1>门店资产态势</h1>
      <p class="staff-page__intro">
        深色科技风首页接入高德地图 JS API，点击 Marker 即可查看门店库存与车辆列表。
      </p>
      <div v-if="systemMaintenance" class="staff-page__maintenance-tip">
        系统当前处于维护模式。
      </div>

      <div class="staff-page__store-bar">
        <div class="staff-page__store-bar-meta">
          <span class="staff-page__store-home">本店：{{ staffSession?.storeName || '—' }}</span>
          <span class="staff-page__store-user">{{ staffSession?.username }}</span>
        </div>
        <el-select
          v-model="selectedStoreId"
          class="staff-page__store-select"
          filterable
          placeholder="切换查看门店"
            popper-class="staff-select-dropdown"
        >
          <el-option
            v-for="s in stores"
            :key="s.id"
            :label="`${s.storeName}（ID ${s.id}）`"
            :value="s.id"
          />
        </el-select>
        <el-button class="staff-page__logout-btn" size="small" @click="handleStaffLogout">退出登录</el-button>
      </div>
      <div class="staff-page__business-bar">
        <div class="staff-page__business-meta">
          <span>营业状态：{{ storeBusinessStatus?.status === 1 ? '营业中' : '暂停营业' }}</span>
          <small>营业起始：{{ formatBusinessTime(storeBusinessStatus?.businessStartTime) }}</small>
          <small>暂停时间：{{ formatBusinessTime(storeBusinessStatus?.businessPauseTime) }}</small>
        </div>
        <el-button
          class="staff-page__business-toggle-btn"
          :loading="businessStatusUpdating"
          @click="toggleBusinessStatus"
        >
          {{ storeBusinessStatus?.status === 1 ? '暂停营业' : '恢复营业' }}
        </el-button>
      </div>

      <div class="staff-page__toolbar">
        <el-button size="small" :loading="storeSyncBusy" @click="reloadStores({ resetFilters: true })">
          同步数据
        </el-button>
      </div>

      <div class="staff-page__settlement-quick-card">
        <div class="staff-page__settlement-quick-head">
          <span>结算快捷</span>
          <em>待处理 {{ settlementOrders.length }}</em>
        </div>
        <div class="staff-page__settlement-quick-actions">
          <el-button
            size="small"
            class="staff-page__settlement-btn staff-page__settlement-btn--enter"
            :disabled="!settlementOrders.length || !canStaffEnterSettlement(settlementOrders[0])"
            :title="settlementOrders.length ? settlementEnterDisabledTitle(settlementOrders[0]) : '暂无待结算订单'"
            @click="settlementOrders.length && openSettlementDialog(settlementOrders[0])"
          >
            录入结算
          </el-button>
          <el-button
            size="small"
            class="staff-page__settlement-btn staff-page__settlement-btn--finalize"
            :disabled="!settlementOrders.length || !canStaffFinalizeSettlement(settlementOrders[0])"
            :title="settlementOrders.length ? settlementFinalizeDisabledTitle(settlementOrders[0]) : '暂无待结算订单'"
            @click="settlementOrders.length && handleFinalizeSettlement(settlementOrders[0])"
          >
            结算完成
          </el-button>
          <el-button size="small" class="staff-page__export-csv-btn" @click="loadSettlementOrders">刷新列表</el-button>
        </div>
      </div>

      <div class="staff-page__stats">
        <article class="staff-page__stat-card staff-page__stat-card--fleet">
          <span>本店在册车辆</span>
          <strong>{{ storeVehicleCount }}</strong>
        </article>
        <article class="staff-page__stat-card staff-page__stat-card--available">
          <span>待租车辆</span>
          <strong>{{ totalAvailable }}</strong>
        </article>
        <article class="staff-page__stat-card staff-page__stat-card--alerts">
          <span>在租车辆</span>
          <strong>{{ totalRenting }}</strong>
        </article>
        <article class="staff-page__stat-card staff-page__stat-card--returning">
          <span>回港中车辆</span>
          <strong>{{ returningVehicles }}</strong>
        </article>
        <article class="staff-page__stat-card staff-page__stat-card--repair">
          <span>维修车辆</span>
          <strong>{{ repairingVehicles }}</strong>
        </article>
        <article class="staff-page__stat-card staff-page__stat-card--maintain">
          <span>保养车辆</span>
          <strong>{{ maintainVehicles }}</strong>
        </article>
      </div>

      <div v-if="alertStores.length" class="staff-page__alert-panel">
        <p class="staff-page__section-title">运营预警</p>
        <ul>
          <li
            v-for="store in alertStores.slice(0, 4)"
            :key="store.id"
            :class="['staff-page__alert-item', `staff-page__alert-item--${store.alertLevel}`]"
          >
            <strong>{{ store.storeName }}</strong>
            <span>可租 {{ store.availableCount || 0 }} / 库存 {{ store.vehicleCount || 0 }}</span>
          </li>
        </ul>
      </div>

      <div class="staff-page__task-panel">
        <p class="staff-page__section-title">今日调度任务</p>
        <ul v-if="todayTasks.length">
          <li v-for="task in todayTasks.slice(0, 6)" :key="task.taskKey">
            <div>
              <strong>{{ task.title }}</strong>
              <span>{{ task.desc }}</span>
            </div>
            <em :class="`staff-page__priority staff-page__priority--${task.priority}`">{{ task.priorityText }}</em>
          </li>
        </ul>
        <p v-else class="staff-page__task-empty">暂无待处理任务</p>
      </div>

      <div class="staff-page__task-panel">
        <p class="staff-page__section-title">还车申请协同</p>
        <ul v-if="returnTasks.length">
          <li v-for="task in returnTasks.slice(0, 6)" :key="task.id" class="staff-page__return-task-item">
            <div class="staff-page__return-task-main">
              <strong>{{ task.orderNo }} · {{ task.vehicleName }}</strong>
              <span>
                {{ returnTaskStatusText(task.status) }}｜{{ task.pickupStoreName }} ->
                {{ task.targetStoreName || (task.returnType === 'REMOTE' ? '待分配' : task.pickupStoreName) }}
              </span>
              <span v-if="task.status === 'REMOTE_PENDING_ASSIGN'" class="staff-page__task-assign-tip">
                诉求：{{ task.desiredCity || '未填城市' }} {{ task.desiredAddress || '' }}
              </span>
            </div>
            <div
              class="staff-page__return-actions"
              :class="{ 'staff-page__return-actions--assign': task.status === 'REMOTE_PENDING_ASSIGN' }"
            >
              <el-select
                v-if="task.status === 'REMOTE_PENDING_ASSIGN'"
                v-model="returnTaskAssignStoreMap[task.id]"
                size="small"
                placeholder="分配承接门店"
                popper-class="staff-select-dropdown"
                class="staff-page__return-store-select"
              >
                <el-option
                  v-for="s in assignableStoresForTask(task)"
                  :key="`assign-store-${task.id}-${s.id}`"
                  :label="`${s.storeName}${s.city ? `（${s.city}）` : ''}`"
                  :value="s.id"
                />
              </el-select>
              <div class="staff-page__return-action-buttons">
                <el-button
                  size="small"
                  class="staff-page__return-btn staff-page__return-btn--approve"
                  :loading="returnTaskBusyId === task.id"
                  @click="handleReturnTask(task, suggestedAction(task))"
                >
                  {{ suggestedActionLabel(task) }}
                </el-button>
                <el-button
                  size="small"
                  class="staff-page__return-btn staff-page__return-btn--reject"
                  :loading="returnTaskBusyId === task.id"
                  @click="handleReturnTask(task, 'REJECT')"
                >
                  驳回
                </el-button>
              </div>
            </div>
          </li>
        </ul>
        <p v-else class="staff-page__task-empty">暂无待处理还车申请</p>
      </div>

      <div class="staff-page__task-panel">
        <div class="staff-page__log-head">
          <p class="staff-page__section-title">待取车确认</p>
          <el-button
            size="small"
            class="staff-page__export-csv-btn"
            :disabled="!waitPickupOrders.length"
            @click="pickupDialogVisible = true"
          >
            查看并确认（{{ waitPickupOrders.length }}）
          </el-button>
        </div>
        <ul v-if="waitPickupOrders.length">
          <li v-for="order in waitPickupOrders.slice(0, 4)" :key="order.orderId">
            <div>
              <strong>{{ order.orderNo }} · {{ order.vehicleName }}</strong>
              <span>客户 {{ order.userPhone || '-' }}｜预计取车 {{ formatTime(order.pickupTime) }}</span>
            </div>
            <el-button
              size="small"
              class="staff-page__return-btn staff-page__return-btn--approve"
              :loading="pickupConfirmBusyId === order.orderId"
              @click="handlePickupConfirm(order)"
            >
              确认已取车
            </el-button>
          </li>
        </ul>
        <p v-else class="staff-page__task-empty">暂无待确认取车订单</p>
      </div>

      <div class="staff-page__task-panel">
        <div class="staff-page__log-head">
          <p class="staff-page__section-title">待结算订单</p>
          <el-button
            size="small"
            class="staff-page__export-csv-btn"
            :disabled="!settlementOrders.length"
            @click="loadSettlementOrders"
          >
            刷新（{{ settlementOrders.length }}）
          </el-button>
        </div>
        <ul v-if="settlementOrders.length">
          <li v-for="order in settlementOrders.slice(0, 4)" :key="order.orderId">
            <div>
              <strong>{{ order.orderNo }} · {{ order.vehicleName }}</strong>
              <span>
                客户 {{ order.customerPhone || '-' }}｜罚金待缴 ¥{{ order.outstandingAmount || 0 }}｜
                {{ settlementStatusText(order.settlementStatus) }}
              </span>
            </div>
            <div class="staff-page__task-inline-actions">
              <el-button
                size="small"
                class="staff-page__settlement-btn staff-page__settlement-btn--enter"
                :disabled="!canStaffEnterSettlement(order)"
                :title="settlementEnterDisabledTitle(order)"
                :loading="settlementBusyOrderId === order.orderId && settlementSubmitting"
                @click="openSettlementDialog(order)"
              >
                录入结算
              </el-button>
              <el-button
                size="small"
                class="staff-page__settlement-btn staff-page__settlement-btn--finalize"
                :disabled="!canStaffFinalizeSettlement(order)"
                :title="settlementFinalizeDisabledTitle(order)"
                :loading="settlementBusyOrderId === order.orderId && !settlementSubmitting"
                @click="handleFinalizeSettlement(order)"
              >
                结算完成
              </el-button>
            </div>
          </li>
        </ul>
        <p v-else class="staff-page__task-empty">暂无待结算订单</p>
      </div>

      <div v-if="activeStore" class="staff-page__inventory">
        <div class="staff-page__inventory-head">
          <div>
            <p>{{ activeStore.storeName }}</p>
            <span>{{ activeStore.address }}</span>
          </div>
          <el-tag type="success" class="staff-page__inventory-tag">库存 {{ activeStore.vehicleCount }}</el-tag>
        </div>

        <div class="staff-page__filters">
          <el-radio-group v-model="statusFilter" size="small" class="staff-page__status-group">
            <el-radio-button value="ALL">全部</el-radio-button>
            <el-radio-button value="0">待租</el-radio-button>
            <el-radio-button value="1">已租</el-radio-button>
            <el-radio-button value="2">待调配</el-radio-button>
            <el-radio-button value="3">回港中</el-radio-button>
            <el-radio-button value="4">保养中</el-radio-button>
            <el-radio-button value="5">事故待修</el-radio-button>
            <el-radio-button value="6">停运</el-radio-button>
          </el-radio-group>
          <div class="staff-page__quick-filters">
            <el-select
              v-model="brandFilter"
              placeholder="品牌筛选"
              clearable
              popper-class="staff-select-dropdown"
            >
              <el-option label="全部品牌" value="ALL" />
              <el-option
                v-for="brand in brandOptions"
                :key="brand"
                :label="brand"
                :value="brand"
              />
            </el-select>
            <el-input
              v-model="keyword"
              placeholder="搜索车型/车牌"
              clearable
            />
          </div>
        </div>

        <div class="staff-page__inventory-list">
          <article v-for="vehicle in visibleFilteredVehicles" :key="vehicle.vehicleId">
            <div>
              <strong>{{ vehicle.brand }} {{ vehicle.modelName }}</strong>
              <p>{{ vehicle.plateNo }}</p>
            </div>
            <div class="staff-page__inventory-side">
              <span>{{ statusTextMap[vehicle.status] || vehicle.status }}</span>
              <strong>¥{{ vehicle.dailyPrice }}/天</strong>
              <el-button
                v-if="vehicle.orderId"
                link
                type="primary"
                class="staff-page__dispatch-btn"
                :disabled="systemMaintenance || !canDispatchVehicle(vehicle)"
                :title="dispatchActionTitle(vehicle)"
                @click="openDispatch(vehicle)"
              >
                调度
              </el-button>
            </div>
          </article>
          <div v-if="filteredVehicles.length > vehicleListPageSize" class="staff-page__inventory-more">
            <span class="staff-page__inventory-more-text">
              已显示 {{ visibleFilteredVehicles.length }} / {{ filteredVehicles.length }} 台
            </span>
            <el-button
              v-if="visibleFilteredVehicles.length < filteredVehicles.length"
              size="small"
              class="staff-page__export-csv-btn"
              @click="loadMoreVehicles"
            >
              加载更多
            </el-button>
          </div>
          <p v-if="!filteredVehicles.length" class="staff-page__task-empty">当前筛选条件下无车辆</p>
        </div>
      </div>

      <div class="staff-page__log-panel">
        <div class="staff-page__log-head">
          <p class="staff-page__section-title">调度记录</p>
          <el-button
            size="small"
            class="staff-page__export-csv-btn"
            :disabled="!dispatchLogs.length"
            @click="exportDispatchLogs"
          >
            导出CSV
          </el-button>
        </div>
        <ul v-if="dispatchLogs.length">
          <li v-for="item in dispatchLogs.slice(0, 8)" :key="item.id">
            <strong>{{ item.brand }} {{ item.modelName }}（{{ item.plateNo || '-' }}）</strong>
            <span>{{ item.actionText }}{{ item.targetStoreName ? ` -> ${item.targetStoreName}` : '' }}</span>
            <em>{{ formatTime(item.createdAt) }}</em>
          </li>
        </ul>
        <p v-else class="staff-page__task-empty">暂无调度记录</p>
      </div>
    </aside>

    <div class="staff-page__map-shell">
      <div id="staff-amap" class="staff-page__map"></div>
    </div>

    <DispatchDialog
      v-model="dispatchVisible"
      :vehicle="selectedVehicle"
      :stores="stores"
      @success="handleDispatchSuccess"
    />

    <el-dialog
      v-model="pickupDialogVisible"
      title="待取车订单提醒"
      width="680px"
      class="tenant-pay-dialog"
    >
      <div v-if="waitPickupOrders.length" class="staff-pickup-dialog__list">
        <article v-for="order in waitPickupOrders" :key="order.orderId" class="staff-pickup-dialog__item">
          <div>
            <strong>{{ order.orderNo }} · {{ order.vehicleName }}（{{ order.plateNo || '-' }}）</strong>
            <p>客户电话：{{ order.userPhone || '-' }}</p>
            <p>取车时间：{{ formatTime(order.pickupTime) }}</p>
          </div>
          <el-button
            type="primary"
            class="staff-page__pickup-confirm-btn"
            :loading="pickupConfirmBusyId === order.orderId"
            @click="handlePickupConfirm(order)"
          >
            确认客户已取车
          </el-button>
        </article>
      </div>
      <p v-else class="staff-page__task-empty">暂无待确认取车订单</p>
    </el-dialog>

    <el-dialog
      v-model="settlementDialogVisible"
      title="录入还车结算"
      width="760px"
      class="tenant-pay-dialog staff-settlement-dialog"
      @close="resetSettlementDialog"
    >
      <el-form label-width="116px">
        <el-form-item label="订单号">
          <span>{{ settlementTargetOrder?.orderNo || '-' }}</span>
        </el-form-item>
        <el-form-item label="结束里程(km)">
          <el-input v-model="settlementForm.endMileage" placeholder="请输入结束里程" />
        </el-form-item>
        <el-form-item label="损坏金额(元)">
          <el-input v-model="settlementForm.damageAmount" placeholder="如无损坏填 0" />
        </el-form-item>
        <el-form-item label="违章金额(元)">
          <el-input v-model="settlementForm.violationAmount" placeholder="如无违章填 0" />
        </el-form-item>
        <el-form-item label="损坏说明">
          <el-input v-model="settlementForm.damageDesc" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="违章说明">
          <el-input v-model="settlementForm.violationDesc" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="损坏照片">
          <div class="staff-settlement-dialog__upload-row">
            <el-upload :show-file-list="false" :http-request="uploadDamageImage">
              <el-button>上传损坏照片</el-button>
            </el-upload>
            <el-tag v-if="settlementForm.damageImagePath" type="success" effect="dark">已上传</el-tag>
            <span v-else class="staff-page__task-empty">未上传</span>
            <el-button
              v-if="settlementForm.damageImagePath"
              size="small"
              class="staff-settlement-dialog__upload-action staff-settlement-dialog__upload-action--preview"
              @click="previewUploadedImage(settlementForm.damageImagePath)"
            >
              预览
            </el-button>
            <el-button
              v-if="settlementForm.damageImagePath"
              size="small"
              class="staff-settlement-dialog__upload-action staff-settlement-dialog__upload-action--clear"
              @click="clearUploadedImage('damage')"
            >
              清空
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="违章照片">
          <div class="staff-settlement-dialog__upload-row">
            <el-upload :show-file-list="false" :http-request="uploadViolationImage">
              <el-button>上传违章照片</el-button>
            </el-upload>
            <el-tag v-if="settlementForm.violationImagePath" type="success" effect="dark">已上传</el-tag>
            <span v-else class="staff-page__task-empty">未上传</span>
            <el-button
              v-if="settlementForm.violationImagePath"
              size="small"
              class="staff-settlement-dialog__upload-action staff-settlement-dialog__upload-action--preview"
              @click="previewUploadedImage(settlementForm.violationImagePath)"
            >
              预览
            </el-button>
            <el-button
              v-if="settlementForm.violationImagePath"
              size="small"
              class="staff-settlement-dialog__upload-action staff-settlement-dialog__upload-action--clear"
              @click="clearUploadedImage('violation')"
            >
              清空
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="tenant-pay-dialog__btn tenant-pay-dialog__btn--ghost" @click="settlementDialogVisible = false">
          取消
        </el-button>
        <el-button
          class="tenant-pay-dialog__btn tenant-pay-dialog__btn--primary"
          :loading="settlementSubmitting"
          @click="submitSettlementRecord"
        >
          保存结算
        </el-button>
      </template>
    </el-dialog>
    </template>
  </section>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import DispatchDialog from '../components/DispatchDialog.vue'
import StaffLoginDialog from '../components/StaffLoginDialog.vue'
import { staffLogout } from '../services/auth'
import { appendStaffDispatchLog, fetchStaffDispatchLogs } from '../services/dispatchLog'
import {
  confirmStaffOrderPickup,
  fetchStaffSettlements,
  fetchStaffReturnRequests,
  fetchStaffWaitPickupOrders,
  finalizeStaffSettlement,
  processStaffReturnRequest,
  submitStaffSettlement,
  uploadStaffSettlementImage
} from '../services/order'
import {
  clearStaffSession,
  getStaffSession,
  setStaffAuthLostHandler,
  setStaffSession
} from '../services/staffSession'
import {
  fetchStaffStoreBusinessStatus,
  fetchStaffVehicleBrands,
  fetchStoreMapData,
  updateStaffStoreBusinessStatus
} from '../services/store'
import { fetchSystemStatus } from '../services/notice'

const staffAuthed = ref(!!getStaffSession()?.token)
const staffLoginOpen = ref(!staffAuthed.value)
const staffSession = ref(getStaffSession())
const selectedStoreId = ref(getStaffSession()?.storeId ?? null)
const homeStoreId = computed(() => Number(staffSession.value?.storeId || 0))

const stores = ref([])
const staffBrands = ref([])
const homeStore = computed(() => stores.value.find((s) => Number(s.id) === homeStoreId.value) || null)

const activeStore = computed(() => {
  const id = selectedStoreId.value
  if (id == null) return null
  return stores.value.find((s) => s.id === id) || null
})
const amapInstance = ref(null)
const storeSyncBusy = ref(false)
const statusFilter = ref('ALL')
const brandFilter = ref('ALL')
const keyword = ref('')
const vehicleListPageSize = 12
const visibleVehicleCount = ref(vehicleListPageSize)
const amapKey = import.meta.env.VITE_AMAP_JS_KEY || ''
const dispatchVisible = ref(false)
const selectedVehicle = ref(null)
const dispatchLogs = ref([])

function mapDispatchLogItem(item) {
  return {
    ...item,
    createdAt: item.createdAt || item.createTime
  }
}

async function refreshDispatchLogs() {
  if (!homeStoreId.value) {
    dispatchLogs.value = []
    return
  }
  try {
    const { data } = await fetchStaffDispatchLogs()
    dispatchLogs.value = (data.data || []).map(mapDispatchLogItem)
  } catch {
    dispatchLogs.value = []
  }
}

const returnTasks = ref([])
const returnTaskAssignStoreMap = ref({})
const returnTaskBusyId = ref(null)
const waitPickupOrders = ref([])
const pickupConfirmBusyId = ref(null)
const pickupDialogVisible = ref(false)
const pickupDialogPrompted = ref(false)
const settlementOrders = ref([])
const settlementBusyOrderId = ref(null)
const settlementDialogVisible = ref(false)
const settlementSubmitting = ref(false)
const systemMaintenance = ref(false)
const storeBusinessStatus = ref(null)
const businessStatusUpdating = ref(false)
const settlementTargetOrder = ref(null)
const settlementForm = ref({
  endMileage: '',
  damageAmount: 0,
  violationAmount: 0,
  damageDesc: '',
  violationDesc: '',
  damageImagePath: '',
  violationImagePath: ''
})

const statusTextMap = {
  0: '待租',
  1: '已租',
  2: '待调配',
  3: '回港中',
  4: '保养中',
  5: '事故待修',
  6: '停运'
}

const storeVehicleCount = computed(() => (homeStore.value?.vehicles || []).length)

const totalAvailable = computed(() => Number(homeStore.value?.availableCount || 0))

const totalRenting = computed(() =>
  (homeStore.value?.vehicles || []).filter((vehicle) => vehicle.status === '1').length
)

const returningVehicles = computed(() =>
  (homeStore.value?.vehicles || []).filter((vehicle) => vehicle.status === '3').length
)

const repairingVehicles = computed(() =>
  (homeStore.value?.vehicles || []).filter((vehicle) => vehicle.status === '5').length
)

const maintainVehicles = computed(() =>
  (homeStore.value?.vehicles || []).filter((vehicle) => vehicle.status === '4').length
)

const alertStores = computed(() => {
  const item = activeStore.value
  if (!item) return []
  const vehicleCount = Number(item.vehicleCount || 0)
  const availableCount = Number(item.availableCount || 0)
  if (!vehicleCount) return []
  if (availableCount === 0) {
    return [{ ...item, alertLevel: 'critical' }]
  }
  if (availableCount / vehicleCount < 0.2) {
    return [{ ...item, alertLevel: 'warning' }]
  }
  return []
})

const brandOptions = computed(() => staffBrands.value)

const todayTasks = computed(() => {
  const tasks = []
  for (const store of stores.value) {
    const vehicles = store.vehicles || []
    const returning = vehicles.filter((vehicle) => vehicle.status === '3')
    const pendingDispatch = vehicles.filter((vehicle) => vehicle.status === '2')

    if (Number(store.availableCount || 0) === 0) {
      tasks.push({
        taskKey: `${store.id}-empty`,
        title: `${store.storeName} 可租为 0`,
        desc: '建议优先调入待租车辆',
        priority: 'high',
        priorityText: '高'
      })
    }
    if (pendingDispatch.length) {
      tasks.push({
        taskKey: `${store.id}-dispatch`,
        title: `${store.storeName} 待调配 ${pendingDispatch.length} 台`,
        desc: '建议核对门店目标和订单状态',
        priority: 'medium',
        priorityText: '中'
      })
    }
    if (returning.length) {
      tasks.push({
        taskKey: `${store.id}-returning`,
        title: `${store.storeName} 回港中 ${returning.length} 台`,
        desc: '关注预计回港时间并安排车辆整备',
        priority: 'low',
        priorityText: '低'
      })
    }
  }
  return tasks
})

const filteredVehicles = computed(() => {
  if (!activeStore.value?.vehicles) {
    return []
  }
  let list = activeStore.value.vehicles
  if (statusFilter.value !== 'ALL') {
    list = list.filter((vehicle) => vehicle.status === statusFilter.value)
  }
  const brand = brandFilter.value
  if (brand && brand !== 'ALL') {
    list = list.filter((vehicle) => vehicle.brand === brand)
  }
  if (keyword.value.trim()) {
    const key = keyword.value.trim().toLowerCase()
    list = list.filter((vehicle) =>
      `${vehicle.brand} ${vehicle.modelName} ${vehicle.plateNo}`.toLowerCase().includes(key)
    )
  }
  return list
})

const visibleFilteredVehicles = computed(() => filteredVehicles.value.slice(0, visibleVehicleCount.value))

function loadMoreVehicles() {
  visibleVehicleCount.value = Math.min(visibleVehicleCount.value + vehicleListPageSize, filteredVehicles.value.length)
}

watch(selectedStoreId, () => {
  statusFilter.value = 'ALL'
  visibleVehicleCount.value = vehicleListPageSize
})

watch([statusFilter, brandFilter, keyword], () => {
  visibleVehicleCount.value = vehicleListPageSize
})

onMounted(async () => {
  setStaffAuthLostHandler(handleStaffAuthExpiredUi)
  await loadSystemMaintenanceStatus()
  if (staffAuthed.value) {
    if (selectedStoreId.value == null) {
      selectedStoreId.value = getStaffSession()?.storeId ?? null
    }
    refreshDispatchLogs()
    await reloadStores({ resetFilters: true })
    await loadStoreBusinessStatus()
  }
  document.addEventListener('visibilitychange', onVisibilityRefresh)
})

onBeforeUnmount(() => {
  setStaffAuthLostHandler(null)
  document.removeEventListener('visibilitychange', onVisibilityRefresh)
  if (amapInstance.value) {
    amapInstance.value.destroy()
    amapInstance.value = null
  }
})

function onVisibilityRefresh() {
  if (document.visibilityState === 'visible' && staffAuthed.value) {
    void Promise.all([reloadStores({ resetFilters: false }), loadSystemMaintenanceStatus()])
  }
}

async function loadSystemMaintenanceStatus() {
  try {
    const { data } = await fetchSystemStatus()
    systemMaintenance.value = Boolean(data?.data?.maintenance)
  } catch {
    systemMaintenance.value = false
  }
}

async function onStaffLoginSuccess(payload) {
  setStaffSession({
    token: payload.token,
    storeId: payload.storeId,
    storeName: payload.storeName,
    username: payload.username,
    expiresAt: payload.expiresAt
  })
  staffSession.value = getStaffSession()
  staffAuthed.value = true
  staffLoginOpen.value = false
  selectedStoreId.value = payload.storeId
  refreshDispatchLogs()
  await nextTick()
  await reloadStores({ resetFilters: true })
}

function resetStaffUiAfterLogout() {
  staffSession.value = null
  staffAuthed.value = false
  staffLoginOpen.value = true
  stores.value = []
  storeBusinessStatus.value = null
  staffBrands.value = []
  selectedStoreId.value = null
  dispatchLogs.value = []
  if (amapInstance.value) {
    amapInstance.value.destroy()
    amapInstance.value = null
  }
}

/** 401 等：本地 token 已由 http 拦截器清除，仅同步界面 */
function handleStaffAuthExpiredUi() {
  resetStaffUiAfterLogout()
  ElMessage.warning('登录已失效，请重新登录')
}

async function handleStaffLogout() {
  try {
    await staffLogout()
  } catch {
    /* 仍清理本地态 */
  }
  clearStaffSession()
  resetStaffUiAfterLogout()
}

async function reloadStores(options = { resetFilters: true }) {
  if (!getStaffSession()?.token) {
    return
  }
  const resetFilters = options.resetFilters !== false
  storeSyncBusy.value = true
  try {
    const [mapSettled, brandsSettled] = await Promise.allSettled([
      fetchStoreMapData(),
      fetchStaffVehicleBrands()
    ])

    if (mapSettled.status === 'rejected') {
      throw mapSettled.reason
    }
    const mapRes = mapSettled.value
    const newStores = mapRes.data?.data || []

    if (brandsSettled.status === 'fulfilled') {
      staffBrands.value = brandsSettled.value.data?.data || []
    } else {
      staffBrands.value = []
      ElMessage.warning('品牌列表接口异常，已跳过品牌筛选（请检查后端日志或重启服务）')
    }

    const homeId = getStaffSession()?.storeId
    const prevId = selectedStoreId.value
    stores.value = newStores

    if (resetFilters) {
      selectedStoreId.value =
        homeId != null && newStores.some((s) => s.id === homeId) ? homeId : newStores[0]?.id ?? null
    } else if (prevId != null && newStores.some((s) => s.id === prevId)) {
      selectedStoreId.value = prevId
    } else {
      selectedStoreId.value =
        homeId != null && newStores.some((s) => s.id === homeId) ? homeId : newStores[0]?.id ?? null
    }

    if (resetFilters) {
      brandFilter.value = 'ALL'
      keyword.value = ''
    } else if (brandFilter.value !== 'ALL' && !staffBrands.value.includes(brandFilter.value)) {
      brandFilter.value = 'ALL'
    }

    await nextTick()
    await initMap()
    await Promise.all([loadReturnTasks(), loadWaitPickupOrders(), loadSettlementOrders(), loadStoreBusinessStatus()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '门店或品牌数据加载失败')
  } finally {
    storeSyncBusy.value = false
  }
}

async function loadStoreBusinessStatus() {
  if (!getStaffSession()?.token) {
    return
  }
  try {
    const { data } = await fetchStaffStoreBusinessStatus()
    storeBusinessStatus.value = data.data || null
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '营业状态加载失败')
  }
}

async function toggleBusinessStatus() {
  if (!storeBusinessStatus.value) {
    await loadStoreBusinessStatus()
    if (!storeBusinessStatus.value) return
  }
  const nextStatus = Number(storeBusinessStatus.value.status) === 1 ? 0 : 1
  businessStatusUpdating.value = true
  try {
    const { data } = await updateStaffStoreBusinessStatus(nextStatus)
    storeBusinessStatus.value = data.data || storeBusinessStatus.value
    ElMessage.success(nextStatus === 1 ? '已恢复营业' : '已暂停营业')
    await reloadStores({ resetFilters: false })
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '营业状态更新失败')
  } finally {
    businessStatusUpdating.value = false
  }
}

function formatBusinessTime(time) {
  if (!time) return '--:--'
  return formatTime(time)
}

async function loadReturnTasks() {
  if (!getStaffSession()?.token) {
    return
  }
  try {
    const { data } = await fetchStaffReturnRequests()
    returnTasks.value = data.data || []
    const nextAssignMap = {}
    for (const item of returnTasks.value) {
      if (item?.id && item?.targetStoreId) {
        nextAssignMap[item.id] = item.targetStoreId
      }
    }
    returnTaskAssignStoreMap.value = nextAssignMap
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '还车申请加载失败')
  }
}

async function loadWaitPickupOrders() {
  if (!getStaffSession()?.token) {
    return
  }
  try {
    const { data } = await fetchStaffWaitPickupOrders()
    waitPickupOrders.value = data.data || []
    if (waitPickupOrders.value.length && !pickupDialogVisible.value && !pickupDialogPrompted.value) {
      pickupDialogVisible.value = true
      pickupDialogPrompted.value = true
      ElMessage.info(`有 ${waitPickupOrders.value.length} 个待取车订单，请确认客户是否已取车`)
    }
    if (!waitPickupOrders.value.length) {
      pickupDialogPrompted.value = false
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '待取车订单加载失败')
  }
}

async function loadSettlementOrders() {
  if (!getStaffSession()?.token) {
    return
  }
  try {
    const { data } = await fetchStaffSettlements()
    settlementOrders.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '待结算订单加载失败')
  }
}

function returnTaskStatusText(status) {
  const map = {
    LOCAL_PENDING_AUDIT: '本地还车待A店审核',
    REMOTE_PENDING_A_AUDIT: '异地还车待A店审核',
    REMOTE_PENDING_ASSIGN: '异地还车待分配门店',
    REMOTE_PENDING_B_CONFIRM: '异地还车待B店确认'
  }
  return map[status] || status
}

function suggestedAction(task) {
  return task.status === 'REMOTE_PENDING_B_CONFIRM' ? 'CONFIRM' : 'APPROVE'
}

function suggestedActionLabel(task) {
  if (task.status === 'REMOTE_PENDING_B_CONFIRM') return '确认交接'
  if (task.status === 'REMOTE_PENDING_ASSIGN') return '分配并通过'
  return '通过'
}

function assignableStoresForTask(task) {
  const pickupStoreId = Number(task?.pickupStoreId || 0)
  return stores.value.filter((s) => Number(s.id) !== pickupStoreId)
}

async function handleReturnTask(task, action) {
  try {
    const targetStoreId =
      action === 'APPROVE' && task?.status === 'REMOTE_PENDING_ASSIGN'
        ? Number(returnTaskAssignStoreMap.value[task.id] || 0)
        : null
    if (action === 'APPROVE' && task?.status === 'REMOTE_PENDING_ASSIGN' && !targetStoreId) {
      ElMessage.warning('请先分配承接门店')
      return
    }
    returnTaskBusyId.value = task.id
    await processStaffReturnRequest(task.id, {
      action,
      targetStoreId,
      staffRemark: action === 'REJECT' ? '店员驳回申请' : '店员处理完成'
    })
    ElMessage.success('还车申请处理成功')
    await Promise.all([reloadStores({ resetFilters: false }), loadReturnTasks()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '还车申请处理失败')
  } finally {
    returnTaskBusyId.value = null
  }
}

async function handlePickupConfirm(order) {
  try {
    pickupConfirmBusyId.value = order.orderId
    await confirmStaffOrderPickup(order.orderId)
    ElMessage.success(`订单 ${order.orderNo} 已确认取车`)
    await reloadStores({ resetFilters: false })
    if (!waitPickupOrders.value.length) {
      pickupDialogVisible.value = false
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '确认取车失败')
  } finally {
    pickupConfirmBusyId.value = null
  }
}

function settlementStatusText(status) {
  if (Number(status) === 0) return '待缴纳罚金'
  if (Number(status) === 1) return '已结算完成'
  if (Number(status) === 2) return '待店员结算完成'
  if (Number(status) === 3) return '待录入结算'
  return '待处理'
}

/** 仅租金已付(3)或未生成结算单时，需先录入；已可点「结算完成」时关闭录入，避免误改 */
function canStaffFinalizeSettlement(order) {
  const s = Number(order?.settlementStatus)
  const out = Number(order?.outstandingAmount ?? 0)
  return s === 2 && out === 0
}

function canStaffEnterSettlement(order) {
  return !canStaffFinalizeSettlement(order)
}

function settlementEnterDisabledTitle(order) {
  if (canStaffEnterSettlement(order)) return ''
  return '请先点击「结算完成」结束本单'
}

function settlementFinalizeDisabledTitle(order) {
  if (canStaffFinalizeSettlement(order)) return ''
  const s = Number(order?.settlementStatus)
  if (s === 3) return '请先点击「录入结算」并保存'
  const out = Number(order?.outstandingAmount ?? 0)
  if (out > 0) return '请先等待用户缴清罚金'
  if (s === 0) return '罚金缴清后，才可点击结算完成'
  return '暂不可完成结算'
}

function openSettlementDialog(order) {
  settlementTargetOrder.value = order
  settlementForm.value = {
    endMileage: '',
    damageAmount: 0,
    violationAmount: 0,
    damageDesc: '',
    violationDesc: '',
    damageImagePath: '',
    violationImagePath: ''
  }
  settlementDialogVisible.value = true
}

function resetSettlementDialog() {
  settlementTargetOrder.value = null
  settlementSubmitting.value = false
}

async function uploadDamageImage(uploadRequest) {
  try {
    const { data } = await uploadStaffSettlementImage(uploadRequest.file)
    settlementForm.value.damageImagePath = data.data?.url || ''
    ElMessage.success('损坏照片上传成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '损坏照片上传失败')
  }
}

async function uploadViolationImage(uploadRequest) {
  try {
    const { data } = await uploadStaffSettlementImage(uploadRequest.file)
    settlementForm.value.violationImagePath = data.data?.url || ''
    ElMessage.success('违章照片上传成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '违章照片上传失败')
  }
}

function previewUploadedImage(url) {
  if (!url) return
  window.open(url, '_blank', 'noopener,noreferrer')
}

function clearUploadedImage(type) {
  if (type === 'damage') {
    settlementForm.value.damageImagePath = ''
    return
  }
  settlementForm.value.violationImagePath = ''
}

async function submitSettlementRecord() {
  if (!settlementTargetOrder.value?.orderId) {
    ElMessage.warning('未找到待结算订单')
    return
  }
  const endMileage = Number(settlementForm.value.endMileage)
  if (!Number.isFinite(endMileage) || endMileage < 0) {
    ElMessage.warning('请填写有效的还车里程')
    return
  }
  try {
    settlementSubmitting.value = true
    settlementBusyOrderId.value = settlementTargetOrder.value.orderId
    await submitStaffSettlement(settlementTargetOrder.value.orderId, {
      endMileage,
      damageAmount: Number(settlementForm.value.damageAmount || 0),
      violationAmount: Number(settlementForm.value.violationAmount || 0),
      damageDesc: settlementForm.value.damageDesc,
      violationDesc: settlementForm.value.violationDesc,
      damageImagePath: settlementForm.value.damageImagePath,
      violationImagePath: settlementForm.value.violationImagePath
    })
    ElMessage.success('结算信息已保存')
    settlementDialogVisible.value = false
    await Promise.all([reloadStores({ resetFilters: false }), loadSettlementOrders()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '保存结算失败')
  } finally {
    settlementSubmitting.value = false
    settlementBusyOrderId.value = null
  }
}

async function handleFinalizeSettlement(order) {
  try {
    settlementBusyOrderId.value = order.orderId
    await finalizeStaffSettlement(order.orderId)
    ElMessage.success(`订单 ${order.orderNo} 已完成结算`)
    await Promise.all([reloadStores({ resetFilters: false }), loadSettlementOrders()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '结算完成失败')
  } finally {
    settlementBusyOrderId.value = null
  }
}

function parseStoreLngLat(store) {
  const lng = Number(store?.lng)
  const lat = Number(store?.lat)
  if (!Number.isFinite(lng) || !Number.isFinite(lat)) {
    return null
  }
  return [lng, lat]
}

async function initMap() {
  if (!amapKey) {
    ElMessage.warning('未配置 VITE_AMAP_JS_KEY，地图暂不加载')
    return
  }

  await loadAmapScript()

  const container = document.getElementById('staff-amap')
  if (!container) {
    return
  }

  if (amapInstance.value) {
    amapInstance.value.destroy()
    amapInstance.value = null
  }

  const firstValid = stores.value.map(parseStoreLngLat).find(Boolean)
  const defaultCenter = [121.47, 31.23]

  const map = new window.AMap.Map('staff-amap', {
    viewMode: '3D',
    zoom: 7,
    center: firstValid || defaultCenter,
    mapStyle: 'amap://styles/darkblue'
  })

  stores.value.forEach((store) => {
    const position = parseStoreLngLat(store)
    if (!position) {
      return
    }
    const marker = new window.AMap.Marker({
      position,
      title: store.storeName
    })

    marker.on('click', () => {
      selectedStoreId.value = store.id
      statusFilter.value = 'ALL'
      const content = `
        <div class="staff-map-info">
          <strong class="staff-map-info__title">${store.storeName}</strong>
          <p class="staff-map-info__address">${store.address}</p>
          <p class="staff-map-info__meta">库存 ${store.vehicleCount} 台，可租 ${store.availableCount} 台</p>
        </div>
      `
      const infoWindow = new window.AMap.InfoWindow({
        content,
        offset: new window.AMap.Pixel(0, -24)
      })
      infoWindow.open(map, marker.getPosition())
    })

    map.add(marker)
  })

  amapInstance.value = map
}

function loadAmapScript() {
  return new Promise((resolve, reject) => {
    if (window.AMap) {
      resolve()
      return
    }
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${amapKey}`
    script.async = true
    script.onload = resolve
    script.onerror = reject
    document.head.appendChild(script)
  })
}

function openDispatch(vehicle) {
  if (systemMaintenance.value) {
    ElMessage.warning('系统维护中，调度类新增操作暂不可用')
    return
  }
  if (!canDispatchVehicle(vehicle)) {
    ElMessage.warning('仅可调度本店车辆')
    return
  }
  selectedVehicle.value = vehicle
  dispatchVisible.value = true
}

function canDispatchVehicle(vehicle) {
  const resolvedVehicleStoreId = Number(vehicle?.storeId || activeStore.value?.id || 0)
  return homeStoreId.value > 0 && resolvedVehicleStoreId > 0 && homeStoreId.value === resolvedVehicleStoreId
}

function dispatchActionTitle(vehicle) {
  if (systemMaintenance.value) {
    return dispatchDisabledTitle
  }
  if (!canDispatchVehicle(vehicle)) {
    return '仅可调度本店车辆'
  }
  return '调度本店车辆'
}

async function handleDispatchSuccess(payload) {
  await reloadStores({ resetFilters: false })
  const storeId = homeStoreId.value
  if (!storeId) {
    return
  }
  const storeName = stores.value.find((item) => item.id === payload.targetStoreId)?.storeName || payload.targetStoreName
  try {
    await appendStaffDispatchLog({
      vehicleId: payload.vehicleId,
      plateNo: payload.plateNo || '',
      brand: payload.brand || '',
      modelName: payload.modelName || '',
      actionText: payload.actionText || '调度',
      targetStoreId: payload.targetStoreId ?? null,
      targetStoreName: storeName || payload.targetStoreName || '',
      orderId: payload.orderId ?? null
    })
    await refreshDispatchLogs()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '调度记录保存失败')
  }
}

function exportDispatchLogs() {
  if (!dispatchLogs.value.length) {
    ElMessage.warning('暂无可导出的调度记录')
    return
  }
  const header = ['时间', '车辆ID', '车牌', '车型', '调度动作', '目标门店', '订单ID']
  const rows = dispatchLogs.value.map((item) => [
    formatTime(item.createdAt),
    item.vehicleId,
    item.plateNo || '',
    `${item.brand || ''} ${item.modelName || ''}`.trim(),
    item.actionText || '',
    item.targetStoreName || '',
    item.orderId || ''
  ])
  const csv = [header, ...rows]
    .map((row) => row.map((col) => `"${String(col ?? '').replaceAll('"', '""')}"`).join(','))
    .join('\n')

  const blob = new Blob([`\uFEFF${csv}`], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `staff-dispatch-logs-${Date.now()}.csv`
  link.click()
  URL.revokeObjectURL(url)
}

function formatTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '-'
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(
    date.getHours()
  ).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const dispatchDisabledTitle = '系统维护中，调度类新增操作暂不可用'
</script>
