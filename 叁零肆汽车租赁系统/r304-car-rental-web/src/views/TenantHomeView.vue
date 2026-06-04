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
        <el-button class="tenant-page__login" plain @click="goPortalHome">
          返回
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

    <main class="tenant-page__content">
      <section class="tenant-hero">
        <p class="tenant-hero__eyebrow">Luxury mobility, built for instant booking.</p>
        <h2>把豪车租赁做成像挑选展品一样流畅。</h2>
        <p class="tenant-hero__desc">
          全屏视频首页配合透明登录入口，手机号登录即注册；喜欢的车辆可先加入对比，再直接完成下单。
        </p>
      </section>

      <section class="tenant-filters">
        <div class="tenant-filters__search">
          <el-autocomplete
            v-model="searchKeywordInput"
            :fetch-suggestions="querySearchKeywordSuggestions"
            placeholder="输入品牌 / 车型 / 车系 / 门店关键词搜索"
            clearable
            trigger-on-focus
            popper-class="tenant-select-dropdown"
            @keyup.enter="applySearchKeyword"
            @clear="clearSearchKeyword"
            @select="handleSearchKeywordSelect"
          >
            <template #append>
              <el-button :icon="Search" @click="applySearchKeyword" />
            </template>
          </el-autocomplete>
        </div>
        <div class="tenant-filters__row">
          <el-select v-model="selectedBrand" popper-class="tenant-select-dropdown">
            <el-option v-for="item in brandOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-model="selectedFuelType" popper-class="tenant-select-dropdown">
            <el-option v-for="item in fuelFilterOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <div class="tenant-filters__price">
            <el-select v-model="selectedPriceUnit" popper-class="tenant-select-dropdown">
              <el-option label="按小时" value="HOUR" />
              <el-option label="按天" value="DAY" />
              <el-option label="按月" value="MONTH" />
            </el-select>
            <el-input-number v-model="priceMin" :min="0" :precision="0" controls-position="right" placeholder="最低" />
            <span>~</span>
            <el-input-number
              v-model="priceMax"
              :min="0"
              :precision="0"
              controls-position="right"
              placeholder="不限"
              clearable
            />
          </div>
          <el-button class="tenant-filters__reset" @click="resetFilters">重置筛选</el-button>
        </div>
        <p class="tenant-filters__summary">
          <template v-if="vehiclesLoading">车辆列表加载中…</template>
          <template v-else-if="vehiclesLoadError">{{ vehiclesLoadError }}</template>
          <template v-else>当前匹配 {{ filteredVehicles.length }} 台车辆</template>
        </p>
      </section>

      <section class="tenant-grid">
        <div v-if="vehiclesLoading" class="tenant-filters__empty">正在加载车辆，请稍候…</div>
        <template v-else>
        <article
          v-for="vehicle in filteredVehicles"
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
            <VehicleFavoriteStar
              :active="isFavorited(vehicle.id)"
              @click="handleFavoriteClick(vehicle)"
            />
            <span class="vehicle-card__badge" :class="statusBadgeClass(vehicle.status)">{{
              statusTextMap[vehicle.status] || '状态未知'
            }}</span>
            <span v-if="isNewVehicle(vehicle)" class="vehicle-card__new-badge">新</span>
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
            <p class="vehicle-card__deposit-line">
              押金 <strong>¥{{ Number(vehicle.depositAmount ?? 0) }}</strong>
            </p>
            <p class="vehicle-card__meta">
              {{ vehicle.color || '标准配色' }} · {{ vehicle.seatCount || '-' }}座 · {{ vehicle.fuelType || '燃油' }}
            </p>
            <p class="vehicle-card__store">{{ vehicle.storeName }} · {{ vehicle.address }}</p>
            <p v-if="vehicle.remark" class="vehicle-card__remark">
              详细信息：{{ vehicle.remark }}
            </p>
            <div class="vehicle-card__actions vehicle-card__actions--btns" @click.stop>
              <el-button round class="vehicle-card__btn vehicle-card__btn--detail" @click="openVehicleDetail(vehicle)">
                详细信息
              </el-button>
              <el-button round class="vehicle-card__btn vehicle-card__btn--booking" type="primary" @click="openBooking(vehicle)">
                立即预约
              </el-button>
              <el-button
                round
                class="vehicle-card__btn vehicle-card__btn--compare"
                :type="isSelected(vehicle.id) ? 'primary' : 'default'"
                @click="toggleVehicle(vehicle)"
              >
                {{ isSelected(vehicle.id) ? '已加入对比' : '加入对比' }}
              </el-button>
            </div>
          </div>
        </article>
        <div v-if="!filteredVehicles.length" class="tenant-filters__empty">
          {{ vehicles.length ? '暂无符合条件的车辆，请调整筛选条件或点击「重置筛选」。' : '暂无车辆数据，请确认后端已启动并重试。' }}
        </div>
        </template>
      </section>
    </main>

    <TenantSiteFooter />

    <CompareBasket
      :basket="basket"
      :compare-count="compareCount"
      @remove="removeVehicle"
      @clear="clearBasket"
      @compare="compareVisible = true"
    />

    <LoginDialog
      v-model="loginVisible"
      @success="handleLoginSuccess"
    />

    <RealNameDialog
      v-model="realNameVisible"
      :user-id="currentUser?.id || null"
      @success="handleRealNameSuccess"
    />

    <CompareDialog
      v-model="compareVisible"
      :vehicles="basket"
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
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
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
import { fetchTenantThemeVideo, fetchTenantVehicles } from '../services/vehicle'
import { vehicleStatusBadgeClass } from '../utils/vehicleStatusBadge'
import { buildVehicleFuelFilterOptions } from '../utils/vehicleFuel'
import { tenantLogout } from '../services/auth'
import { clearTenantSession, getTenantSession, refreshTenantSession, setTenantSession } from '../services/session'

function statusBadgeClass(status) {
  return vehicleStatusBadgeClass(status)
}

const router = useRouter()
const { siteBrandLogoUrl, loadSiteBrand } = useSiteBrand()
const vehicles = ref([])
const vehiclesLoading = ref(false)
const vehiclesLoadError = ref('')
const heroVideo = ref('')
const loginVisible = ref(false)
const currentUser = ref(getTenantSession())
const showTenantOrdersLink = computed(() => Boolean(currentUser.value))
const compareVisible = ref(false)
const bookingVisible = ref(false)
const realNameVisible = ref(false)
const selectedVehicle = ref(null)
const favoriteIds = ref(new Set())
const favoriteBusyId = ref(null)
const searchKeywordInput = ref('')
const searchKeyword = ref('')
const selectedBrand = ref('ALL')
const selectedFuelType = ref('ALL')
const selectedPriceUnit = ref('DAY')
const priceMin = ref(0)
const priceMax = ref(null)
const VEHICLE_SYNC_EVENT = 'tenant-vehicles:refresh'
const VEHICLE_SYNC_KEY = 'tenantVehiclesDirtyAt'
const NEW_VEHICLE_WINDOW_DAYS = 7

const statusTextMap = {
  0: '待租',
  1: '已租',
  2: '待调配',
  3: '回港中',
  4: '保养中',
  5: '维修中'
}

const fuelFilterOptions = computed(() => buildVehicleFuelFilterOptions(vehicles.value))

const {
  basket,
  compareCount,
  isSelected,
  toggleVehicle,
  removeVehicle,
  clearBasket
} = useCompareBasket()

const brandOptions = computed(() => {
  const brands = new Set(vehicles.value.map((vehicle) => vehicle.brand).filter(Boolean))
  return [{ label: '全部品牌', value: 'ALL' }, ...Array.from(brands).map((brand) => ({ label: brand, value: brand }))]
})

const searchSuggestOptions = computed(() => {
  const values = new Set()
  for (const vehicle of vehicles.value || []) {
    ;[vehicle.brand, vehicle.modelName, vehicle.series, vehicle.storeName]
      .map((x) => String(x || '').trim())
      .filter(Boolean)
      .forEach((x) => values.add(x))
  }
  return Array.from(values).map((value) => ({ value }))
})

/** 与管理员端同步：定时拉取列表；静默失败避免每轮弹窗 */
const VEHICLE_LIST_POLL_MS = 30_000
let vehicleListPollTimer = null

const resolvedHeroVideo = computed(() => {
  const configured = String(heroVideo.value || '').trim()
  return configured || defaultHeroVideo
})

function extractRequestErrorMessage(error) {
  const body = error?.response?.data
  if (body && typeof body === 'object' && body.message) {
    return body.message
  }
  if (typeof body === 'string' && body.trim()) {
    return body.length > 240 ? `${body.slice(0, 240)}…` : body
  }
  return error?.message || '车辆列表加载失败'
}

async function loadTenantVehicles(silent = false) {
  if (!silent) {
    vehiclesLoading.value = true
    vehiclesLoadError.value = ''
  }
  try {
    const { data } = await fetchTenantVehicles()
    if (!data?.success) {
      throw new Error(data?.message || '车辆列表加载失败')
    }
    vehicles.value = Array.isArray(data.data) ? data.data : []
    if (!silent && !vehicles.value.length) {
      vehiclesLoadError.value = '当前没有可展示的车辆，请检查数据库或联系管理员'
    }
  } catch (error) {
    vehicles.value = []
    const message = extractRequestErrorMessage(error)
    vehiclesLoadError.value = message
    if (!silent) {
      ElMessage.error(message)
    }
  } finally {
    if (!silent) {
      vehiclesLoading.value = false
    }
  }
}

async function loadTenantThemeVideo(silent = false) {
  try {
    const { data } = await fetchTenantThemeVideo()
    heroVideo.value = String(data?.data || '').trim()
  } catch (error) {
    if (!silent) {
      ElMessage.warning(error?.response?.data?.message || '背景视频配置加载失败，已使用默认背景')
    }
  }
}

const filteredVehicles = computed(() => {
  return vehicles.value.filter((vehicle) => {
    const keyword = searchKeyword.value.trim().toLowerCase()
    const brand = String(vehicle.brand || '')
    const modelName = String(vehicle.modelName || '')
    const series = String(vehicle.series || '')
    const store = String(vehicle.storeName || '')
    const fuelType = String(vehicle.fuelType || '').trim()
    const unitPrice = getPriceByUnit(Number(vehicle.dailyPrice || 0), selectedPriceUnit.value)

    const matchKeyword = !keyword || [brand, modelName, series, store].some((text) => text.toLowerCase().includes(keyword))
    const matchBrand = selectedBrand.value === 'ALL' || brand === selectedBrand.value
    const matchFuelType = selectedFuelType.value === 'ALL' || fuelType === selectedFuelType.value
    const minPrice = Number(priceMin.value || 0)
    const maxPriceValue = priceMax.value
    const hasMaxPrice = maxPriceValue != null && maxPriceValue !== '' && Number.isFinite(Number(maxPriceValue))
    const matchPrice = unitPrice >= minPrice && (!hasMaxPrice || unitPrice <= Number(maxPriceValue))
    return matchKeyword && matchBrand && matchFuelType && matchPrice
  })
})

onMounted(() => {
  void loadSiteBrand()
  currentUser.value = getTenantSession()
  void loadFavoriteIds()
  loadTenantThemeVideo(true)
  loadTenantVehicles(false)
  vehicleListPollTimer = window.setInterval(() => {
    loadTenantVehicles(true)
  }, VEHICLE_LIST_POLL_MS)
  window.addEventListener('storage', handleVehicleSyncStorage)
  window.addEventListener(VEHICLE_SYNC_EVENT, handleVehicleSyncEvent)
  document.addEventListener('visibilitychange', handleVisibilityRefresh)
  window.addEventListener('focus', handleWindowFocusRefresh)
})

onUnmounted(() => {
  if (vehicleListPollTimer != null) {
    window.clearInterval(vehicleListPollTimer)
    vehicleListPollTimer = null
  }
  window.removeEventListener('storage', handleVehicleSyncStorage)
  window.removeEventListener(VEHICLE_SYNC_EVENT, handleVehicleSyncEvent)
  document.removeEventListener('visibilitychange', handleVisibilityRefresh)
  window.removeEventListener('focus', handleWindowFocusRefresh)
})

function handleVehicleSyncStorage(event) {
  if (event.key === VEHICLE_SYNC_KEY) {
    loadTenantVehicles(true)
  }
}

function handleVehicleSyncEvent() {
  loadTenantVehicles(true)
}

function handleVisibilityRefresh() {
  if (document.visibilityState === 'visible') {
    loadTenantVehicles(true)
  }
}

function handleWindowFocusRefresh() {
  loadTenantVehicles(true)
}

function resetFilters() {
  searchKeywordInput.value = ''
  searchKeyword.value = ''
  selectedBrand.value = 'ALL'
  selectedFuelType.value = 'ALL'
  selectedPriceUnit.value = 'DAY'
  priceMin.value = 0
  priceMax.value = null
}

function applySearchKeyword() {
  searchKeyword.value = searchKeywordInput.value.trim()
}

function querySearchKeywordSuggestions(queryString, cb) {
  const keyword = String(queryString || '').trim().toLowerCase()
  if (!keyword) {
    cb(searchSuggestOptions.value.slice(0, 12))
    return
  }
  const options = searchSuggestOptions.value
    .filter((item) => item.value.toLowerCase().includes(keyword))
    .slice(0, 12)
  cb(options)
}

function handleSearchKeywordSelect(item) {
  searchKeywordInput.value = String(item?.value || '').trim()
  applySearchKeyword()
}

function clearSearchKeyword() {
  searchKeywordInput.value = ''
  searchKeyword.value = ''
}

async function loadFavoriteIds() {
  if (!currentUser.value?.id) {
    favoriteIds.value = new Set()
    return
  }
  try {
    const { data } = await fetchTenantFavoriteIds()
    const ids = Array.isArray(data?.data) ? data.data : []
    favoriteIds.value = new Set(ids.map((id) => Number(id)).filter((id) => Number.isFinite(id)))
  } catch {
    favoriteIds.value = new Set()
  }
}

function isFavorited(vehicleId) {
  return favoriteIds.value.has(Number(vehicleId))
}

async function handleFavoriteClick(vehicle) {
  if (!vehicle?.id) {
    return
  }
  if (!currentUser.value?.id) {
    ElMessage.warning('请先注册或登录后再收藏车辆')
    loginVisible.value = true
    return
  }
  if (favoriteBusyId.value === vehicle.id) {
    return
  }
  favoriteBusyId.value = vehicle.id
  try {
    const { data } = await toggleTenantFavorite(vehicle.id)
    const favorited = Boolean(data?.data?.favorited)
    const next = new Set(favoriteIds.value)
    if (favorited) {
      next.add(Number(vehicle.id))
    } else {
      next.delete(Number(vehicle.id))
    }
    favoriteIds.value = next
    ElMessage.success(data?.message || (favorited ? '已加入收藏' : '已取消收藏'))
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '收藏操作失败')
  } finally {
    favoriteBusyId.value = null
  }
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
    favoriteIds.value = new Set()
    ElMessage.success('已退出登录')
    return
  }
  loginVisible.value = true
}

function handleLoginSuccess(user) {
  setTenantSession(user)
  currentUser.value = getTenantSession()
  void loadFavoriteIds()
}

function goPortalHome() {
  router.push('/')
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

function openVehicleDetail(vehicle) {
  router.push({ name: 'tenant-vehicle-detail', params: { id: String(vehicle.id) } })
}

function openBooking(vehicle) {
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
  if (String(vehicle?.status ?? '') !== '0') {
    ElMessage.warning('当前车辆状态不可租，请选择其他车辆')
    return
  }
  selectedVehicle.value = vehicle
  bookingVisible.value = true
}

function handleBookingSuccess() {
  router.push('/tenant/orders')
}

function getPriceByUnit(dailyPrice, unit) {
  if (unit === 'HOUR') return Number((dailyPrice / 24).toFixed(2))
  if (unit === 'MONTH') return Number((dailyPrice * 30).toFixed(2))
  return dailyPrice
}

function isNewVehicle(vehicle) {
  const raw = vehicle?.createTime
  if (!raw) return false
  const t = new Date(raw).getTime()
  if (Number.isNaN(t)) return false
  return Date.now() - t <= NEW_VEHICLE_WINDOW_DAYS * 24 * 60 * 60 * 1000
}
</script>
