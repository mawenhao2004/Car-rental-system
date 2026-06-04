<template>
  <section class="store-detail-page">
    <AdminLoginDialog
      v-if="!adminAuthed"
      v-model="adminLoginOpen"
      @success="onAdminLoginSuccess"
    />
    <template v-else>
      <header class="store-detail-page__hero">
        <div>
          <p class="store-detail-page__label">STORE WORKSPACE</p>
          <h1>{{ storeTitle }}</h1>
          <span class="store-detail-page__sub">{{ storeSubtitle }}</span>
        </div>
        <div class="store-detail-page__actions">
          <el-button class="store-detail-page__ghost" @click="goBackToStores">← 返回门店列表</el-button>
        </div>
      </header>
      <el-button class="store-detail-page__floating-back" @click="goBackToStores">
        返回门店列表
      </el-button>
      <el-button class="store-detail-page__floating-export" type="primary" @click="exportCurrentStoreFinance">
        导出财务 Excel
      </el-button>

      <div v-if="loadError" class="store-detail-page__error">{{ loadError }}</div>

      <template v-else>
        <section v-if="detail" class="store-detail-page__stats">
          <article>
            <span>在店车辆</span>
            <strong>{{ detail.totalVehicles || 0 }}</strong>
          </article>
          <article>
            <span>待租</span>
            <strong>{{ detail.availableVehicles || 0 }}</strong>
          </article>
          <article>
            <span>租赁中</span>
            <strong>{{ detail.rentingVehicles || 0 }}</strong>
          </article>
          <article>
            <span>待调配 / 回港</span>
            <strong>{{ (detail.dispatchVehicles || 0) + (detail.returningVehicles || 0) }}</strong>
          </article>
          <article class="store-detail-page__stats-wide">
            <span>近30日实收（还车门店口径）</span>
            <strong>¥{{ formatMoney(detail.recentReceivedAmount) }}</strong>
          </article>
          <article>
            <span>近30日订单数</span>
            <strong>{{ detail.recentOrderCount || 0 }}</strong>
          </article>
        </section>

        <section v-if="storeRevenueSummary" class="store-detail-page__panel">
          <h3>核算摘要</h3>
          <div class="store-detail-page__table">
            <div class="store-detail-page__row store-detail-page__row--head">
              <span>租金收入</span>
              <span>罚金</span>
              <span>押金规模</span>
              <span>总实收</span>
              <span>待收</span>
            </div>
            <div class="store-detail-page__row">
              <span>¥{{ formatMoney(storeRevenueSummary.rentIncome) }}</span>
              <span>¥{{ formatMoney(storeRevenueSummary.penaltyIncome) }}</span>
              <span>¥{{ formatMoney(storeRevenueSummary.depositAmount) }}</span>
              <span>¥{{ formatMoney(storeRevenueSummary.totalReceivedAmount) }}</span>
              <span>¥{{ formatMoney(storeRevenueSummary.outstandingAmount) }}</span>
            </div>
          </div>
        </section>

        <section class="store-detail-page__panel">
          <h3>营业状态日志</h3>
          <p class="store-detail-page__hint">店员在店员端切换营业/暂停时写入，便于追溯门店现场节奏。</p>
          <div class="store-detail-page__table">
            <div class="store-detail-page__row store-detail-page__row--head store-detail-page__row--logs">
              <span>动作</span>
              <span>时间</span>
              <span>操作账号</span>
            </div>
            <div v-if="logsLoading" class="store-detail-page__row"><span colspan="3">加载中…</span></div>
            <template v-else>
              <div v-for="log in businessLogs" :key="log.id" class="store-detail-page__row store-detail-page__row--logs">
                <span>{{ actionText(log.action) }}</span>
                <span>{{ log.actionTime || '—' }}</span>
                <span>{{ log.staffUsername || '系统' }}</span>
              </div>
              <div v-if="!businessLogs.length" class="store-detail-page__row store-detail-page__row--logs">
                <span>—</span><span>—</span><span>暂无日志</span>
              </div>
            </template>
          </div>
        </section>
      </template>
    </template>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AdminLoginDialog from '../components/AdminLoginDialog.vue'
import {
  downloadAdminFinanceExport,
  fetchAdminStoreDetail,
  fetchAdminStoreBusinessLogs,
  fetchAdminStoreRevenue,
  fetchAdminStores
} from '../services/admin'
import { resolveAdminAuthState, setAdminSession } from '../services/session'

const route = useRoute()
const router = useRouter()
const initialAdminAuth = resolveAdminAuthState()
const adminSession = ref(initialAdminAuth.session)
const adminAuthed = ref(initialAdminAuth.authed)
const adminLoginOpen = ref(initialAdminAuth.loginOpen)

const storeId = computed(() => Number(route.params.storeId))
const stores = ref([])
const detail = ref(null)
const businessLogs = ref([])
const logsLoading = ref(false)
const loadError = ref('')

const storeMeta = computed(() => stores.value.find((s) => Number(s.id) === storeId.value))

const storeTitle = computed(
  () => storeMeta.value?.storeName || detail.value?.storeName || `门店 #${storeId.value}`
)
const storeSubtitle = computed(() => {
  const s = storeMeta.value
  if (!s) return '加载门店资料…'
  const city = s.city || ''
  const status = Number(s.status) === 1 ? '营业' : '停用'
  return `${city} · ${status} · ${s.address || ''}`
})

const revenueList = ref([])

const storeRevenueSummary = computed(() => {
  const id = storeId.value
  return revenueList.value.find((r) => Number(r.storeId) === id) || null
})

async function loadAll() {
  loadError.value = ''
  if (!storeId.value || Number.isNaN(storeId.value)) {
    loadError.value = '门店参数无效'
    return
  }
  try {
    const [storesRes, detailRes, revenueRes] = await Promise.all([
      fetchAdminStores(),
      fetchAdminStoreDetail(storeId.value),
      fetchAdminStoreRevenue()
    ])
    stores.value = storesRes.data?.data || []
    const dWrap = detailRes.data
    if (dWrap && dWrap.success === false) {
      loadError.value = dWrap.message || '无法加载门店详情'
      detail.value = null
    } else {
      detail.value = dWrap?.data || null
      if (!detail.value?.storeId) {
        loadError.value = dWrap?.message || '无权限或门店不存在'
      }
    }
    revenueList.value = revenueRes.data?.data || []
  } catch (e) {
    loadError.value = e?.response?.data?.message || '加载失败'
  }
  logsLoading.value = true
  try {
    const { data: logWrap } = await fetchAdminStoreBusinessLogs(storeId.value)
    businessLogs.value = logWrap.data || []
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '营业日志加载失败')
    businessLogs.value = []
  } finally {
    logsLoading.value = false
  }
}

function formatMoney(v) {
  const n = Number(v || 0)
  return n.toFixed(2)
}

function actionText(action) {
  const u = String(action || '').toUpperCase()
  if (u === 'OPEN') return '开始营业'
  if (u === 'PAUSE') return '暂停营业'
  return action || '—'
}

function goBackToStores() {
  router.push('/admin/feature/stores')
}

async function exportCurrentStoreFinance() {
  if (!storeId.value || Number.isNaN(storeId.value)) {
    ElMessage.warning('当前门店参数无效，无法导出')
    return
  }
  try {
    const res = await downloadAdminFinanceExport([storeId.value])
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    const safeName = String(storeTitle.value || `store-${storeId.value}`)
      .replace(/[\\/:*?"<>|]/g, '')
      .trim()
    a.href = url
    a.download = `${safeName || `store-${storeId.value}`}-finance-export.xlsx`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '导出失败，请稍后重试')
  }
}

function onAdminLoginSuccess(user) {
  const nextSession = {
    id: user.id,
    role: user.role,
    adminType: user.adminType || 'SYSTEM',
    storeId: user.storeId ?? null,
    phone: user.phone,
    nickname: user.nickname,
    token: user.token
  }
  setAdminSession(nextSession)
  adminSession.value = nextSession
  adminAuthed.value = true
  adminLoginOpen.value = false
  loadAll()
}

watch(
  () => route.params.storeId,
  () => {
    if (adminAuthed.value) {
      loadAll()
    }
  }
)

onMounted(async () => {
  if (!adminAuthed.value) {
    adminLoginOpen.value = true
    return
  }
  await loadAll()
})
</script>

<style scoped>
.store-detail-page {
  min-height: 100vh;
  padding: 28px 24px 48px;
  background: radial-gradient(1200px 600px at 10% -10%, rgba(199, 154, 71, 0.12), transparent),
    linear-gradient(180deg, #12100c 0%, #0a0907 100%);
  color: #f4efe4;
  box-sizing: border-box;
}
.store-detail-page__hero {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 28px;
}
.store-detail-page__label {
  letter-spacing: 0.2em;
  font-size: 11px;
  color: rgba(230, 210, 170, 0.55);
  margin: 0 0 8px;
}
.store-detail-page__hero h1 {
  margin: 0;
  font-size: 26px;
  font-weight: 600;
}
.store-detail-page__sub {
  display: block;
  margin-top: 8px;
  color: rgba(244, 239, 228, 0.65);
  font-size: 13px;
  max-width: 720px;
  line-height: 1.5;
}
.store-detail-page__ghost {
  background: transparent !important;
  border: 1px solid rgba(199, 154, 71, 0.45) !important;
  color: #e6c98a !important;
}
.store-detail-page__floating-export {
  position: fixed;
  right: 24px;
  top: 14px;
  z-index: 90;
  height: 42px;
  padding: 0 18px;
  border: 1px solid rgba(248, 210, 134, 0.42);
  border-radius: 999px;
  color: #2a1a07;
  font-weight: 700;
  background: linear-gradient(135deg, #f2cf91, #dca654);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.36);
}
.store-detail-page__floating-back {
  position: fixed;
  right: 164px;
  top: 14px;
  z-index: 90;
  height: 42px;
  padding: 0 16px;
  border: 1px solid rgba(248, 210, 134, 0.42);
  border-radius: 999px;
  color: #f9e7c5;
  font-weight: 700;
  background: rgba(34, 26, 18, 0.92);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.3);
}
.store-detail-page__floating-back:hover {
  border-color: rgba(248, 210, 134, 0.72);
  color: #fff3d7;
  background: rgba(50, 38, 26, 0.96);
}
.store-detail-page__floating-export:hover {
  background: linear-gradient(135deg, #f7dba8, #e2b36c);
}
.store-detail-page__error {
  padding: 16px;
  border: 1px solid rgba(220, 90, 90, 0.45);
  border-radius: 8px;
  color: #f0b4b4;
}
.store-detail-page__stats {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
  margin-bottom: 22px;
}
.store-detail-page__stats article {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(199, 154, 71, 0.18);
  border-radius: 10px;
  padding: 14px 16px;
}
.store-detail-page__stats-wide {
  grid-column: span 2;
}
@media (max-width: 640px) {
  .store-detail-page__stats-wide {
    grid-column: span 1;
  }
  .store-detail-page__floating-export {
    right: 14px;
    top: 10px;
    height: 38px;
    padding: 0 14px;
    font-size: 12px;
  }
  .store-detail-page__floating-back {
    right: 132px;
    top: 10px;
    height: 38px;
    padding: 0 12px;
    font-size: 12px;
  }
}
.store-detail-page__stats span {
  display: block;
  font-size: 12px;
  color: rgba(244, 239, 228, 0.55);
}
.store-detail-page__stats strong {
  display: block;
  margin-top: 8px;
  font-size: 20px;
  color: #f2d9a2;
}
.store-detail-page__panel {
  margin-top: 20px;
  padding: 18px 16px;
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.25);
  border: 1px solid rgba(199, 154, 71, 0.15);
}
.store-detail-page__panel h3 {
  margin: 0 0 10px;
  font-size: 16px;
}
.store-detail-page__hint {
  margin: 0 0 14px;
  font-size: 12px;
  color: rgba(244, 239, 228, 0.5);
}
.store-detail-page__table {
  display: flex;
  flex-direction: column;
  gap: 0;
}
.store-detail-page__row {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  padding: 10px 12px;
  font-size: 13px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.store-detail-page__row--head {
  color: rgba(244, 239, 228, 0.55);
  font-size: 12px;
}
.store-detail-page__row--logs {
  grid-template-columns: 1fr 1.4fr 1fr;
}
</style>
