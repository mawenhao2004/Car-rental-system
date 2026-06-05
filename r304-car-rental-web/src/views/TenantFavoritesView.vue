<template>
  <section class="tenant-favorites">
    <header class="tenant-favorites__header">
      <div>
        <p class="staff-page__label">TENANT FAVORITES</p>
        <h1>我的收藏</h1>
      </div>
      <div class="tenant-favorites__header-actions">
        <router-link class="tenant-page__orders-link" to="/tenant">返回首页</router-link>
      </div>
    </header>

    <p v-if="loading" class="tenant-favorites__state">加载中…</p>
    <p v-else-if="loadError" class="tenant-favorites__state tenant-favorites__state--error">{{ loadError }}</p>
    <p v-else-if="!vehicles.length" class="tenant-favorites__state">暂无收藏车辆，去首页挑选心仪车型吧。</p>

    <section v-else class="tenant-grid tenant-favorites__grid">
      <article
        v-for="vehicle in vehicles"
        :key="vehicle.id"
        class="vehicle-card"
        role="button"
        tabindex="0"
        @click="openVehicleDetail(vehicle)"
        @keydown.enter.prevent="openVehicleDetail(vehicle)"
        @keydown.space.prevent="openVehicleDetail(vehicle)"
      >
        <div class="vehicle-card__visual">
          <VehicleImageCarousel :vehicle="vehicle" :default-image="defaultVehicleImage" height="220px" />
          <VehicleFavoriteStar :active="true" @click="handleFavoriteClick(vehicle)" />
          <span class="vehicle-card__badge" :class="statusBadgeClass(vehicle.status)">{{
            statusTextMap[vehicle.status] || '状态未知'
          }}</span>
          <VehicleBrandLogo :brand="vehicle.brand" :brand-logo="vehicle.brandLogo" variant="card" />
        </div>
        <div class="vehicle-card__body">
          <div class="vehicle-card__title">
            <div>
              <p>{{ vehicle.brand }}</p>
              <h3>{{ vehicle.modelName }}</h3>
            </div>
            <strong>¥{{ vehicle.dailyPrice }}/天</strong>
          </div>
          <p class="vehicle-card__store">{{ vehicle.storeName }} · {{ vehicle.address }}</p>
          <div class="vehicle-card__actions vehicle-card__actions--btns" @click.stop>
            <el-button round class="vehicle-card__btn vehicle-card__btn--detail" @click="openVehicleDetail(vehicle)">
              详细信息
            </el-button>
            <el-button round class="vehicle-card__btn vehicle-card__btn--booking" type="primary" @click="openBooking(vehicle)">
              立即预约
            </el-button>
          </div>
        </div>
      </article>
    </section>

    <TenantSiteFooter />

    <LoginDialog v-model="loginVisible" @success="handleLoginSuccess" />
    <RealNameDialog
      v-model="realNameVisible"
      :user-id="currentUser?.id || null"
      @success="handleRealNameSuccess"
    />
    <BookingDialog
      v-model="bookingVisible"
      :vehicle="selectedVehicle"
      :current-user="currentUser"
      @success="handleBookingSuccess"
    />
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import defaultVehicleImage from '../assets/images/default-vehicle.png'
import BookingDialog from '../components/BookingDialog.vue'
import LoginDialog from '../components/LoginDialog.vue'
import RealNameDialog from '../components/RealNameDialog.vue'
import TenantSiteFooter from '../components/TenantSiteFooter.vue'
import VehicleBrandLogo from '../components/VehicleBrandLogo.vue'
import VehicleFavoriteStar from '../components/VehicleFavoriteStar.vue'
import VehicleImageCarousel from '../components/VehicleImageCarousel.vue'
import { fetchTenantFavoriteVehicles, toggleTenantFavorite } from '../services/favorite'
import { vehicleStatusBadgeClass } from '../utils/vehicleStatusBadge'
import { getTenantSession, refreshTenantSession, setTenantSession } from '../services/session'

const router = useRouter()
const vehicles = ref([])
const loading = ref(true)
const loadError = ref('')
const favoriteBusyId = ref(null)
const loginVisible = ref(false)
const realNameVisible = ref(false)
const bookingVisible = ref(false)
const selectedVehicle = ref(null)
const currentUser = ref(getTenantSession())

const statusTextMap = {
  0: '待租',
  1: '已租',
  2: '待调配',
  3: '回港中',
  4: '保养中',
  5: '维修中'
}

function statusBadgeClass(status) {
  return vehicleStatusBadgeClass(status)
}

async function loadFavorites() {
  loading.value = true
  loadError.value = ''
  try {
    const { data } = await fetchTenantFavoriteVehicles()
    vehicles.value = data?.data || []
  } catch (error) {
    vehicles.value = []
    loadError.value = error?.response?.data?.message || '收藏列表加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!getTenantSession()) {
    ElMessage.warning('请先登录后查看收藏')
    router.replace('/tenant')
    return
  }
  currentUser.value = getTenantSession()
  await loadFavorites()
})

async function handleFavoriteClick(vehicle) {
  if (!vehicle?.id || favoriteBusyId.value === vehicle.id) {
    return
  }
  favoriteBusyId.value = vehicle.id
  try {
    const { data } = await toggleTenantFavorite(vehicle.id)
    const favorited = Boolean(data?.data?.favorited)
    if (!favorited) {
      vehicles.value = vehicles.value.filter((item) => item.id !== vehicle.id)
      ElMessage.success('已取消收藏')
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '收藏操作失败')
  } finally {
    favoriteBusyId.value = null
  }
}

function openVehicleDetail(vehicle) {
  router.push({ name: 'tenant-vehicle-detail', params: { id: String(vehicle.id) } })
}

function openBooking(vehicle) {
  if (Number(currentUser.value?.realNameStatus) !== 1) {
    ElMessage.warning('请先完成实名认证后再下单')
    realNameVisible.value = true
    return
  }
  if (String(vehicle?.status ?? '') !== '0') {
    ElMessage.warning('当前车辆状态不可租，请选择其他车辆')
    return
  }
  selectedVehicle.value = vehicle
  bookingVisible.value = true
}

function handleLoginSuccess(user) {
  setTenantSession(user)
  currentUser.value = getTenantSession()
}

function handleRealNameSuccess(user) {
  refreshTenantSession(user)
  currentUser.value = getTenantSession()
}

function handleBookingSuccess() {
  router.push('/tenant/orders')
}
</script>

<style scoped>
.tenant-favorites {
  min-height: 100vh;
  padding: 2rem clamp(1rem, 4vw, 3rem) 3rem;
  background: linear-gradient(180deg, #0a0f1a 0%, #121826 40%, #0d1117 100%);
  color: #e8edf5;
}

.tenant-favorites__header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.tenant-favorites__header h1 {
  margin: 0.25rem 0 0;
  font-size: clamp(1.5rem, 3vw, 2rem);
}

.tenant-favorites__state {
  text-align: center;
  color: rgba(232, 237, 245, 0.75);
  padding: 3rem 1rem;
}

.tenant-favorites__state--error {
  color: #f56c6c;
}

.tenant-favorites__grid {
  margin-top: 0.5rem;
}
</style>
