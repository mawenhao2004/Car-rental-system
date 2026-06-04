import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import PortalHomeView from '../views/PortalHomeView.vue'
import TenantHomeView from '../views/TenantHomeView.vue'
import TenantVehicleDetailView from '../views/TenantVehicleDetailView.vue'
import TenantOrdersView from '../views/TenantOrdersView.vue'
import TenantFavoritesView from '../views/TenantFavoritesView.vue'
import StaffDashboardView from '../views/StaffDashboardView.vue'
import AdminDashboardView from '../views/AdminDashboardView.vue'
import AdminStoreDetailView from '../views/AdminStoreDetailView.vue'
import MaintenanceView from '../views/MaintenanceView.vue'
import { fetchSystemStatus } from '../services/notice'
import { getRoleForRoute, getTenantSession, touchTenantSession } from '../services/session'
import { getStaffSession } from '../services/staffSession'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: PortalHomeView
    },
    {
      path: '/tenant',
      component: TenantHomeView,
      meta: { roles: ['user', 'admin', 'staff'], public: true }
    },
    {
      path: '/tenant/vehicles/:id',
      name: 'tenant-vehicle-detail',
      component: TenantVehicleDetailView,
      meta: { roles: ['user', 'admin', 'staff'], public: true }
    },
    {
      path: '/tenant/orders',
      component: TenantOrdersView,
      meta: { roles: ['user'] }
    },
    {
      path: '/tenant/favorites',
      component: TenantFavoritesView,
      meta: { roles: ['user'] }
    },
    {
      path: '/staff',
      component: StaffDashboardView,
      meta: { roles: ['staff', 'admin'] }
    },
    {
      path: '/admin',
      component: AdminDashboardView,
      meta: { roles: ['admin'] }
    },
    {
      path: '/admin/feature/:featureKey',
      component: AdminDashboardView,
      meta: { roles: ['admin'] }
    },
    {
      path: '/admin/stores/:storeId',
      name: 'admin-store-detail',
      component: AdminStoreDetailView,
      meta: { roles: ['admin'] }
    },
    {
      path: '/maintenance',
      component: MaintenanceView,
      meta: { public: true }
    }
  ]
})

router.beforeEach(async (to) => {
  let role = getRoleForRoute(to.path)
  if (to.path.startsWith('/staff') && getStaffSession()?.token) {
    role = 'staff'
  }

  try {
    const { data } = await fetchSystemStatus()
    const maintenance = Boolean(data?.data?.maintenance)
    const blockedTenantByMaintenance = to.path.startsWith('/tenant')
    if (maintenance && blockedTenantByMaintenance) {
      ElMessage.warning('系统维护中，租客端暂不可访问')
      return '/maintenance'
    }
    if (!maintenance && to.path === '/maintenance') {
      return '/'
    }
  } catch (error) {
    if (to.path !== '/maintenance') {
      ElMessage.warning('系统状态检查失败，已继续访问')
    }
  }

  if (to.path.startsWith('/tenant')) {
    touchTenantSession()
  }
  if (to.path.startsWith('/tenant/orders') || to.path.startsWith('/tenant/favorites')) {
    if (!getTenantSession()) {
      ElMessage.warning('请先登录；超过 30 天未使用需重新登录')
      return '/tenant'
    }
  }

  const roles = to.meta.roles || []
  if (to.path.startsWith('/admin') && role !== 'admin') {
    return true
  }
  if (to.path.startsWith('/staff') && role !== 'staff' && role !== 'admin') {
    return true
  }
  if (to.meta.public) {
    return true
  }
  if (!roles.length) {
    return true
  }
  if (!role || !roles.includes(role)) {
    ElMessage.warning('请先进入正确的角色入口')
    return '/'
  }
  return true
})

export default router
