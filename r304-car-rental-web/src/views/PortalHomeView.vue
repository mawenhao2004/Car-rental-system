<template>
  <section class="portal-page">
    <div class="portal-page__watermark">叁零肆</div>
    <div v-if="systemStatus.maintenance" class="portal-page__maintenance-tip">
      系统当前处于维护模式。
    </div>
    <div class="portal-page__hero">
      <p class="staff-page__label">304 CAR RENTAL PLATFORM</p>
      <h1>选择你的工作入口</h1>
      <span>同一套系统，覆盖租客端、店员端和管理员端的完整业务流程。</span>
    </div>

    <div class="portal-grid">
      <button class="portal-card portal-card--tenant portal-card__button" @click="enterTenant">
        <p>租客端</p>
        <h2>在线看车与手机号登录</h2>
        <span>全屏视频首页、登录即注册、车辆对比篮子。</span>
        <span class="portal-card__enter">进入租客端 →</span>
      </button>

      <button class="portal-card portal-card--staff portal-card__button" @click="enterRole('staff')">
        <p>店员端</p>
        <h2>门店库存与地图调度</h2>
        <span>高德地图 Marker、门店库存面板、状态筛选。</span>
        <span class="portal-card__enter">进入店员端 →</span>
      </button>

      <button class="portal-card portal-card--admin portal-card__button" @click="enterRole('admin')">
        <p>管理员端</p>
        <h2>运营汇总与后台管理</h2>
        <span>看板、订单、财务、用户、门店、车辆管理。</span>
        <span class="portal-card__enter">进入管理员端 →</span>
      </button>
    </div>

    <section class="portal-footer-panels">
      <article class="portal-status">
        <div class="portal-status__top">
          <h3>系统状态</h3>
          <div class="portal-status__grid">
            <div>
              <span>当前版本</span>
              <strong>{{ systemStatus.version || 'v0.0.1' }}</strong>
            </div>
            <div>
              <span>角色入口</span>
              <strong>3 类</strong>
            </div>
            <div>
              <span>核心模块</span>
              <strong>租客 / 店员 / 管理员</strong>
            </div>
            <div>
              <span>服务状态</span>
              <strong :class="systemStatus.maintenance ? 'portal-status__warn' : 'portal-status__ok'">
                {{ systemStatus.statusText }}
              </strong>
            </div>
          </div>
        </div>
        <div class="portal-status__bottom">
          <p>系统简介</p>
          <span>{{ systemStatus.introText || '叁零肆租车系统以“租客端、店员端、管理员端”三端协同为核心，覆盖在线选车下单、门店库存调度、异地还车分配、派车审批、维保上报与审核、财务结算、公告运营等关键业务环节。系统支持多角色权限隔离与实时数据同步，确保车辆状态、订单进度、审批结果、成本台账与运营看板保持一致，帮助团队在同一平台完成从获客转化到履约服务、从日常运营到管理决策的完整闭环。在用户体验层面，系统提供主题化界面、快速筛选、智能提示与流程引导，降低操作门槛；在管理层面，系统提供可配置的公告、系统简介、背景视频与关键参数，方便按阶段快速调整运营策略。' }}</span>
        </div>
      </article>

      <article class="portal-announcement">
        <div class="portal-announcement__head">
          <h3>最近更新与公告</h3>
        </div>
        <ul>
          <li v-for="item in notices" :key="item.id">
            <strong>{{ item.title }}</strong>
            <em>{{ formatNoticeTime(item.publishTime) }}</em>
            <span>{{ item.content }}</span>
          </li>
        </ul>
      </article>
    </section>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { fetchLatestNotices, fetchSystemStatus } from '../services/notice'
const router = useRouter()
const notices = ref([])
const systemStatus = ref({
  maintenance: false,
  statusText: '运行中',
  version: 'v0.0.1',
  introText: ''
})

onMounted(async () => {
  await Promise.all([loadNotices(), loadSystemStatus()])
})

function enterRole(role) {
  if (role === 'admin') {
    router.push('/admin')
    return
  }
  router.push('/staff')
}

function enterTenant() {
  if (systemStatus.value.maintenance) {
    ElMessage.warning('系统维护中，租客端暂不可访问')
    return
  }
  router.push('/tenant')
}

async function loadNotices() {
  try {
    const { data } = await fetchLatestNotices()
    notices.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告加载失败')
  }
}

async function loadSystemStatus() {
  try {
    const { data } = await fetchSystemStatus()
    systemStatus.value = data.data || {
      maintenance: false,
      statusText: '运行中',
      version: 'v0.0.1',
      introText: ''
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '系统状态加载失败')
  }
}

function formatNoticeTime(value) {
  if (!value) {
    return '--'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return String(value).replace('T', ' ').slice(0, 16)
  }
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hour}:${minute}`
}
</script>
