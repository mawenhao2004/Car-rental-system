<template>
  <section class="tenant-page">
    <video class="tenant-page__video" autoplay muted loop playsinline>
      <source :src="resolvedHeroVideo" type="video/mp4" />
    </video>
    <div class="tenant-page__overlay"></div>

    <header class="tenant-page__header">
      <div class="tenant-page__brand" :class="{ 'tenant-page__brand--has-logo': siteBrandLogoUrl }">
        <img
          v-if="siteBrandLogoUrl"
          :src="siteBrandLogoUrl"
          alt="叁零肆租车"
          class="tenant-page__brand-logo"
        />
        <span>304 CAR RENTAL</span>
        <h1>叁零肆租车</h1>
      </div>
      <div class="tenant-page__header-actions">
        <router-link v-if="showTenantOrdersLink" class="tenant-page__orders-link" to="/tenant/orders">
          <span class="tenant-page__orders-icon" aria-hidden="true">🛒</span>
          我的订单
        </router-link>
        <router-link v-if="showTenantOrdersLink" class="tenant-page__orders-link" to="/tenant/favorites">
          <span class="tenant-page__orders-icon" aria-hidden="true">★</span>
          我的收藏
        </router-link>
        <el-button class="tenant-page__login" plain @click="handleLoginClick">
          {{ currentUser ? `${currentUser.nickname || '用户'} / 退出` : '登录 / 注册' }}
        </el-button>
        <el-button
          v-if="currentUser"
          class="tenant-page__login tenant-page__realname-btn"
          plain
          @click="openRealNameDialog"
        >
          {{ Number(currentUser?.realNameStatus) === 1 ? '已实名认证' : '实名认证' }}
        </el-button>
      </div>
    </header>

    <main class="tenant-page__content tenant-vehicle-detail">
      <div v-if="loading" class="tenant-vehicle-detail__state">加载中…</div>
      <div v-else-if="!vehicle" class="tenant-vehicle-detail__state tenant-vehicle-detail__state--miss">
        <p>未找到该车辆。</p>
        <el-button round class="tenant-vehicle-detail__back tenant-vehicle-detail__back--inline" @click="goList">← 返回车辆列表</el-button>
      </div>
      <article v-else class="tenant-vehicle-detail__panel">
        <el-button round class="tenant-vehicle-detail__back tenant-vehicle-detail__back--corner" @click="goList">← 返回车辆列表</el-button>
        <div class="tenant-vehicle-detail__media">
          <VehicleBrandLogo
            class="tenant-vehicle-detail__media-logo"
            :brand="vehicle.brand"
            :brand-logo="vehicle.brandLogo"
            variant="detail"
          />
          <div class="tenant-vehicle-detail__visual">
            <VehicleImageCarousel :vehicle="vehicle" :default-image="defaultVehicleImage" height="100%" />
            <VehicleFavoriteStar
              v-if="vehicle"
              :active="isFavorited"
              @click="handleFavoriteClick"
            />
            <span class="vehicle-card__badge" :class="statusBadgeClass(vehicle.status)">{{
              statusTextMap[vehicle.status] || '状态未知'
            }}</span>
          </div>
        </div>
        <div class="tenant-vehicle-detail__body">
          <div class="tenant-vehicle-detail__head">
            <div class="tenant-vehicle-detail__head-text">
              <p class="tenant-vehicle-detail__brand">{{ vehicle.brand }}</p>
              <h2 class="tenant-vehicle-detail__title">{{ vehicle.modelName }}</h2>
              <p v-if="vehicle.series" class="tenant-vehicle-detail__series">车系 · {{ vehicle.series }}</p>
            </div>
          </div>
          <p class="tenant-vehicle-detail__price">
            <strong>¥{{ vehicle.dailyPrice }}</strong><span>/ 天</span>
          </p>
          <p v-if="vehicle.depositAmount != null" class="tenant-vehicle-detail__deposit">
            押金参考 <strong>¥{{ vehicle.depositAmount }}</strong>
          </p>
          <dl class="tenant-vehicle-detail__specs">
            <div>
              <dt>车牌</dt>
              <dd>{{ vehicle.plateNo || '—' }}</dd>
            </div>
            <div>
              <dt>车辆编号</dt>
              <dd>{{ vehicle.vehicleNo || '—' }}</dd>
            </div>
            <div>
              <dt>配色 / 座位</dt>
              <dd>{{ vehicle.color || '标准配色' }} · {{ vehicle.seatCount ?? '—' }} 座</dd>
            </div>
            <div>
              <dt>能源</dt>
              <dd>{{ vehicle.fuelType || '—' }}</dd>
            </div>
            <div class="tenant-vehicle-detail__specs--wide">
              <dt>当前所在门店</dt>
              <dd>{{ vehicle.storeName }} · {{ vehicle.address }}</dd>
            </div>
            <div v-if="vehicle.remark" class="tenant-vehicle-detail__specs--wide">
              <dt>车辆详细信息</dt>
              <dd class="tenant-vehicle-detail__remark">{{ vehicle.remark }}</dd>
            </div>
          </dl>
          <div class="tenant-vehicle-detail__actions tenant-vehicle-detail__actions--btns" @click.stop>
            <el-button
              round
              class="tenant-vehicle-detail__btn tenant-vehicle-detail__btn--compare"
              :type="isSelected(vehicle.id) ? 'primary' : 'default'"
              @click="toggleVehicle(vehicle)"
            >
              {{ isSelected(vehicle.id) ? '已加入对比' : '加入对比' }}
            </el-button>
            <el-button round class="tenant-vehicle-detail__btn tenant-vehicle-detail__btn--booking" type="primary" @click="openBooking(vehicle)">
              立即预订
            </el-button>
          </div>
        </div>
      </article>
    </main>

    <TenantSiteFooter />

    <CompareBasket
      :basket="basket"
      :compare-count="compareCount"
      @remove="removeVehicle"
      @clear="clearBasket"
      @compare="compareVisible = true"
    />

    <LoginDialog v-model="loginVisible" @success="handleLoginSuccess" />

    <RealNameDialog
      v-model="realNameVisible"
      :user-id="currentUser?.id || null"
      @success="handleRealNameSuccess"
    />

    <CompareDialog v-model="compareVisible" :vehicles="basket" />

    <BookingDialog
      v-model="bookingVisible"
      :vehicle="selectedVehicle"
      :current-user="currentUser"
      @success="handleBookingSuccess"
    />
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import defaultHeroVideo from '../assets/video/home.mp4'
import defaultVehicleImage from '../assets/images/default-vehicle.png'
import CompareBasket from '../components/CompareBasket.vue'
import CompareDialog from '../components/CompareDialog.vue'
import BookingDialog from '../components/BookingDialog.vue'
import LoginDialog from '../components/LoginDialog.vue'
import RealNameDialog from '../components/RealNameDialog.vue'
import TenantSiteFooter from '../components/TenantSiteFooter.vue'
import VehicleImageCarousel from '../components/VehicleImageCarousel.vue'
import VehicleBrandLogo from '../components/VehicleBrandLogo.vue'
import VehicleFavoriteStar from '../components/VehicleFavoriteStar.vue'
import { useCompareBasket } from '../composables/useCompareBasket'
import { fetchTenantFavoriteIds, toggleTenantFavorite } from '../services/favorite'
import { useSiteBrand } from '../composables/useSiteBrand'
import { fetchTenantThemeVideo, fetchTenantVehicle } from '../services/vehicle'
import { vehicleStatusBadgeClass } from '../utils/vehicleStatusBadge'
import { tenantLogout } from '../services/auth'
import { clearTenantSession, getTenantSession, refreshTenantSession, setTenantSession } from '../services/session'

function statusBadgeClass(status) {
  return vehicleStatusBadgeClass(status)
}

const route = useRoute()
const router = useRouter()
const { siteBrandLogoUrl, loadSiteBrand } = useSiteBrand()

const vehicle = ref(null)
const heroVideo = ref('')
const loading = ref(true)
const loginVisible = ref(false)
const compareVisible = ref(false)
const bookingVisible = ref(false)
const realNameVisible = ref(false)
const selectedVehicle = ref(null)
const currentUser = ref(getTenantSession())
const isFavorited = ref(false)
const favoriteBusy = ref(false)
const VEHICLE_DETAIL_POLL_MS = 30_000
let vehicleDetailPollTimer = null

const statusTextMap = {
  0: '待租',
  1: '已租',
  2: '待调配',
  3: '回港中',
  4: '保养中',
  5: '维修中'
}

const showTenantOrdersLink = computed(() => Boolean(currentUser.value))
const resolvedHeroVideo = computed(() => {
  const configured = String(heroVideo.value || '').trim()
  return configured || defaultHeroVideo
})

const {
  basket,
  compareCount,
  isSelected,
  toggleVehicle,
  removeVehicle,
  clearBasket
} = useCompareBasket()

async function load(silent = false) {
  const raw = route.params.id
  const id = Number(raw)
  if (!raw || Number.isNaN(id)) {
    vehicle.value = null
    loading.value = false
    return
  }
  loading.value = true
  try {
    const { data } = await fetchTenantVehicle(id)
    if (!data.success) {
      vehicle.value = null
      if (!silent) {
        ElMessage.warning(data.message || '车辆不存在')
      }
      return
    }
    vehicle.value = data.data || null
    await refreshFavoriteState()
  } catch (error) {
    vehicle.value = null
    if (!silent) {
      ElMessage.error(error?.response?.data?.message || '加载失败')
    }
  } finally {
    loading.value = false
  }
}

async function loadTenantThemeVideo() {
  try {
    const { data } = await fetchTenantThemeVideo()
    heroVideo.value = String(data?.data || '').trim()
  } catch (_error) {
    heroVideo.value = ''
  }
}

async function refreshFavoriteState() {
  if (!currentUser.value?.id || !vehicle.value?.id) {
    isFavorited.value = false
    return
  }
  try {
    const { data } = await fetchTenantFavoriteIds()
    const ids = Array.isArray(data?.data) ? data.data : []
    isFavorited.value = ids.map(Number).includes(Number(vehicle.value.id))
  } catch {
    isFavorited.value = false
  }
}

async function handleFavoriteClick() {
  if (!vehicle.value?.id) {
    return
  }
  if (!currentUser.value?.id) {
    ElMessage.warning('请先注册或登录后再收藏车辆')
    loginVisible.value = true
    return
  }
  if (favoriteBusy.value) {
    return
  }
  favoriteBusy.value = true
  try {
    const { data } = await toggleTenantFavorite(vehicle.value.id)
    isFavorited.value = Boolean(data?.data?.favorited)
    ElMessage.success(data?.message || (isFavorited.value ? '已加入收藏' : '已取消收藏'))
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '收藏操作失败')
  } finally {
    favoriteBusy.value = false
  }
}

onMounted(() => {
  void loadSiteBrand()
  currentUser.value = getTenantSession()
  loadTenantThemeVideo()
  load()
  vehicleDetailPollTimer = window.setInterval(() => {
    load(true)
  }, VEHICLE_DETAIL_POLL_MS)
})

onBeforeUnmount(() => {
  if (vehicleDetailPollTimer != null) {
    window.clearInterval(vehicleDetailPollTimer)
    vehicleDetailPollTimer = null
  }
})

watch(
  () => route.params.id,
  () => {
    load()
  }
)

function goList() {
  router.push('/tenant')
}

async function handleLoginClick() {
  if (currentUser.value) {
    try {
      await tenantLogout()
    } catch {
      // 忽略网络错误
    }
    clearTenantSession()
    currentUser.value = null
    ElMessage.success('已退出登录')
    return
  }
  loginVisible.value = true
}

function handleLoginSuccess(user) {
  setTenantSession(user)
  currentUser.value = getTenantSession()
  void refreshFavoriteState()
}

function handleRealNameSuccess(user) {
  refreshTenantSession(user)
  currentUser.value = getTenantSession()
}

function openRealNameDialog() {
  if (!currentUser.value?.id) {
    ElMessage.warning('请先登录后再进行实名认证')
    loginVisible.value = true
    return
  }
  if (Number(currentUser.value?.realNameStatus) === 1) {
    ElMessage.success('当前账号已完成实名认证')
    return
  }
  realNameVisible.value = true
}

function openBooking(v) {
  if (!currentUser.value?.id) {
    loginVisible.value = true
    ElMessage.warning('请先以租客身份登录后再下单')
    return
  }
  if (Number(currentUser.value?.realNameStatus) !== 1) {
    ElMessage.warning('请先完成实名认证后再下单')
    realNameVisible.value = true
    return
  }
  if (String(v?.status ?? '') !== '0') {
    ElMessage.warning('当前车辆状态不可租，请选择其他车辆')
    return
  }
  selectedVehicle.value = v
  bookingVisible.value = true
}

function handleBookingSuccess() {
  router.push('/tenant/orders')
}
</script>
