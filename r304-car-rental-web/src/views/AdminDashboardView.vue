<template>
  <section class="admin-page">
    <AdminLoginDialog
      v-if="!adminAuthed"
      v-model="adminLoginOpen"
      @success="onAdminLoginSuccess"
    />
    <template v-else>
    <header class="admin-page__hero">
      <div>
        <p class="staff-page__label">ADMIN CONTROL</p>
        <h1>运营总览与管理后台</h1>
        <span>管理员可在此查看汇总数据、筛选订单、管理财务与维护基础资料。</span>
      </div>
      <div class="admin-page__hero-actions">
        <div class="admin-page__hero-admin-actions">
          <el-button v-if="isSystemAdmin" class="admin-page__hero-add-btn" @click="openAdminCreateFromHero">新增管理员</el-button>
          <el-button class="admin-page__hero-logout-btn" @click="handleAdminLogout">退出登录</el-button>
        </div>
        <div v-if="isSystemAdmin" class="admin-page__tabs-status admin-page__tabs-status--hero">
          <span class="admin-page__tabs-status-label">系统运行状态</span>
          <el-switch
            v-model="maintenanceStatus"
            active-value="1"
            inactive-value="0"
            style="--el-switch-on-color: #c79a47; --el-switch-off-color: #3a2e1f"
            inline-prompt
            active-text="维护中"
            inactive-text="运行中"
            :before-change="handleMaintenanceSwitchBeforeChange"
          />
        </div>
      </div>
    </header>

    <div class="admin-page__floating-tools">
      <el-button class="admin-page__floating-export" type="primary" @click="openFinanceExportDialog">
        导出财务 Excel
      </el-button>
    </div>

    <section v-if="!isFeaturePage" class="admin-page__trend-panel">
      <div class="admin-page__trend-head">
        <div>
          <p>营业收入趋势（近30天）</p>
          <span>像股市一样看走势，快速判断波动区间</span>
        </div>
      </div>
      <div class="admin-page__trend-chart">
        <svg viewBox="0 0 100 32" preserveAspectRatio="none" class="admin-page__trend-svg">
          <defs>
            <linearGradient id="adminRevenueArea" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="rgba(230, 186, 104, 0.45)" />
              <stop offset="100%" stop-color="rgba(230, 186, 104, 0.03)" />
            </linearGradient>
          </defs>
          <polyline class="admin-page__trend-line" :points="revenueTrendPoints" />
          <polygon class="admin-page__trend-area" :points="revenueTrendAreaPoints" />
        </svg>
      </div>
      <div class="admin-page__trend-foot">
        <span>最低 ¥{{ revenueTrendMin }}</span>
        <span>最高 ¥{{ revenueTrendMax }}</span>
      </div>
    </section>

    <section v-if="!isFeaturePage" class="admin-page__stats admin-page__stats--entry">
      <article v-if="isSystemAdmin" role="button" tabindex="0" @click="goFeature('stores')">
        <span>门店</span>
        <strong>{{ dashboard.storeCount || 0 }}</strong>
      </article>
      <article v-if="isSystemAdmin" role="button" tabindex="0" @click="goFeature('users')">
        <span>用户</span>
        <strong>{{ dashboard.userCount || 0 }}</strong>
      </article>
      <article v-else role="button" tabindex="0" @click="goFeature('store-users')">
        <span>用户</span>
        <strong>{{ dashboard.userCount || 0 }}</strong>
      </article>
      <article role="button" tabindex="0" @click="goFeature('vehicles')">
        <span>车辆</span>
        <strong>{{ dashboard.vehicleCount || 0 }}</strong>
      </article>
      <article role="button" tabindex="0" @click="goFeature('orders')">
        <span>订单</span>
        <strong>{{ dashboard.orderCount || 0 }}</strong>
      </article>
      <article class="admin-page__stats-wide" role="button" tabindex="0" @click="goFeature('finance')">
        <span>财务收入</span>
        <strong>¥{{ dashboard.totalReceivedAmount || 0 }}</strong>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card">
        <div class="admin-page__notice-entry-content">
          <span class="admin-page__notice-entry-label">公告管理</span>
          <p>维护首页公告内容与展示条数，统一控制客户端公告展示效果。</p>
        </div>
        <el-button class="admin-page__notice-entry-btn" @click="goFeature('notices')">进入公告管理</el-button>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card">
        <div class="admin-page__notice-entry-content">
          <span class="admin-page__notice-entry-label">派车审批</span>
          <p>查看门店派车申请，执行通过/驳回并完成车辆派发。</p>
        </div>
        <el-button class="admin-page__notice-entry-btn" @click="goFeature('dispatch')">进入派车审批</el-button>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card">
        <div class="admin-page__notice-entry-content">
          <span class="admin-page__notice-entry-label">维保审批</span>
          <p>查看门店上报的维修/保养申请，审核后自动联动车辆状态与成本台账。</p>
        </div>
        <el-button class="admin-page__notice-entry-btn" @click="goFeature('maintenance')">进入维保审批</el-button>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card admin-page__notice-entry-card--video">
        <div class="admin-page__video-entry-layout">
          <div class="admin-page__notice-entry-content">
            <span class="admin-page__notice-entry-label">页头 Logo</span>
            <p>租客端左上角品牌图，上传后刷新租客端页面即可生效。建议透明底 PNG / SVG，宽不超过 320px，≤512KB。</p>
            <div class="admin-page__video-entry-status">
              <span class="admin-page__video-status-dot"></span>
              <span>{{ siteBrandLogoUrl ? '已配置页头 Logo' : '当前为默认文字品牌' }}</span>
            </div>
            <img
              v-if="siteBrandLogoUrl"
              :src="resolveMediaUrl(siteBrandLogoUrl)"
              alt="页头 Logo 预览"
              class="admin-page__brand-logo-preview"
            />
          </div>
          <div class="admin-page__video-entry-tools">
            <el-upload
              class="admin-page__video-upload admin-page__favicon-upload"
              drag
              :show-file-list="false"
              :http-request="handleSiteBrandLogoUpload"
              accept=".png,.jpg,.jpeg,.webp,image/png,image/jpeg,image/webp"
            >
              <div class="el-upload__text">点击或拖拽上传页头 Logo</div>
            </el-upload>
            <el-input
              v-model="siteBrandLogoDraft"
              placeholder="可手动填写地址（/ 或 http(s)://）"
              clearable
              class="admin-page__video-input"
            />
            <div class="admin-page__video-entry-actions">
              <el-button
                class="admin-page__notice-entry-btn"
                :loading="siteBrandLogoSaving"
                @click="handleUpdateSiteBrandLogo"
              >
                保存配置
              </el-button>
              <el-button
                class="admin-page__notice-entry-btn admin-page__notice-entry-btn--ghost"
                :disabled="!siteBrandLogoUrl && !siteBrandLogoDraft"
                @click="handleClearSiteBrandLogo"
              >
                恢复默认
              </el-button>
            </div>
          </div>
        </div>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card admin-page__notice-entry-card--video">
        <div class="admin-page__video-entry-layout">
          <div class="admin-page__notice-entry-content">
            <span class="admin-page__notice-entry-label">标签页图标</span>
            <p>浏览器标签左侧小图标（favicon），全站共用。支持 ico / png / webp，建议 32×32 或 64×64。</p>
            <div class="admin-page__video-entry-status">
              <span class="admin-page__video-status-dot"></span>
              <span>{{ siteFaviconUrl ? '已配置标签页图标' : '当前为默认占位' }}</span>
            </div>
            <img
              v-if="siteFaviconUrl"
              :src="resolveMediaUrl(siteFaviconUrl)"
              alt="标签页图标预览"
              class="admin-page__favicon-preview"
            />
          </div>
          <div class="admin-page__video-entry-tools">
            <el-upload
              class="admin-page__video-upload admin-page__favicon-upload"
              drag
              :show-file-list="false"
              :http-request="handleSiteFaviconUpload"
              accept=".ico,.png,.jpg,.jpeg,.webp,image/x-icon,image/png,image/jpeg,image/webp"
            >
              <div class="el-upload__text">点击或拖拽上传标签页图标</div>
            </el-upload>
            <el-input
              v-model="siteFaviconDraft"
              placeholder="可手动填写地址（/ 或 http(s)://）"
              clearable
              class="admin-page__video-input"
            />
            <div class="admin-page__video-entry-actions">
              <el-button
                class="admin-page__notice-entry-btn"
                :loading="siteFaviconSaving"
                @click="handleUpdateSiteFavicon"
              >
                保存配置
              </el-button>
              <el-button
                class="admin-page__notice-entry-btn admin-page__notice-entry-btn--ghost"
                :disabled="!siteFaviconUrl && !siteFaviconDraft"
                @click="handleClearSiteFavicon"
              >
                恢复默认
              </el-button>
            </div>
          </div>
        </div>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card admin-page__notice-entry-card--video">
        <div class="admin-page__video-entry-layout">
          <div class="admin-page__notice-entry-content">
            <span class="admin-page__notice-entry-label">客户端背景视频</span>
            <p>上传后自动写入配置并实时生效，支持 mp4 / webm / ogg / mov。</p>
            <div class="admin-page__video-entry-status">
              <span class="admin-page__video-status-dot"></span>
              <span>{{ tenantHomeVideoUrl ? '当前已配置视频' : '当前使用默认视频' }}</span>
            </div>
          </div>
          <div class="admin-page__video-entry-tools">
            <el-upload
              class="admin-page__video-upload"
              drag
              :show-file-list="false"
              :http-request="handleTenantHomeVideoUpload"
              accept=".mp4,.webm,.ogg,.mov,video/mp4,video/webm,video/ogg,video/quicktime"
            >
              <div class="el-upload__text">点击或拖拽上传背景视频</div>
            </el-upload>
            <el-input
              v-model="tenantHomeVideoDraft"
              placeholder="可手动填写视频地址（/ 或 http(s)://）"
              clearable
              class="admin-page__video-input"
            />
            <div class="admin-page__video-entry-actions">
              <el-button
                class="admin-page__notice-entry-btn"
                :loading="tenantHomeVideoSaving"
                @click="handleUpdateTenantHomeVideo"
              >
                保存配置
              </el-button>
            </div>
          </div>
        </div>
      </article>
    </section>
    <section v-if="!isFeaturePage && isSystemAdmin" class="admin-page__notice-entry">
      <article class="admin-page__notice-entry-card admin-page__notice-entry-card--video">
        <div class="admin-page__video-entry-layout">
          <div class="admin-page__notice-entry-content">
            <span class="admin-page__notice-entry-label">系统简介管理</span>
            <p>用于维护门户首页“系统简介”文案，风格与公告管理一致，保存后即时生效。</p>
          </div>
          <div class="admin-page__video-entry-tools">
            <el-input
              v-model="systemIntroDraft"
              type="textarea"
              :rows="3"
              maxlength="10000"
              show-word-limit
              placeholder="请输入系统简介文案"
              class="admin-page__video-input"
            />
            <div class="admin-page__video-entry-actions">
              <el-button class="admin-page__notice-entry-btn" :loading="systemIntroSaving" @click="handleUpdateSystemIntro">
                保存系统简介
              </el-button>
            </div>
          </div>
        </div>
      </article>
    </section>

    <section class="admin-page__panel">
      <div class="admin-page__panel-actions">
        <el-button
          v-if="isFeaturePage"
          class="admin-page__back-btn"
          @click="backToDashboard"
        >
          ← 返回总览
        </el-button>
      </div>
      <div v-if="isFeaturePage" class="admin-page__feature-head">
        <h3>{{ currentFeatureTitle }}</h3>
        <span>{{ currentFeatureDesc }}</span>
      </div>
      <el-tabs v-model="activeTab" :class="['admin-tabs', { 'admin-tabs--feature': isFeaturePage }]">
        <el-tab-pane label="财务概览" name="overview">
          <div class="admin-page__panel-head">
            <div>
              <p>最近财务流水</p>
              <span>支持分类筛选并查看全部财务记录</span>
            </div>
            <div class="admin-page__overview-filters">
              <el-select
                v-model="overviewFinanceCategory"
                class="admin-page__overview-select"
                popper-class="r304-select-dropdown"
              >
                <el-option label="全部记录" value="ALL" />
                <el-option label="微信" value="wechat" />
                <el-option label="支付宝" value="alipay" />
                <el-option label="银行卡" value="bank" />
              </el-select>
              <el-button size="small" @click="activeTab = 'finances'">进入财务管理</el-button>
            </div>
          </div>

          <div class="admin-page__table">
            <div class="admin-page__table-row admin-page__table-row--head">
              <span>订单号</span>
              <span>客户</span>
              <span>支付方式</span>
              <span>实收</span>
              <span>支付时间</span>
            </div>
            <div
              v-for="item in overviewFinances"
              :key="`${item.financeId || item.orderNo}-${item.orderNo}`"
              class="admin-page__table-row"
            >
              <span>{{ item.orderNo }}</span>
              <span>{{ item.customerPhone }}</span>
              <span>{{ paymentMethodText(item.paymentMethod) }}</span>
              <span>¥{{ item.receivedAmount }}</span>
              <span>{{ item.paymentTime || '-' }}</span>
            </div>
            <div v-if="!overviewFinances.length" class="admin-page__table-row">
              <span>—</span>
              <span>—</span>
              <span>—</span>
              <span>—</span>
              <span>当前分类暂无记录</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="订单管理" name="orders">
          <div class="admin-page__filters">
            <el-input v-model="orderQuery.orderNo" placeholder="订单号" clearable />
            <el-input v-model="orderQuery.customerPhone" placeholder="客户手机号" maxlength="11" clearable />
            <el-select
              v-model="orderQuery.orderStatus"
              placeholder="状态选择"
              clearable
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部状态" :value="ALL_VALUE" />
              <el-option label="待支付" value="0" />
              <el-option label="待取车" value="1" />
              <el-option label="租赁中" value="2" />
              <el-option label="待核验" value="3" />
              <el-option label="已完成" value="4" />
              <el-option label="已取消" value="5" />
            </el-select>
            <el-button type="primary" @click="searchOrders">筛选订单</el-button>
          </div>

          <div class="admin-page__table admin-page__table--orders">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--orders">
              <span>订单号</span>
              <span>客户</span>
              <span>车辆</span>
              <span>门店</span>
              <span>状态</span>
              <span>应收</span>
            </div>
            <div
              v-for="item in orders"
              :key="item.id"
              class="admin-page__table-row admin-page__table-row--orders"
            >
              <span>{{ item.orderNo }}</span>
              <span>{{ item.customerPhone }}</span>
              <span>{{ item.vehicleName }}</span>
              <span>{{ item.pickupStoreName }} → {{ item.returnStoreName }}</span>
              <span>
                {{ orderStatusTextMap[item.orderStatus] || item.orderStatus }}
                <small v-if="Number(item.settlementStatus) >= 0">｜{{ settlementStatusText(item.settlementStatus) }}</small>
              </span>
              <span>¥{{ item.receivableAmount || item.payableAmount }}（待缴 ¥{{ item.outstandingAmount || 0 }}）</span>
            </div>
            <div v-if="!orders.length" class="admin-page__table-row admin-page__table-row--orders admin-page__table-empty">
              <span>暂无订单数据</span>
            </div>
          </div>
          <el-pagination
            v-if="orderPage.total > 0"
            class="admin-page__pagination"
            background
            layout="total, prev, pager, next, sizes"
            :total="orderPage.total"
            :current-page="orderPage.page"
            :page-size="orderPage.pageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="onOrderPageChange"
            @size-change="onOrderPageSizeChange"
          />
        </el-tab-pane>

        <el-tab-pane label="财务管理" name="finances">
          <div class="admin-page__filters admin-page__filters--finance">
            <el-select
              v-if="isSystemAdmin"
              v-model="financeQuery.storeId"
              placeholder="门店选择"
              clearable
              :empty-values="[null, undefined, '']"
              popper-class="r304-select-dropdown"
            >
              <el-option label="门店选择（全部）" :value="ALL_VALUE" />
              <el-option v-for="item in stores" :key="item.id" :label="item.storeName" :value="item.id" />
            </el-select>
            <el-input v-model="financeQuery.orderNo" placeholder="订单号" clearable />
            <el-input v-model="financeQuery.customerPhone" placeholder="客户手机号" maxlength="11" clearable />
            <el-select
              v-model="financeQuery.paymentMethod"
              placeholder="支付方式选择"
              clearable
              :empty-values="[null, undefined, '']"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部支付方式" :value="ALL_VALUE" />
              <el-option label="微信" value="wechat" />
              <el-option label="支付宝" value="alipay" />
              <el-option label="银行卡" value="bank" />
            </el-select>
            <el-select
              v-model="financeQuery.depositStatus"
              placeholder="押金状态选择"
              clearable
              :empty-values="[null, undefined, '']"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部押金状态" :value="ALL_VALUE" />
              <el-option label="未涉及押金" value="NONE" />
              <el-option label="已收取" value="HELD" />
              <el-option label="待退还" value="PENDING_REFUND" />
              <el-option label="已退还" value="REFUNDED" />
              <el-option label="未收齐" value="UNPAID" />
            </el-select>
            <el-button class="admin-page__filters-submit" type="primary" @click="searchFinances">筛选财务</el-button>
            <el-upload
              class="admin-page__finance-import"
              :show-file-list="false"
              accept=".xlsx,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
              :http-request="handleFinanceImportUpload"
            >
              <el-button class="admin-page__finance-import-btn">导入财务 Excel</el-button>
            </el-upload>
          </div>
          <p class="admin-page__finance-import-hint">
            导入须与「导出财务 Excel」相同列结构；按财务 ID 更新应收、实收、退款、支付方式、支付时间、财务状态与备注；门店管理员仅能导入本店还车订单对应行。
          </p>

          <div class="admin-page__table admin-page__table--finance">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--finance">
              <span>订单号</span>
              <span>门店/车辆</span>
              <span>客户</span>
              <span>支付方式</span>
              <span>财务/押金</span>
              <span>收入拆分</span>
              <span>支付时间</span>
            </div>
            <div
              v-for="item in finances"
              :key="item.financeId"
              class="admin-page__table-row admin-page__table-row--finance"
            >
              <span>{{ item.orderNo }}</span>
              <span>{{ item.storeName }} / {{ item.vehicleName }}</span>
              <span>{{ item.customerPhone }}</span>
              <span>{{ paymentMethodText(item.paymentMethod) }}</span>
              <span>{{ settlementStatusText(item.financeStatus) }} / {{ depositStatusText(item.depositStatus) }}</span>
              <span>租¥{{ item.rentIncome || 0 }} + 罚¥{{ item.penaltyIncome || 0 }} + 押¥{{ item.depositAmount || 0 }}</span>
              <span>{{ item.paymentTime || '-' }}</span>
            </div>
            <div v-if="!finances.length" class="admin-page__table-row admin-page__table-row--finance admin-page__table-empty">
              <span>暂无财务数据</span>
            </div>
          </div>
          <el-pagination
            v-if="financePage.total > 0"
            class="admin-page__pagination"
            background
            layout="total, prev, pager, next, sizes"
            :total="financePage.total"
            :current-page="financePage.page"
            :page-size="financePage.pageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="onFinancePageChange"
            @size-change="onFinancePageSizeChange"
          />
        </el-tab-pane>

        <el-tab-pane label="门店核算" name="storeInsights">
          <div class="admin-page__toolbar">
            <el-button type="primary" @click="loadStoreRevenue">刷新门店核算</el-button>
          </div>
          <div class="admin-page__table">
            <div class="admin-page__table-row admin-page__table-row--head">
              <span>门店</span>
              <span>订单数</span>
              <span>租金收入</span>
              <span>罚金收入</span>
              <span>押金规模</span>
              <span>总实收</span>
              <span>待收</span>
              <span>操作</span>
            </div>
            <div v-for="item in storeRevenueRows" :key="item.storeId" class="admin-page__table-row">
              <span>{{ item.storeName || '未分配' }}</span>
              <span>{{ item.orderCount || 0 }}</span>
              <span>¥{{ item.rentIncome || 0 }}</span>
              <span>¥{{ item.penaltyIncome || 0 }}</span>
              <span>¥{{ item.depositAmount || 0 }}</span>
              <span>¥{{ item.totalReceivedAmount || 0 }}</span>
              <span>¥{{ item.outstandingAmount || 0 }}</span>
              <span class="admin-page__ops">
                <el-button link type="primary" @click="openStoreDetail(item)">查看详情</el-button>
              </span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="经营趋势" name="trends">
          <div class="admin-page__filters">
            <el-select
              v-model="trendGranularity"
              placeholder="周期选择"
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="按日" value="day" />
              <el-option label="按周" value="week" />
              <el-option label="按月" value="month" />
            </el-select>
            <el-button type="primary" @click="loadRevenueTrend">刷新趋势</el-button>
          </div>
          <div class="admin-page__table">
            <div class="admin-page__table-row admin-page__table-row--head">
              <span>周期</span>
              <span>收入</span>
              <span>利用率(近似)</span>
            </div>
            <div v-for="item in trendRows" :key="item.periodKey" class="admin-page__table-row">
              <span>{{ item.periodKey }}</span>
              <span>¥{{ item.revenueAmount || 0 }}</span>
              <span>{{ item.utilizationRate || 0 }}</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="还车流程" name="returns">
          <div class="admin-page__toolbar">
            <el-button type="primary" @click="loadReturnRequests">刷新记录</el-button>
          </div>
          <div class="admin-page__table">
            <div class="admin-page__table-row admin-page__table-row--head">
              <span>订单号</span>
              <span>车辆</span>
              <span>客户</span>
              <span>订单状态</span>
              <span>还车类型</span>
              <span>流程状态</span>
              <span>门店流向</span>
              <span>进展</span>
            </div>
            <div v-for="item in returnRequests" :key="item.id" class="admin-page__table-row">
              <span>{{ item.orderNo }}</span>
              <span>{{ item.vehicleName }}</span>
              <span>{{ item.customerPhone }}</span>
              <span>{{ orderStatusTextMap[item.orderStatus] || item.orderStatus }}</span>
              <span>{{ returnTypeText(item.returnType) }}</span>
              <span>{{ returnStatusText(item.status) }}</span>
              <span>{{ item.pickupStoreName }} → {{ item.targetStoreName || item.pickupStoreName }}</span>
              <span>{{ item.progressLog || '-' }}</span>
            </div>
            <div v-if="!returnRequests.length" class="admin-page__table-row">
              <span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>暂无记录</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane v-if="isSystemAdmin" label="用户管理" name="users">
          <div class="admin-page__toolbar admin-page__toolbar--users">
            <el-select
              v-model="userTypeFilter"
              class="admin-page__users-type-filter"
              placeholder="用户类型"
              clearable
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部类型" :value="ALL_VALUE" />
              <el-option label="租户" value="user" />
              <el-option label="店员" value="staff" />
              <el-option label="管理员" value="admin" />
            </el-select>
            <el-select
              v-model="userStoreFilter"
              class="admin-page__users-store-filter"
              placeholder="门店搜索"
              clearable
              filterable
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部门店" :value="ALL_VALUE" />
              <el-option v-for="store in stores" :key="store.id" :label="store.storeName" :value="store.id" />
            </el-select>
            <p class="admin-page__users-hint">门店管理员需绑定门店，系统管理员可查看全局数据。</p>
          </div>
          <div class="admin-page__table admin-page__table--users">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--users">
              <span>ID</span>
              <span>类型</span>
              <span>角色</span>
              <span>手机号/账号</span>
              <span>昵称 / 登录名</span>
              <span>所属门店</span>
              <span>实名状态</span>
              <span>账号状态</span>
              <span>操作</span>
            </div>
            <div
              v-for="item in filteredUsers"
              :key="`${item.accountKind || 'user'}-${item.id}`"
              class="admin-page__table-row admin-page__table-row--users"
            >
              <span>{{ item.id }}</span>
              <span>{{ item.accountKind === 'staff' ? '店员' : item.accountKind === 'admin' ? '管理员' : '租户' }}</span>
              <span>{{ item.role }}</span>
              <span>{{ item.accountKind === 'staff' ? '—' : item.phone }}</span>
              <span>{{ item.nickname || '-' }}</span>
              <span>{{ item.storeName || '—' }}</span>
              <span>{{ item.accountKind === 'staff' ? '—' : item.realNameStatus === 1 ? '已实名' : '未实名' }}</span>
              <span>{{ item.status === 1 ? '正常' : '禁用' }}</span>
              <span class="admin-page__ops">
                <template v-if="item.accountKind === 'staff'">
                  <el-button link type="primary" @click="goEditStaffStore(item)">编辑门店</el-button>
                </template>
                <template v-else>
                  <el-button link type="primary" @click="openUserDialog(item)">编辑</el-button>
                  <el-button link @click="toggleUserStatus(item)">
                    {{ item.status === 1 ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane v-if="!isSystemAdmin" label="门店用户" name="storeUsers">
          <div class="admin-page__toolbar admin-page__toolbar--users">
            <el-input
              v-model="storeUserKeyword"
              class="admin-page__users-type-filter"
              placeholder="搜索手机号/昵称/订单号"
              clearable
            />
            <p class="admin-page__users-hint">仅展示在当前门店发起过租车订单的客户，数据自动实时刷新。</p>
          </div>
          <div class="admin-page__table admin-page__table--users">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--store-users">
              <span>客户ID</span>
              <span>手机号</span>
              <span>昵称</span>
              <span>实名状态</span>
              <span>账号状态</span>
              <span>历史订单</span>
              <span>进行中订单</span>
              <span>累计消费</span>
              <span>最近订单</span>
              <span>最新状态</span>
              <span>最近租车时间</span>
            </div>
            <div
              v-for="item in filteredStoreUsers"
              :key="item.userId"
              class="admin-page__table-row admin-page__table-row--store-users"
            >
              <span>{{ item.userId }}</span>
              <span>{{ maskPhone(item.phone) }}</span>
              <span>{{ item.nickname || '—' }}</span>
              <span>{{ Number(item.realNameStatus) === 1 ? '已实名' : '未实名' }}</span>
              <span>{{ Number(item.status) === 1 ? '正常' : '禁用' }}</span>
              <span>{{ item.orderCount || 0 }}</span>
              <span>{{ item.activeOrderCount || 0 }}</span>
              <span>¥{{ item.totalPaidAmount || 0 }}</span>
              <span>{{ item.latestOrderNo || '—' }}</span>
              <span>{{ orderStatusTextMap[item.latestOrderStatus] || item.latestOrderStatus || '—' }}</span>
              <span>{{ formatAdminDateTime(item.latestOrderTime) }}</span>
            </div>
            <div v-if="!filteredStoreUsers.length" class="admin-page__table-row admin-page__table-row--store-users">
              <span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>—</span><span>暂无门店客户</span><span>—</span><span>—</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="门店管理" name="stores">
          <div class="admin-page__toolbar">
            <el-select
              v-if="isSystemAdmin"
              v-model="storeIdFilter"
              class="admin-page__store-name-filter"
              placeholder="门店选择"
              clearable
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部门店" :value="ALL_VALUE" />
              <el-option v-for="store in stores" :key="store.id" :label="store.storeName" :value="store.id" />
            </el-select>
            <el-select
              v-if="isSystemAdmin"
              v-model="storeStatusFilter"
              class="admin-page__store-status-filter"
              placeholder="门店状态"
              clearable
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="状态选择（全部）" :value="ALL_VALUE" />
              <el-option label="营业" :value="1" />
              <el-option label="停用" :value="0" />
              <el-option label="已关闭" :value="2" />
            </el-select>
            <el-button v-if="isSystemAdmin" type="primary" @click="openStoreDialog()">新增门店</el-button>
          </div>
          <div class="admin-page__table admin-page__table--stores">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--stores">
              <span>ID</span>
              <span>门店名称</span>
              <span>店员账号</span>
              <span>联系人</span>
              <span>城市</span>
              <span>地址</span>
              <span>状态</span>
              <span>今日营业时段</span>
              <span>最近变更</span>
              <span>操作</span>
            </div>
            <template v-for="item in filteredStores" :key="item.id">
              <div class="admin-page__table-row admin-page__table-row--stores">
                <span>{{ item.id }}</span>
                <span>{{ item.storeName }}</span>
                <span>{{ item.staffUsername || '—' }}</span>
                <span>{{ item.contactName }} / {{ item.contactPhone }}</span>
                <span>{{ item.city || '-' }}</span>
                <span>{{ item.address }}</span>
                <span>{{ storeStatusText(item) }}</span>
                <span class="admin-page__store-window" :title="storeBusinessWindowFullText(item)">
                  {{ storeBusinessWindowText(item) }}
                </span>
                <span>{{ formatAdminDateTime(item.lastBusinessActionTime) }}</span>
                <span class="admin-page__ops">
                  <el-button link type="primary" @click="goStoreWorkspace(item)">进入门店</el-button>
                  <el-button link @click="toggleStoreBusinessLogs(item)">
                    {{ storeBusinessLogExpandedId === item.id ? '收起日志' : '查看日志' }}
                  </el-button>
                  <el-button link type="primary" @click="openStoreDialog(item)">编辑</el-button>
                  <el-button
                    v-if="isSystemAdmin && item.status !== 2"
                    link
                    type="danger"
                    @click="openStoreCloseDialog(item)"
                  >
                    关闭门店
                  </el-button>
                  <el-button
                    v-if="isSystemAdmin && item.status === 2"
                    link
                    type="success"
                    @click="openStoreCloseDialog(item)"
                  >
                    关店详情
                  </el-button>
                </span>
              </div>
              <div
                v-if="storeBusinessLogExpandedId === item.id"
                class="admin-page__table-row admin-page__table-row--stores admin-page__table-row--store-log"
              >
                <span>营业日志</span>
                <span class="admin-page__store-log-timeline">
                  <span v-if="storeBusinessLogLoadingId === item.id">加载中...</span>
                  <template v-else>
                    <span
                      v-for="log in (storeBusinessLogsMap[item.id] || [])"
                      :key="log.id"
                      class="admin-page__store-log-item"
                    >
                      {{ businessActionText(log.action) }} · {{ formatAdminDateTime(log.actionTime) }} · {{ log.staffUsername || '系统' }}
                    </span>
                    <span v-if="!(storeBusinessLogsMap[item.id] || []).length">暂无记录</span>
                  </template>
                </span>
                <span>—</span>
                <span>—</span>
                <span>—</span>
                <span>—</span>
                <span>—</span>
                <span>—</span>
                <span>—</span>
                <span>—</span>
              </div>
            </template>
          </div>
        </el-tab-pane>

        <el-tab-pane label="车辆管理" name="vehicles">
          <div class="admin-page__toolbar">
            <el-button v-if="isSystemAdmin" type="primary" @click="openReplaceBrandLogoDialog">更换品牌logo</el-button>
            <el-button v-if="isSystemAdmin" type="primary" @click="openVehicleDialog()">新增车辆</el-button>
            <el-button v-if="!isSystemAdmin" type="primary" @click="openDispatchRequestDialog">申请派车</el-button>
            <el-button v-if="!isSystemAdmin" type="primary" @click="openMaintenanceRequestDialog">上报维保</el-button>
          </div>
          <div v-if="!isSystemAdmin" class="admin-page__dispatch-warning-wrap">
            <article
              v-for="(item, idx) in vehicleWarningCards"
              :key="`vehicle-warning-${idx}`"
              class="admin-page__dispatch-warning"
              :class="`admin-page__dispatch-warning--${item.level}`"
            >
              {{ item.text }}
            </article>
          </div>
          <div class="admin-page__filters admin-page__filters--vehicles">
            <el-select
              v-if="isSystemAdmin"
              v-model="vehicleFilter.storeId"
              placeholder="门店选择"
              clearable
              :empty-values="[null, undefined, '']"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部门店" :value="ALL_VALUE" />
              <el-option v-for="item in stores" :key="item.id" :label="item.storeName" :value="item.id" />
            </el-select>
            <el-input v-model="vehicleFilter.brand" placeholder="品牌输入" clearable />
            <el-select
              v-model="vehicleFilter.status"
              placeholder="状态选择"
              clearable
              :empty-values="[null, undefined, '']"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部状态" :value="ALL_VALUE" />
              <el-option v-for="status in vehicleStatusOptions" :key="status.value" :label="status.label" :value="status.value" />
            </el-select>
            <el-input v-model="vehicleFilter.keyword" placeholder="关键词(车牌/车型/编号)" clearable />
            <el-button class="admin-page__filters-submit" type="primary" @click="applyVehicleFilter">筛选车辆</el-button>
          </div>
          <div class="admin-page__table admin-page__table--vehicles">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--vehicles">
              <span>ID</span>
              <span>车辆编号</span>
              <span>车牌号</span>
              <span>品牌 logo</span>
              <span>车型</span>
              <span>所属门店</span>
              <span>状态</span>
              <span>日租金</span>
              <span>押金</span>
              <span>操作</span>
            </div>
            <div
              v-for="item in filteredVehicles"
              :key="item.id"
              class="admin-page__table-row admin-page__table-row--vehicles"
            >
              <span>{{ item.id }}</span>
              <span>{{ item.vehicleNo }}</span>
              <span>{{ item.plateNo }}</span>
              <span class="admin-page__vehicle-logo-cell">{{ adminBrandLogoSummary(item) }}</span>
              <span class="admin-page__vehicle-model-cell">
                <span>{{ item.brand }} {{ displayVehicleModelName(item.modelName) }}</span>
              </span>
              <span>{{ item.storeName || '未分配' }}</span>
              <span class="admin-page__vehicle-status-tag" :class="vehicleStatusTagClass(item)">
                {{ vehicleStatusDisplayText(item) }}
              </span>
              <span>¥{{ item.dailyPrice }}</span>
              <span>¥{{ item.depositAmount ?? 0 }}</span>
              <span class="admin-page__ops">
                <el-button link type="primary" @click="openVehicleDialog(item)">编辑</el-button>
              </span>
            </div>
          </div>
          <div v-if="!isSystemAdmin" class="admin-page__table admin-page__table--dispatch-requests" style="margin-top: 14px">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--dispatch-requests-store">
              <span>申请时间</span>
              <span>目标车型</span>
              <span>数量</span>
              <span>紧急程度</span>
              <span>状态</span>
              <span>审核备注</span>
            </div>
            <div
              v-for="item in dispatchRequests"
              :key="`store-dispatch-${item.id}`"
              class="admin-page__table-row admin-page__table-row--dispatch-requests-store"
            >
              <span>{{ formatAdminDateTime(item.createTime) }}</span>
              <span>{{ item.targetModelName }}</span>
              <span>{{ item.desiredCount }}</span>
              <span>{{ dispatchUrgencyText(item.urgencyLevel) }}</span>
              <span>{{ dispatchStatusText(item.status) }}</span>
              <span>{{ item.reviewerNote || '—' }}</span>
            </div>
            <div v-if="!dispatchRequests.length" class="admin-page__table-row admin-page__table-row--dispatch-requests-store">
              <span>—</span><span>—</span><span>—</span><span>—</span><span>暂无申请</span><span>—</span>
            </div>
          </div>
          <div v-if="!isSystemAdmin" class="admin-page__table admin-page__table--dispatch-requests" style="margin-top: 14px">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--dispatch-requests-store">
              <span>上报时间</span>
              <span>车辆</span>
              <span>类型</span>
              <span>预估费用</span>
              <span>状态</span>
              <span>审核备注</span>
            </div>
            <div
              v-for="item in maintenanceRequests"
              :key="`store-maintenance-${item.id}`"
              class="admin-page__table-row admin-page__table-row--dispatch-requests-store"
            >
              <span>{{ formatAdminDateTime(item.createTime) }}</span>
              <span>{{ item.vehicleName }} / {{ item.plateNo }}</span>
              <span>{{ maintenanceCostTypeText(item.costType) }}</span>
              <span>¥{{ item.estimatedCost || 0 }}</span>
              <span>{{ maintenanceStatusText(item.status) }}</span>
              <span>{{ item.reviewerNote || '—' }}</span>
            </div>
            <div v-if="!maintenanceRequests.length" class="admin-page__table-row admin-page__table-row--dispatch-requests-store">
              <span>—</span><span>—</span><span>—</span><span>—</span><span>暂无维保申请</span><span>—</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane v-if="isSystemAdmin" label="派车审批" name="dispatch">
          <div class="admin-page__toolbar">
            <el-button type="primary" @click="loadDispatchRequests">刷新申请</el-button>
          </div>
          <div class="admin-page__table admin-page__table--dispatch-requests">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--dispatch-requests">
              <span>申请门店</span>
              <span>目标车型</span>
              <span>数量</span>
              <span>紧急程度</span>
              <span>申请原因</span>
              <span>状态</span>
              <span>操作</span>
            </div>
            <div
              v-for="item in dispatchRequests"
              :key="`admin-dispatch-${item.id}`"
              class="admin-page__table-row admin-page__table-row--dispatch-requests"
            >
              <span>{{ item.storeName }}</span>
              <span>{{ item.targetModelName }}</span>
              <span>{{ item.desiredCount }}</span>
              <span>{{ dispatchUrgencyText(item.urgencyLevel) }}</span>
              <span>{{ item.reason }}</span>
              <span>{{ dispatchStatusText(item.status) }}</span>
              <span class="admin-page__ops">
                <el-button
                  v-if="String(item.status) === 'PENDING'"
                  class="admin-page__dispatch-approve-btn"
                  link
                  type="primary"
                  @click="openDispatchReviewDialog(item, 'APPROVE')"
                >通过</el-button>
                <el-button
                  v-if="String(item.status) === 'PENDING'"
                  class="admin-page__dispatch-reject-btn"
                  link
                  @click="openDispatchReviewDialog(item, 'REJECT')"
                >驳回</el-button>
                <span v-if="String(item.status) !== 'PENDING'">已处理</span>
              </span>
            </div>
            <div v-if="!dispatchRequests.length" class="admin-page__table-row admin-page__table-row--dispatch-requests">
              <span>—</span><span>—</span><span>—</span><span>—</span><span>暂无申请记录</span><span>—</span><span>—</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane v-if="isSystemAdmin" label="维保审批" name="maintenance">
          <div class="admin-page__toolbar">
            <el-button type="primary" @click="loadMaintenanceRequests">刷新申请</el-button>
          </div>
          <div class="admin-page__table admin-page__table--dispatch-requests">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--dispatch-requests">
              <span>申请门店</span>
              <span>车辆</span>
              <span>类型</span>
              <span>问题描述</span>
              <span>预估费用</span>
              <span>状态</span>
              <span>操作</span>
            </div>
            <div
              v-for="item in maintenanceRequests"
              :key="`admin-maintenance-${item.id}`"
              class="admin-page__table-row admin-page__table-row--dispatch-requests"
            >
              <span>{{ item.storeName }}</span>
              <span>{{ item.vehicleName }} / {{ item.plateNo }}</span>
              <span>{{ maintenanceCostTypeText(item.costType) }}</span>
              <span>{{ item.issueDesc }}</span>
              <span>¥{{ item.estimatedCost || 0 }}</span>
              <span>{{ maintenanceStatusText(item.status) }}</span>
              <span class="admin-page__ops">
                <el-button
                  v-if="String(item.status) === 'PENDING'"
                  class="admin-page__dispatch-approve-btn"
                  link
                  type="primary"
                  @click="openMaintenanceReviewDialog(item, 'APPROVE')"
                >通过</el-button>
                <el-button
                  v-if="String(item.status) === 'PENDING'"
                  class="admin-page__dispatch-reject-btn"
                  link
                  @click="openMaintenanceReviewDialog(item, 'REJECT')"
                >驳回</el-button>
                <span v-if="String(item.status) !== 'PENDING'">已处理</span>
              </span>
            </div>
            <div v-if="!maintenanceRequests.length" class="admin-page__table-row admin-page__table-row--dispatch-requests">
              <span>—</span><span>—</span><span>—</span><span>—</span><span>暂无维保申请</span><span>—</span><span>—</span>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="成本台账" name="costLedger">
          <div class="admin-page__filters">
            <el-select
              v-model="costQuery.storeId"
              clearable
              placeholder="门店选择"
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部门店" :value="ALL_VALUE" />
              <el-option v-for="item in stores" :key="item.id" :label="item.storeName" :value="item.id" />
            </el-select>
            <el-select
              v-model="costQuery.costType"
              clearable
              placeholder="类型选择"
              :empty-values="[null, undefined, '', ALL_VALUE]"
              popper-class="r304-select-dropdown"
            >
              <el-option label="全部类型" :value="ALL_VALUE" />
              <el-option label="保养" value="MAINTAIN" />
              <el-option label="事故" value="ACCIDENT" />
              <el-option label="其他" value="OTHER" />
            </el-select>
            <el-button type="primary" @click="loadVehicleCosts">筛选台账</el-button>
          </div>
          <div class="admin-page__toolbar">
            <p class="admin-page__users-hint">成本记录由店员端录入，管理员端仅用于审核与核算分析。</p>
          </div>
          <div class="admin-page__table">
            <div class="admin-page__table-row admin-page__table-row--head">
              <span>门店/车辆</span>
              <span>类型</span>
              <span>金额</span>
              <span>描述</span>
              <span>时间</span>
            </div>
            <div v-for="item in costRows" :key="item.id" class="admin-page__table-row">
              <span>{{ item.storeName }} / {{ item.vehicleName }}</span>
              <span>{{ costTypeText(item.costType) }}</span>
              <span>¥{{ item.amount || 0 }}</span>
              <span>{{ item.description || '-' }}</span>
              <span>{{ item.costTime || '-' }}</span>
            </div>
          </div>
          <div class="admin-page__stats" style="margin-top: 14px">
            <article><span>成本总额</span><strong>¥{{ totalCostAmount }}</strong></article>
            <article><span>门店总收入</span><strong>¥{{ totalStoreIncome }}</strong></article>
            <article class="admin-page__stats-wide"><span>净收益(收入-成本)</span><strong>¥{{ netIncomeAmount }}</strong></article>
          </div>
        </el-tab-pane>

        <el-tab-pane label="公告管理" name="notices">
          <div class="admin-page__panel-head">
            <div>
              <p>公告管理</p>
              <span>维护首页公告内容与展示数量</span>
            </div>
          </div>
          <div class="admin-page__notice-tools">
            <div class="admin-page__notice-limit">
              <span>首页公告显示条数</span>
              <el-input-number v-model="noticeDisplayLimit" :min="5" :max="7" />
              <el-button class="admin-page__notice-entry-btn" @click="applyNoticeDisplayLimitPreset(5)">设为5条</el-button>
              <el-button class="admin-page__notice-entry-btn" @click="applyNoticeDisplayLimitPreset(7)">设为7条</el-button>
              <el-button type="primary" plain @click="saveNoticeDisplayLimit">保存条数</el-button>
            </div>
            <span class="admin-page__notice-selected">已勾选展示 {{ enabledNoticeCount }} 条</span>
          </div>
          <div class="admin-page__toolbar">
            <p class="admin-page__users-hint">下方列表显示全部历史公告（含启用/停用）。</p>
          </div>
          <div class="admin-page__filters admin-page__filters--notices">
            <el-input v-model="noticeForm.title" placeholder="公告标题（最多100字）" maxlength="100" show-word-limit />
            <el-input
              v-model="noticeForm.content"
              placeholder="公告内容（最多500字）"
              maxlength="500"
              show-word-limit
            />
          </div>
          <div class="admin-page__toolbar">
            <el-button @click="resetNoticeForm">重置</el-button>
            <el-button type="primary" @click="submitNotice">{{ noticeForm.id ? '更新公告' : '新增公告' }}</el-button>
          </div>
          <div class="admin-page__table admin-page__table--notices">
            <div class="admin-page__table-row admin-page__table-row--head admin-page__table-row--notices">
              <span>展示</span>
              <span>ID</span>
              <span>标题</span>
              <span>内容</span>
              <span>状态</span>
              <span>发布时间</span>
              <span>操作</span>
            </div>
            <div
              v-for="item in notices"
              :key="item.id"
              class="admin-page__table-row admin-page__table-row--notices"
            >
              <span>
                <el-checkbox
                  class="admin-page__notice-checkbox"
                  :model-value="item.status === '1'"
                  @change="(checked) => handleNoticeDisplayCheck(item, checked)"
                />
              </span>
              <span>{{ item.id }}</span>
              <span>{{ item.title }}</span>
              <span>{{ item.content }}</span>
              <span>{{ item.status === '1' ? '启用' : '停用' }}</span>
              <span>{{ item.publishTime || '-' }}</span>
              <span class="admin-page__ops">
                <el-button link type="primary" @click="openNoticeEdit(item)">编辑</el-button>
              </span>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-dialog v-model="userDialogVisible" width="560px" :title="userDialogTitle" class="admin-user-dialog">
      <el-form label-width="90px">
        <el-form-item v-if="userForm.role === 'admin'" label="管理员类型">
          <el-select v-model="userForm.adminType" popper-class="r304-select-dropdown">
            <el-option label="系统管理员" value="SYSTEM" />
            <el-option label="门店管理员" value="STORE" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="userForm.role === 'admin' && userForm.adminType === 'STORE'" label="绑定门店">
          <el-select v-model="userForm.storeId" placeholder="选择门店" popper-class="r304-select-dropdown">
            <el-option v-for="item in stores" :key="item.id" :label="item.storeName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input
            v-model="userForm.phone"
            :maxlength="userForm.role === 'admin' ? 50 : 11"
            placeholder=""
          />
        </el-form-item>
        <el-form-item v-if="userForm.role === 'admin'" :label="userForm.id ? '重置密码' : '登录密码'">
          <el-input
            v-model="userForm.password"
            type="password"
            show-password
            :placeholder="userForm.id ? '不修改请留空' : '请输入管理员密码'"
          />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="userForm.realName" placeholder="必填" maxlength="20" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="userForm.idCard" placeholder="必填" maxlength="18" />
        </el-form-item>
        <el-form-item label="账号状态">
          <el-select v-model="userForm.status" popper-class="r304-select-dropdown">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--ghost" @click="userDialogVisible = false">取消</el-button>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--primary" type="primary" @click="submitUser">保存</el-button>
      </template>
    </el-dialog>

    <AdminStoreCloseDialog
      v-model="storeCloseDialogVisible"
      :store="storeCloseTarget"
      @success="handleStoreCloseSuccess"
    />

    <el-dialog v-model="storeDialogVisible" width="620px" title="门店信息" class="admin-store-dialog">
      <el-form label-width="118px">
        <el-form-item label="门店名称"><el-input v-model="storeForm.storeName" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="storeForm.contactName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="storeForm.contactPhone" maxlength="11" /></el-form-item>
        <el-form-item label="城市">
          <el-input v-model="storeForm.city" placeholder="省 / 市 / 区，可由「地图选点」自动填入" />
        </el-form-item>
        <el-form-item label="地址">
          <div class="admin-store-address-row">
            <el-input
              v-model="storeForm.address"
              type="textarea"
              :rows="2"
              placeholder="详细地址；可点击「地图选点」在地图上搜索或点选，自动回填地址与经纬度"
            />
            <el-button type="primary" plain class="admin-store-map-btn" @click="openStoreMapPicker">地图选点</el-button>
          </div>
        </el-form-item>
        <el-form-item label="经纬度">
          <div class="admin-store-lnglat-row">
            <el-input v-model="storeForm.lng" placeholder="经度" />
            <el-input v-model="storeForm.lat" placeholder="纬度" />
          </div>
          <p class="admin-store-geo-microhint">建议通过「地图选点」填写，手写坐标易出错。</p>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="storeForm.status" popper-class="r304-select-dropdown">
            <el-option label="营业" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="店员登录账号">
          <el-input v-model="storeForm.staffUsername" maxlength="50" placeholder="每店唯一；留空表示不分配店员登录" clearable />
        </el-form-item>
        <el-form-item label="店员初始密码">
          <el-input
            v-model="storeForm.staffPassword"
            type="password"
            maxlength="64"
            show-password
            clearable
            :placeholder="
              storeForm.id
                ? storeForm.hadStaffAccount
                  ? '留空表示不修改密码'
                  : '尚未分配店员时，与账号一并填写'
                : '填写账号时必填'
            "
          />
        </el-form-item>
        <p class="admin-store-staff-hint">
          店员无需自行注册：新建门店若填写了店员账号，须同时设置初始密码；已有店员时改密码请填写新密码，留空则保留原密码。清空店员账号并保存将移除该店店员登录。
        </p>
      </el-form>
      <template #footer>
        <el-button class="admin-store-dialog__btn admin-store-dialog__btn--ghost" @click="storeDialogVisible = false">取消</el-button>
        <el-button class="admin-store-dialog__btn admin-store-dialog__btn--primary" type="primary" @click="submitStore">保存</el-button>
      </template>
    </el-dialog>

    <StoreMapPickerDialog
      v-model="storeMapPickerVisible"
      :lng="storeForm.lng"
      :lat="storeForm.lat"
      :address="storeForm.address"
      @pick="onStoreMapPick"
    />

    <el-dialog v-model="vehicleDialogVisible" width="780px" title="车辆信息" class="admin-vehicle-dialog">
      <el-form label-width="96px">
        <el-form-item label="车牌号"><el-input v-model="vehicleForm.plateNo" :disabled="!isSystemAdmin" /></el-form-item>
        <el-form-item label="品牌">
          <el-select
            v-model="vehicleForm.brand"
            :disabled="!isSystemAdmin"
            filterable
            allow-create
            default-first-option
            placeholder="可输入新品牌或选择已有品牌"
            popper-class="r304-select-dropdown"
          >
            <el-option v-for="item in vehicleBrandOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="车型">
          <el-select
            v-model="vehicleForm.modelName"
            :disabled="!isSystemAdmin"
            filterable
            allow-create
            default-first-option
            placeholder="可输入新车型或选择已有车型"
            popper-class="r304-select-dropdown"
          >
            <el-option v-for="item in vehicleModelOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="能源">
          <el-select
            v-model="vehicleForm.fuelType"
            filterable
            allow-create
            default-first-option
            placeholder="与租客端「能源」一致，如：汽油、纯电"
            popper-class="r304-select-dropdown"
          >
            <el-option v-for="item in vehicleFuelOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="配色">
          <el-input v-model="vehicleForm.color" maxlength="30" placeholder="如：黑色、银色（租客端展示）" />
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="座位数">
          <el-input-number
            v-model="vehicleForm.seatCount"
            :min="2"
            :max="99"
            :step="1"
            controls-position="right"
            style="width: 100%"
            placeholder="与租客端座位展示一致"
          />
        </el-form-item>
        <el-form-item label="所属门店">
          <el-select
            v-model="vehicleForm.storeId"
            :disabled="!isSystemAdmin"
            filterable
            clearable
            placeholder="可不选门店（不选则标记未发放）"
            popper-class="r304-select-dropdown"
          >
            <el-option
              v-for="item in stores"
              :key="item.id"
              :label="item.storeName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="vehicleForm.id && isSystemAdmin" label="状态">
          <el-select v-model="vehicleForm.status" popper-class="r304-select-dropdown">
            <el-option label="待租" value="0" />
            <el-option label="已租" value="1" />
            <el-option label="待调配" value="2" />
            <el-option label="回港中" value="3" />
            <el-option label="保养中" value="4" />
            <el-option label="事故待修" value="5" />
            <el-option label="停运" value="6" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="租金">
          <div class="admin-vehicle-price-row">
            <el-select v-model="vehiclePriceUnit" popper-class="r304-select-dropdown" style="width: 120px">
              <el-option label="按小时" value="HOUR" />
              <el-option label="按天" value="DAY" />
              <el-option label="按月" value="MONTH" />
            </el-select>
            <el-input v-model="vehiclePriceInput" placeholder="请输入租金" />
          </div>
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="押金">
          <el-input-number
            v-model="vehicleForm.depositAmount"
            :min="0"
            :max="9999999"
            :precision="2"
            :step="100"
            controls-position="right"
            style="width: 100%"
            placeholder="与客户端车辆卡片展示的押金一致"
          />
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="品牌 logo" class="admin-vehicle-form__logo-block">
          <el-select
            popper-class="r304-select-dropdown"
            v-model="vehicleForm.brandLogo"
            filterable
            :filter-method="handleBrandLogoFilter"
            @visible-change="handleBrandLogoDropdownVisibleChange"
            clearable
            placeholder="可选"
            style="width: 100%"
          >
            <el-option
              v-for="opt in filteredBrandLogoSelectOptions"
              :key="`${opt.value}-${opt.label}`"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
          <div class="admin-vehicle-images__typed-card admin-vehicle-logo__upload-card">
            <el-upload
              class="admin-vehicle-upload admin-vehicle-upload--logo"
              drag
              :show-file-list="false"
              :http-request="handleVehicleBrandLogoUpload"
              accept=".jpg,.jpeg,.png,.webp,.gif,image/jpeg,image/png,image/webp,image/gif"
            >
              <div class="el-upload__text">上传自定义 logo<em>（点击或拖拽）</em></div>
            </el-upload>
            <p class="admin-vehicle-upload__tip">logo 仅支持 1 张，单张不超过 8MB。已上传时需先删除再上传。</p>
            <p class="admin-vehicle-images__status">{{ hasCustomBrandLogo ? '已上传' : '未上传' }}</p>
            <div class="admin-vehicle-images__typed-actions">
              <el-button
                size="small"
                class="admin-vehicle-images__btn admin-vehicle-images__btn--preview"
                :disabled="!hasCustomBrandLogo"
                @click="previewVehicleImage(vehicleForm.brandLogo)"
              >
                预览
              </el-button>
              <el-button
                size="small"
                class="admin-vehicle-images__btn admin-vehicle-images__btn--remove"
                :disabled="!vehicleForm.brandLogo"
                @click="clearVehicleBrandLogo"
              >
                删除
              </el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item v-if="isSystemAdmin" label="车辆照片" class="admin-vehicle-form__photos-block">
          <div class="admin-vehicle-images__typed-grid">
            <div v-for="slot in VEHICLE_PHOTO_SLOTS" :key="slot.key" class="admin-vehicle-images__typed-card">
              <p class="admin-vehicle-images__typed-title">{{ slot.label }}</p>
              <el-upload
                class="admin-vehicle-upload admin-vehicle-upload--slot"
                drag
                :show-file-list="false"
                :http-request="(options) => handleVehicleImageUploadByType(options, slot.key)"
                accept=".jpg,.jpeg,.png,.webp,.gif,image/jpeg,image/png,image/webp,image/gif"
              >
                <div class="el-upload__text">上传{{ slot.label }}<em>（点击或拖拽）</em></div>
                <template #tip>
                  <p class="admin-vehicle-upload__tip">单张不超过 8MB，支持 jpg/png/webp/gif。</p>
                </template>
              </el-upload>
              <p class="admin-vehicle-images__status">{{ vehiclePhotoSlots[slot.key] ? '已上传' : '未上传' }}</p>
              <div class="admin-vehicle-images__typed-actions">
                <el-button
                  size="small"
                  class="admin-vehicle-images__btn admin-vehicle-images__btn--preview"
                  :disabled="!vehiclePhotoSlots[slot.key]"
                  @click="previewVehicleImage(vehiclePhotoSlots[slot.key])"
                >
                  预览
                </el-button>
                <el-button
                  size="small"
                  class="admin-vehicle-images__btn admin-vehicle-images__btn--remove"
                  :disabled="!vehiclePhotoSlots[slot.key]"
                  @click="clearVehicleImageSlot(slot.key)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>
          <div class="admin-vehicle-images__extra-upload-row">
            <el-upload
              class="admin-vehicle-upload admin-vehicle-upload--extra"
              drag
              :show-file-list="false"
              :http-request="handleVehicleImageUpload"
              accept=".jpg,.jpeg,.png,.webp,.gif,image/jpeg,image/png,image/webp,image/gif"
              style="margin-top: 8px"
            >
              <div class="el-upload__text">上传附加照片<em>（点击或拖拽）</em></div>
              <template #tip>
                <p class="admin-vehicle-upload__tip">
                  轮播顺序：正面 → 侧面 → 车尾 → 内饰 → 附加照片。可继续补充附加图。
                </p>
              </template>
            </el-upload>
            <div class="admin-vehicle-images__clear-row">
              <el-button
                size="small"
                class="admin-vehicle-images__btn admin-vehicle-images__btn--clear"
                @click="clearVehicleImages"
              >
                清空全部照片
              </el-button>
            </div>
          </div>
          <div style="margin-top: 10px">
            <div v-for="(img, idx) in vehicleImageExtras" :key="`${img}-${idx}`" class="admin-vehicle-images__row">
              <span class="admin-vehicle-images__index">附加{{ idx + 1 }}</span>
              <span class="admin-vehicle-images__status">已上传</span>
              <el-button size="small" class="admin-vehicle-images__btn admin-vehicle-images__btn--preview" @click="previewVehicleImage(img)">预览</el-button>
              <el-button size="small" class="admin-vehicle-images__btn admin-vehicle-images__btn--remove" @click="removeExtraVehicleImageAt(idx)">删除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="详细信息">
          <el-input
            v-model="vehicleForm.remark"
            type="textarea"
            :rows="5"
            maxlength="255"
            show-word-limit
            placeholder="填写车辆配置信息，例如：高配、排量、驱动形式、选装包、内饰配置等（租客端车辆卡片展示）。"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="admin-vehicle-dialog__btn admin-vehicle-dialog__btn--ghost" @click="vehicleDialogVisible = false">取消</el-button>
        <el-button class="admin-vehicle-dialog__btn admin-vehicle-dialog__btn--primary" type="primary" @click="submitVehicle">
          {{ isSystemAdmin ? '保存' : '保存详细信息' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="replaceBrandLogoDialogVisible" width="560px" title="更换品牌logo" class="admin-vehicle-dialog">
      <el-form label-width="96px">
        <el-form-item label="更换品牌logo">
          <el-select
            v-model="replaceBrandLogoForm.targetBrand"
            filterable
            placeholder="选择需要更换logo的品牌"
            popper-class="r304-select-dropdown"
          >
            <el-option
              v-for="item in existingBrandLogoOptions"
              :key="`replace-target-${item.brand}`"
              :label="item.label"
              :value="item.brand"
            />
          </el-select>
          <p class="admin-vehicle-logo__hint">将批量覆盖所选品牌名下所有车辆的 logo。</p>
          <el-upload
            class="admin-vehicle-upload admin-vehicle-upload--logo"
            drag
            :show-file-list="false"
            :http-request="handleReplaceBrandLogoUpload"
            accept=".jpg,.jpeg,.png,.webp,.gif,image/jpeg,image/png,image/webp,image/gif"
          >
            <div class="el-upload__text">上传替换 logo<em>（点击或拖拽）</em></div>
          </el-upload>
          <div class="admin-vehicle-logo__actions-row">
            <div class="admin-vehicle-images__typed-actions">
              <el-button
                size="small"
                class="admin-vehicle-images__btn admin-vehicle-images__btn--preview"
                :disabled="!replaceBrandLogoForm.brandLogo"
                @click="previewVehicleImage(replaceBrandLogoForm.brandLogo)"
              >
                预览
              </el-button>
              <el-button
                size="small"
                class="admin-vehicle-images__btn admin-vehicle-images__btn--remove"
                :disabled="!replaceBrandLogoForm.brandLogo"
                @click="replaceBrandLogoForm.brandLogo = ''"
              >
                删除
              </el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="admin-vehicle-dialog__btn admin-vehicle-dialog__btn--ghost" @click="replaceBrandLogoDialogVisible = false">取消</el-button>
        <el-button class="admin-vehicle-dialog__btn admin-vehicle-dialog__btn--primary" type="primary" @click="submitReplaceBrandLogo">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="storeDetailDialogVisible" width="720px" title="门店详情">
      <div class="admin-page__table" v-if="storeDetail">
        <div class="admin-page__table-row admin-page__table-row--head">
          <span>门店</span><span>总车辆</span><span>待租</span><span>租赁中</span><span>待调配</span><span>回港中</span><span>异常池</span>
        </div>
        <div class="admin-page__table-row">
          <span>{{ storeDetail.storeName }}</span>
          <span>{{ storeDetail.totalVehicles || 0 }}</span>
          <span>{{ storeDetail.availableVehicles || 0 }}</span>
          <span>{{ storeDetail.rentingVehicles || 0 }}</span>
          <span>{{ storeDetail.dispatchVehicles || 0 }}</span>
          <span>{{ storeDetail.returningVehicles || 0 }}</span>
          <span>{{ (storeDetail.maintenanceVehicles || 0) + (storeDetail.accidentVehicles || 0) + (storeDetail.suspendedVehicles || 0) }}</span>
        </div>
      </div>
      <p v-if="storeDetailIssueHints.length" style="margin-top: 12px; color: #d9b06a">
        异常定位建议：{{ storeDetailIssueHints.join('；') }}
      </p>
    </el-dialog>

    <el-dialog v-model="costDialogVisible" width="520px" title="新增成本记录">
      <el-form label-width="90px">
        <el-form-item label="门店">
          <el-select v-model="costForm.storeId" popper-class="r304-select-dropdown">
            <el-option v-for="item in stores" :key="item.id" :label="item.storeName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车辆">
          <el-select v-model="costForm.vehicleId" popper-class="r304-select-dropdown">
            <el-option v-for="item in vehicles" :key="item.id" :label="`${item.plateNo} ${item.brand} ${item.modelName}`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="costForm.costType" popper-class="r304-select-dropdown">
            <el-option label="保养" value="MAINTAIN" />
            <el-option label="事故" value="ACCIDENT" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额"><el-input v-model="costForm.amount" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="costForm.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="costDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCost">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dispatchRequestDialogVisible" width="560px" title="申请派车" class="dispatch-request-dialog">
      <el-form label-width="110px">
        <el-form-item label="目标车型">
          <el-input v-model="dispatchRequestForm.targetModelName" maxlength="120" placeholder="例如：宝马 5系 / SUV" />
        </el-form-item>
        <el-form-item label="期望数量">
          <el-input-number v-model="dispatchRequestForm.desiredCount" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="紧急程度">
          <el-radio-group v-model="dispatchRequestForm.urgencyLevel">
            <el-radio :value="1">低</el-radio>
            <el-radio :value="2">中</el-radio>
            <el-radio :value="3">高</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="申请原因">
          <el-input
            v-model="dispatchRequestForm.reason"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="说明库存风险、车型缺口或活动需求"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="dispatch-request-dialog__cancel" @click="dispatchRequestDialogVisible = false">取消</el-button>
        <el-button class="dispatch-request-dialog__confirm" type="primary" @click="submitDispatchRequest">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dispatchReviewDialogVisible" width="620px" title="审核派车申请" class="admin-user-dialog dispatch-review-dialog">
      <el-form label-width="110px">
        <el-form-item label="审核动作">
          <el-radio-group v-model="dispatchReviewForm.action" class="dispatch-review-dialog__action">
            <el-radio value="APPROVE">通过并派发</el-radio>
            <el-radio value="REJECT">驳回申请</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="dispatchReviewForm.action === 'APPROVE'" label="派发车辆">
          <el-select
            v-model="dispatchReviewForm.vehicleId"
            filterable
            clearable
            placeholder="选择可派发车辆"
            popper-class="r304-select-dropdown"
          >
            <el-option
              v-for="v in dispatchVehicleCandidates"
              :key="`dispatch-vehicle-${v.id}`"
              :label="`${v.storeName} / ${v.plateNo} / ${v.brand} ${v.modelName}`"
              :value="v.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input
            v-model="dispatchReviewForm.reviewerNote"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="可填写审批意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--ghost" @click="dispatchReviewDialogVisible = false">
          取消
        </el-button>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--primary" type="primary" @click="submitDispatchReview">
          确认处理
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="maintenanceRequestDialogVisible" width="620px" title="上报维保申请" class="admin-user-dialog">
      <el-form label-width="110px">
        <el-form-item label="车辆">
          <el-select
            v-model="maintenanceRequestForm.vehicleId"
            filterable
            clearable
            placeholder="选择本门店车辆"
            popper-class="r304-select-dropdown"
          >
            <el-option
              v-for="v in maintenanceVehicleOptions"
              :key="`maintenance-vehicle-${v.id}`"
              :label="`${v.plateNo} / ${v.brand} ${v.modelName}`"
              :value="v.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="maintenanceRequestForm.costType" popper-class="r304-select-dropdown">
            <el-option label="保养" value="MAINTAIN" />
            <el-option label="事故" value="ACCIDENT" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="预估费用">
          <el-input v-model="maintenanceRequestForm.estimatedCost" placeholder="请输入金额" />
        </el-form-item>
        <el-form-item label="发生时间">
          <el-date-picker
            v-model="maintenanceRequestForm.occurredTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            popper-class="maintenance-datetime-popper"
            placeholder="可选，不填默认当前时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="问题描述">
          <el-input
            v-model="maintenanceRequestForm.issueDesc"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="请填写故障现象、保养原因等"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--ghost" @click="maintenanceRequestDialogVisible = false">取消</el-button>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--primary" type="primary" @click="submitMaintenanceRequest">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="maintenanceReviewDialogVisible" width="620px" title="审核维保申请" class="admin-user-dialog">
      <el-form label-width="110px">
        <el-form-item label="审核动作">
          <el-radio-group v-model="maintenanceReviewForm.action" class="dispatch-review-dialog__action">
            <el-radio value="APPROVE">通过</el-radio>
            <el-radio value="REJECT">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="maintenanceReviewForm.action === 'APPROVE'" label="实际费用">
          <el-input v-model="maintenanceReviewForm.actualCost" placeholder="可填写实际费用，不填按预估费用入账" />
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input
            v-model="maintenanceReviewForm.reviewerNote"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="可填写审批意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--ghost" @click="maintenanceReviewDialogVisible = false">取消</el-button>
        <el-button class="admin-user-dialog__btn admin-user-dialog__btn--primary" type="primary" @click="submitMaintenanceReview">确认处理</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="financeExportDialogVisible" width="560px" title="导出财务 Excel" class="finance-export-dialog">
      <el-form label-width="96px">
        <el-form-item label="导出范围">
          <el-radio-group v-model="financeExportScope" class="finance-export-dialog__scope">
            <el-radio value="all" :disabled="!isSystemAdmin">全部门店</el-radio>
            <el-radio value="single" :disabled="!isSystemAdmin">单门店</el-radio>
            <el-radio value="multiple" :disabled="!isSystemAdmin">多门店</el-radio>
            <el-radio value="current" :disabled="isSystemAdmin">当前门店</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="financeExportScope === 'single'" label="选择门店">
          <el-select
            v-model="financeExportSingleStoreId"
            class="finance-export-dialog__store-select"
            placeholder="输入关键词搜索门店"
            popper-class="r304-select-dropdown"
            filterable
            clearable
            :filter-method="handleFinanceExportStoreFilter"
          >
            <el-option
              v-for="item in financeExportStoreOptions"
              :key="item.id"
              :label="financeExportStoreLabel(item)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="financeExportScope === 'multiple'" label="选择门店">
          <el-select
            v-model="financeExportStoreIds"
            class="finance-export-dialog__store-select"
            multiple
            collapse-tags
            collapse-tags-tooltip
            filterable
            clearable
            placeholder="输入关键词搜索并多选门店"
            popper-class="r304-select-dropdown"
            :filter-method="handleFinanceExportStoreFilter"
          >
            <el-option
              v-for="item in financeExportStoreOptions"
              :key="item.id"
              :label="financeExportStoreLabel(item)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <p class="admin-page__finance-export-hint">
          {{
            isSystemAdmin
              ? '系统管理员可导出全部、单门店或多门店财务数据。'
              : '门店管理员仅可导出当前门店财务数据。'
          }}
        </p>
      </el-form>
      <template #footer>
        <el-button class="finance-export-dialog__cancel" @click="financeExportDialogVisible = false">取消</el-button>
        <el-button class="finance-export-dialog__confirm" type="primary" @click="handleAdminFinanceExport">确认导出</el-button>
      </template>
    </el-dialog>
    </template>
  </section>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import {
  createAdminDispatchRequest,
  createAdminMaintenanceRequest,
  fetchAdminDashboard,
  fetchAdminDispatchRequests,
  fetchAdminFinances,
  fetchAdminMaintenanceRequests,
  downloadAdminFinanceExport,
  uploadAdminFinanceImport,
  fetchAdminStoreDetail,
  fetchAdminStoreRevenue,
  fetchAdminRevenueTrend,
  fetchAdminVehicleCosts,
  fetchAdminOrders,
  fetchAdminReturnRequests,
  fetchAdminStores,
  fetchAdminStoreBusinessLogs,
  fetchAdminStoreUsers,
  fetchAdminUsers,
  fetchAdminVehicles,
  reviewAdminMaintenanceRequest,
  reviewAdminDispatchRequest,
  fetchAdminVehicleBrandLogos,
  fetchAdminNotices,
  fetchAdminNoticeDisplayLimit,
  fetchAdminTenantHomeVideo,
  fetchAdminSiteFavicon,
  fetchAdminSiteBrandLogo,
  fetchAdminSystemIntro,
  saveAdminNotice,
  saveAdminStore,
  saveAdminUser,
  saveAdminVehicleCost,
  saveAdminVehicle,
  replaceAdminVehicleBrandLogo,
  updateAdminNoticeDisplayLimit,
  updateAdminTenantHomeVideo,
  updateAdminSiteFavicon,
  updateAdminSiteBrandLogo,
  updateAdminSystemIntro,
  updateAdminSystemMaintenanceStatus,
  updateAdminNoticeStatus,
  updateAdminUserStatus
} from '../services/admin'
import { fetchSystemStatus } from '../services/notice'
import { applySiteFavicon } from '../utils/siteFavicon'
import { resolveMediaUrl } from '../utils/mediaUrl'
import { resolveVehicleImageUrl } from '../utils/vehicleGallery'
import { VEHICLE_FUEL_OPTIONS } from '../utils/vehicleFuel'
import http from '../services/http'
import { adminLogout } from '../services/auth'
import { clearAdminSession, resolveAdminAuthState, setAdminSession } from '../services/session'
import AdminLoginDialog from '../components/AdminLoginDialog.vue'
import AdminStoreCloseDialog from '../components/AdminStoreCloseDialog.vue'
import StoreMapPickerDialog from '../components/StoreMapPickerDialog.vue'

const amapJsKey = import.meta.env.VITE_AMAP_JS_KEY || ''
const route = useRoute()
const router = useRouter()
const initialAdminAuth = resolveAdminAuthState()
const adminSession = ref(initialAdminAuth.session)
const adminAuthed = ref(initialAdminAuth.authed)
const adminLoginOpen = ref(initialAdminAuth.loginOpen)

const activeTab = ref('overview')
const ALL_VALUE = '__ALL__'
const FEATURE_TAB_MAP = {
  stores: 'stores',
  users: 'users',
  'store-users': 'storeUsers',
  vehicles: 'vehicles',
  orders: 'orders',
  finance: 'finances',
  notices: 'notices',
  dispatch: 'dispatch',
  maintenance: 'maintenance'
}
const FEATURE_META_MAP = {
  stores: { title: '门店管理', desc: '查看并维护门店资料、负责人和状态。' },
  users: { title: '用户管理', desc: '集中管理租户与店员账号状态。' },
  'store-users': { title: '门店用户', desc: '查看当前门店租车客户与实时订单状态。' },
  vehicles: { title: '车辆管理', desc: '维护车辆信息、状态和图片资源。' },
  orders: { title: '订单管理', desc: '查看订单状态与结算过程数据。' },
  finance: { title: '财务管理', desc: '查看收入、押金和财务流水。' },
  notices: { title: '公告管理', desc: '维护首页公告内容与展示条数。' },
  dispatch: { title: '派车审批', desc: '审核门店派车申请并执行车辆派发。' },
  maintenance: { title: '维保审批', desc: '审核门店上报的维修保养申请并同步状态/费用。' }
}
const dashboard = reactive({})
const orders = ref([])
const finances = ref([])
const returnRequests = ref([])
const overviewFinanceCategory = ref('ALL')
const users = ref([])
const storeUsers = ref([])
const stores = ref([])
const storeBusinessLogsMap = ref({})
const storeBusinessLogExpandedId = ref(null)
const storeBusinessLogLoadingId = ref(null)
const vehicles = ref([])
const dispatchRequests = ref([])
const maintenanceRequests = ref([])
const notices = ref([])
const noticeDisplayLimit = ref(5)
const maintenanceStatus = ref('0')
const tenantHomeVideoUrl = ref('')
const tenantHomeVideoDraft = ref('')
const tenantHomeVideoSaving = ref(false)
const siteFaviconUrl = ref('')
const siteFaviconDraft = ref('')
const siteFaviconSaving = ref(false)
const siteBrandLogoUrl = ref('')
const siteBrandLogoDraft = ref('')
const siteBrandLogoSaving = ref(false)
const systemIntroText = ref('')
const systemIntroDraft = ref('')
const systemIntroSaving = ref(false)

const userDialogVisible = ref(false)
const storeDialogVisible = ref(false)
const storeCloseDialogVisible = ref(false)
const storeCloseTarget = ref(null)
const storeMapPickerVisible = ref(false)
const vehicleDialogVisible = ref(false)
const replaceBrandLogoDialogVisible = ref(false)
const storeDetailDialogVisible = ref(false)
const costDialogVisible = ref(false)
const dispatchRequestDialogVisible = ref(false)
const dispatchReviewDialogVisible = ref(false)
const maintenanceRequestDialogVisible = ref(false)
const maintenanceReviewDialogVisible = ref(false)
const financeExportDialogVisible = ref(false)
const financeExportScope = ref('all')
const financeExportSingleStoreId = ref(null)
const financeExportStoreIds = ref([])
const financeExportStoreKeyword = ref('')

const orderQuery = reactive({
  orderNo: '',
  customerPhone: '',
  orderStatus: ALL_VALUE
})
const userTypeFilter = ref(ALL_VALUE)
const userStoreFilter = ref(ALL_VALUE)
const storeUserKeyword = ref('')
const storeIdFilter = ref(ALL_VALUE)
const STORE_USERS_SYNC_EVENT = 'admin-store-users:refresh'
const STORE_USERS_SYNC_KEY = 'adminStoreUsersDirtyAt'
const STORE_USERS_POLL_MS = 15_000
let storeUsersPollTimer = null

const financeQuery = reactive({
  storeId: ALL_VALUE,
  orderNo: '',
  customerPhone: '',
  paymentMethod: ALL_VALUE,
  depositStatus: ALL_VALUE
})

const orderPage = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

const financePage = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

const vehicleFilter = reactive({
  storeId: ALL_VALUE,
  brand: '',
  status: ALL_VALUE,
  keyword: ''
})
const storeStatusFilter = ref(ALL_VALUE)

const costQuery = reactive({
  storeId: ALL_VALUE,
  costType: ALL_VALUE
})
const dispatchRequestForm = reactive({
  targetModelName: '',
  desiredCount: 1,
  urgencyLevel: 2,
  reason: ''
})
const dispatchReviewForm = reactive({
  requestId: null,
  action: 'APPROVE',
  vehicleId: null,
  reviewerNote: ''
})
const maintenanceRequestForm = reactive({
  vehicleId: null,
  costType: 'MAINTAIN',
  issueDesc: '',
  estimatedCost: '',
  occurredTime: ''
})
const maintenanceReviewForm = reactive({
  requestId: null,
  action: 'APPROVE',
  actualCost: '',
  reviewerNote: ''
})

const userForm = reactive({
  id: null,
  role: 'user',
  adminType: 'SYSTEM',
  storeId: null,
  phone: '',
  nickname: '',
  password: '',
  realName: '',
  idCard: '',
  realNameStatus: 0,
  status: 1
})

const storeForm = reactive({
  id: null,
  storeName: '',
  contactName: '',
  contactPhone: '',
  city: '',
  address: '',
  lng: '',
  lat: '',
  status: 1,
  staffUsername: '',
  staffPassword: '',
  hadStaffAccount: false
})

const vehicleFuelOptions = VEHICLE_FUEL_OPTIONS

const vehicleForm = reactive({
  id: null,
  vehicleNo: '',
  plateNo: '',
  brand: '',
  modelName: '',
  fuelType: '汽油',
  color: '',
  seatCount: 5,
  storeId: null,
  status: '0',
  dailyPrice: '',
  depositAmount: 0,
  brandLogo: '',
  coverImage: '',
  remark: ''
})
const replaceBrandLogoForm = reactive({
  targetBrand: '',
  brandLogo: ''
})
const vehicleImageExtras = ref([])
const vehiclePriceUnit = ref('DAY')
const vehiclePriceInput = ref('')
const vehiclePhotoSlots = reactive({
  front: '',
  side: '',
  rear: '',
  interior: ''
})
const VEHICLE_PHOTO_SLOTS = [
  { key: 'front', label: '正面照' },
  { key: 'side', label: '侧面照' },
  { key: 'rear', label: '车尾照' },
  { key: 'interior', label: '内饰照' }
]

const storeRevenueRows = ref([])
const storeDetail = ref(null)
const trendGranularity = ref('day')
const trendRows = ref([])
const costRows = ref([])
const costForm = reactive({
  id: null,
  vehicleId: null,
  storeId: null,
  costType: 'MAINTAIN',
  amount: '',
  description: ''
})

const brandLogoHistoryOptions = ref([])
const brandLogoFilterKeyword = ref('')
const vehicleBrandOptions = computed(() => {
  return Array.from(
    new Set(
      vehicles.value
        .map((item) => String(item.brand || '').trim())
        .filter(Boolean)
    )
  ).sort((a, b) => a.localeCompare(b, 'zh-Hans-CN'))
})
const vehicleModelOptions = computed(() => {
  const selectedBrand = normalizeBrandText(vehicleForm.brand)
  const rows = vehicles.value.filter((item) => {
    if (!selectedBrand) {
      return true
    }
    return normalizeBrandText(item.brand) === selectedBrand
  })
  return Array.from(
    new Set(
      rows
        .map((item) => String(item.modelName || '').trim())
        .filter(Boolean)
    )
  ).sort((a, b) => a.localeCompare(b, 'zh-Hans-CN'))
})
const brandLogoSelectOptions = computed(() => {
  return brandLogoHistoryOptions.value.map((item) => ({
    label: `${item.brand}（历史品牌）`,
    value: item.logo
  }))
})
const existingBrandLogoOptions = computed(() => {
  return brandLogoHistoryOptions.value.map((item) => ({
    brand: item.brand,
    label: `${item.brand}（当前已配置）`
  }))
})
const filteredBrandLogoSelectOptions = computed(() => {
  const keyword = String(brandLogoFilterKeyword.value || '').trim()
  if (!keyword) {
    return brandLogoSelectOptions.value
  }
  return brandLogoSelectOptions.value.filter((item) => String(item.label || '').includes(keyword))
})

const hasCustomBrandLogo = computed(() => {
  const v = String(vehicleForm.brandLogo || '').trim()
  return !!v
})

const vehicleBrandLogoHint = computed(() => {
  const v = String(vehicleForm.brandLogo || '').trim()
  if (!v) return '未设置时将显示品牌文字占位。'
  return '当前为自定义地址（上传或手填）。可清空后重新选择或上传。'
})

function normalizeBrandText(text) {
  return String(text || '').trim().toLowerCase()
}

function handleBrandLogoFilter(input) {
  brandLogoFilterKeyword.value = String(input || '').trim()
}

function handleBrandLogoDropdownVisibleChange(visible) {
  if (!visible) {
    brandLogoFilterKeyword.value = ''
  }
}

function convertDailyPriceToInput(dailyPrice, unit) {
  const daily = Number(dailyPrice || 0)
  if (!Number.isFinite(daily)) return ''
  if (unit === 'HOUR') return (daily / 24).toFixed(2)
  if (unit === 'MONTH') return (daily * 30).toFixed(2)
  return String(daily)
}

function convertInputToDailyPrice(priceValue, unit) {
  const price = Number(priceValue)
  if (!Number.isFinite(price) || price <= 0) return NaN
  if (unit === 'HOUR') return Number((price * 24).toFixed(2))
  if (unit === 'MONTH') return Number((price / 30).toFixed(2))
  return Number(price.toFixed(2))
}

function splitVehicleImagePaths(value) {
  return String(value || '')
    .split(/[,|;\n，]+/)
    .map((v) => v.trim())
    .filter(Boolean)
}

function syncVehicleImageEntries(list) {
  vehicleForm.coverImage = list.join(',')
}

function appendVehicleImage(url) {
  vehicleImageExtras.value.push(String(url || '').trim())
  syncCoverImageFromUi()
}

function syncCoverImageFromUi() {
  const ordered = VEHICLE_PHOTO_SLOTS.map((slot) => vehiclePhotoSlots[slot.key]).filter(Boolean)
  syncVehicleImageEntries([...ordered, ...vehicleImageExtras.value.filter(Boolean)])
}

function removeExtraVehicleImageAt(index) {
  vehicleImageExtras.value.splice(index, 1)
  syncCoverImageFromUi()
}

function clearVehicleImageSlot(slotKey) {
  vehiclePhotoSlots[slotKey] = ''
  syncCoverImageFromUi()
}

async function clearVehicleImages() {
  const hasAny = VEHICLE_PHOTO_SLOTS.some((slot) => vehiclePhotoSlots[slot.key]) || vehicleImageExtras.value.length
  if (!hasAny) {
    return
  }
  try {
    await ElMessageBox.confirm('确认清空当前车辆的全部照片记录吗？', '清空照片', {
      type: 'warning',
      confirmButtonText: '确认清空',
      cancelButtonText: '取消'
    })
    VEHICLE_PHOTO_SLOTS.forEach((slot) => {
      vehiclePhotoSlots[slot.key] = ''
    })
    vehicleImageExtras.value = []
    syncCoverImageFromUi()
  } catch {
    // 用户取消
  }
}

function previewVehicleImage(path) {
  const p = String(path || '').trim()
  if (!p) {
    return
  }
  const url = resolveVehicleImageUrl(p, '')
  if (!url) {
    return
  }
  window.open(url, '_blank', 'noopener')
}

const noticeForm = reactive({
  id: null,
  title: '',
  content: '',
  status: '1',
  sortNo: 0
})

const orderStatusTextMap = {
  0: '待支付',
  1: '待取车',
  2: '租赁中',
  3: '待核验',
  4: '已完成',
  5: '已取消'
}

const vehicleStatusTextMap = {
  0: '待租',
  1: '已租',
  2: '待调配',
  3: '回港中',
  4: '保养中',
  5: '事故待修',
  6: '停运'
}

const vehicleStatusOptions = Object.entries(vehicleStatusTextMap).map(([value, label]) => ({ value, label }))

function vehicleStatusTagClass(vehicle) {
  if (isUnissuedVehicle(vehicle)) {
    return 'admin-page__vehicle-status-tag--unissued'
  }
  return `admin-page__vehicle-status-tag--${String(vehicle?.status ?? 'unknown')}`
}

function vehicleStatusDisplayText(vehicle) {
  if (isUnissuedVehicle(vehicle)) {
    return '未发放'
  }
  return vehicleStatusTextMap[vehicle?.status] || vehicle?.status
}

function isValidChinaMobilePhone(phone) {
  return /^1\d{10}$/.test(String(phone || '').trim())
}

function maskPhone(value) {
  const phone = String(value || '').trim()
  if (!isValidChinaMobilePhone(phone)) {
    return phone || '—'
  }
  return `${phone.slice(0, 3)}****${phone.slice(7)}`
}

function validatePhoneIfPresent(phone, label) {
  const value = String(phone || '').trim()
  if (!value) return true
  if (!isValidChinaMobilePhone(value)) {
    ElMessage.warning(`${label}需为 11 位数字手机号`)
    return false
  }
  return true
}

const overviewFinances = computed(() => {
  if (overviewFinanceCategory.value === 'ALL') {
    return finances.value
  }
  if (overviewFinanceCategory.value === 'PENDING') {
    return finances.value.filter((item) => Number(item.financeStatus) !== 1)
  }
  return finances.value.filter((item) => normalizePaymentMethod(item.paymentMethod) === overviewFinanceCategory.value)
})

function normalizePaymentMethod(method) {
  return String(method || '').trim().toLowerCase()
}

function sanitizeFilterValue(value) {
  return value === ALL_VALUE ? undefined : value
}

function paymentMethodText(method) {
  const normalized = normalizePaymentMethod(method)
  const map = {
    wechat: '微信',
    alipay: '支付宝',
    cash: '现金',
    bank: '银行卡',
    offline: '线下'
  }
  return map[normalized] || method || '-'
}

function settlementStatusText(status) {
  const map = {
    0: '待缴纳罚金',
    1: '已结算完成',
    2: '待店员确认完成',
    3: '待录入结算'
  }
  return map[Number(status)] || '待处理'
}

function depositStatusText(status) {
  const map = {
    NONE: '未涉及押金',
    HELD: '已收取',
    PENDING_REFUND: '待退还',
    REFUNDED: '已退还',
    UNPAID: '未收齐'
  }
  return map[String(status || '').toUpperCase()] || '-'
}

function costTypeText(type) {
  const map = {
    MAINTAIN: '保养',
    ACCIDENT: '事故',
    OTHER: '其他'
  }
  return map[type] || type || '-'
}

function formatAdminDateTime(value) {
  if (!value) return '-'
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return String(value)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function formatAdminTimeOnly(value) {
  if (!value) return '-'
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return String(value)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function storeBusinessWindowFullText(item) {
  if (!item?.businessStartTime && !item?.businessPauseTime) {
    return '—'
  }
  const start = formatAdminDateTime(item.businessStartTime)
  const pause = formatAdminDateTime(item.businessPauseTime)
  return `${start} ~ ${pause === '-' ? '进行中' : pause}`
}

function storeBusinessWindowText(item) {
  if (!item?.businessStartTime && !item?.businessPauseTime) {
    return '—'
  }
  const start = formatAdminTimeOnly(item.businessStartTime)
  const pause = formatAdminTimeOnly(item.businessPauseTime)
  return `${start} ~ ${pause === '-' ? '进行中' : pause}`
}

function businessActionText(action) {
  const normalized = String(action || '').toUpperCase()
  if (normalized === 'OPEN') return '开始营业'
  if (normalized === 'PAUSE') return '暂停营业'
  if (normalized === 'CLOSED') return '永久关闭'
  if (normalized === 'REOPEN') return '重新开业'
  return action || '状态变更'
}

function storeStatusText(item) {
  const status = Number(item?.status)
  if (status === 2) return '已关闭'
  if (status === 1) return '营业'
  return '停用'
}

function openStoreCloseDialog(item) {
  if (!item?.id) return
  storeCloseTarget.value = item
  storeCloseDialogVisible.value = true
}

async function handleStoreCloseSuccess() {
  await Promise.all([loadStores(), loadDashboard()])
}

const isFeaturePage = computed(() => Boolean(route.params.featureKey))
const isSystemAdmin = computed(() => (adminSession.value?.adminType || 'SYSTEM').toUpperCase() === 'SYSTEM')
const currentFeatureTitle = computed(() => FEATURE_META_MAP[String(route.params.featureKey || '')]?.title || '功能页面')
const currentFeatureDesc = computed(() => FEATURE_META_MAP[String(route.params.featureKey || '')]?.desc || '查看对应管理功能。')

const revenueTrendValues = computed(() => trendRows.value.map((item) => Number(item.revenueAmount || 0)))
const revenueTrendMin = computed(() => (revenueTrendValues.value.length ? Math.min(...revenueTrendValues.value) : 0))
const revenueTrendMax = computed(() => (revenueTrendValues.value.length ? Math.max(...revenueTrendValues.value) : 0))
const revenueTrendPoints = computed(() => {
  const values = revenueTrendValues.value
  if (!values.length) {
    return '0,24 100,24'
  }
  const min = Math.min(...values)
  const max = Math.max(...values)
  const span = max - min || 1
  return values
    .map((value, idx) => {
      const x = values.length === 1 ? 0 : (idx / (values.length - 1)) * 100
      const y = 24 - ((value - min) / span) * 20
      return `${x},${y}`
    })
    .join(' ')
})
const revenueTrendAreaPoints = computed(() => `0,24 ${revenueTrendPoints.value} 100,24`)

const filteredVehicles = computed(() => {
  return vehicles.value.filter((item) => {
    const matchStore =
      !vehicleFilter.storeId || vehicleFilter.storeId === ALL_VALUE || Number(item.storeId) === Number(vehicleFilter.storeId)
    const matchBrand = !vehicleFilter.brand || String(item.brand || '').toLowerCase().includes(String(vehicleFilter.brand).trim().toLowerCase())
    const matchStatus =
      !vehicleFilter.status || vehicleFilter.status === ALL_VALUE || String(item.status) === String(vehicleFilter.status)
    const key = String(vehicleFilter.keyword || '').trim().toLowerCase()
    const matchKeyword =
      !key ||
      [item.vehicleNo, item.plateNo, item.brand, item.modelName].some((x) =>
        String(x || '').toLowerCase().includes(key)
      )
    return matchStore && matchBrand && matchStatus && matchKeyword
  })
})

const filteredUsers = computed(() => {
  return users.value.filter((item) => {
    const kind = String(item.accountKind || item.role || '').toLowerCase()
    const matchType =
      !userTypeFilter.value ||
      userTypeFilter.value === ALL_VALUE ||
      kind === String(userTypeFilter.value).toLowerCase()
    const matchStore =
      userStoreFilter.value === null ||
      userStoreFilter.value === undefined ||
      userStoreFilter.value === '' ||
      userStoreFilter.value === ALL_VALUE ||
      Number(item.storeId) === Number(userStoreFilter.value)
    return matchType && matchStore
  })
})

const filteredStoreUsers = computed(() => {
  const keyword = String(storeUserKeyword.value || '').trim().toLowerCase()
  if (!keyword) {
    return storeUsers.value
  }
  return storeUsers.value.filter((item) => {
    return [item.phone, item.nickname, item.latestOrderNo].some((x) => String(x || '').toLowerCase().includes(keyword))
  })
})

const filteredStores = computed(() => {
  return stores.value.filter((item) => {
    const matchStore =
      storeIdFilter.value === null ||
      storeIdFilter.value === undefined ||
      storeIdFilter.value === '' ||
      storeIdFilter.value === ALL_VALUE ||
      Number(item.id) === Number(storeIdFilter.value)
    const matchStatus =
      storeStatusFilter.value === null ||
      storeStatusFilter.value === undefined ||
      storeStatusFilter.value === '' ||
      storeStatusFilter.value === ALL_VALUE ||
      Number(item.status) === Number(storeStatusFilter.value)
    return matchStore && matchStatus
  })
})

const userDialogTitle = computed(() => (userForm.id ? '编辑账号' : '注册管理员'))

const totalCostAmount = computed(() =>
  Number(costRows.value.reduce((sum, item) => sum + Number(item.amount || 0), 0).toFixed(2))
)
const totalStoreIncome = computed(() =>
  Number(storeRevenueRows.value.reduce((sum, item) => sum + Number(item.totalReceivedAmount || 0), 0).toFixed(2))
)
const netIncomeAmount = computed(() => Number((totalStoreIncome.value - totalCostAmount.value).toFixed(2)))
const enabledNoticeCount = computed(() => notices.value.filter((item) => String(item.status) === '1').length)
const storeDetailIssueHints = computed(() => {
  if (!storeDetail.value) return []
  const hints = []
  if (Number(storeDetail.value.availableVehicles || 0) >= Math.max(5, Number(storeDetail.value.totalVehicles || 0) * 0.6)) {
    hints.push('待租车辆占比偏高，可检查长时间未派单车辆')
  }
  if (Number(storeDetail.value.maintenanceVehicles || 0) > 0) {
    hints.push('存在保养中车辆，建议核查保养周期与工单关闭')
  }
  if (Number(storeDetail.value.accidentVehicles || 0) > 0) {
    hints.push('存在事故待修车辆，建议跟进理赔与维修进度')
  }
  if (Number(storeDetail.value.suspendedVehicles || 0) > 0) {
    hints.push('存在停运车辆，建议核查停运原因和恢复计划')
  }
  return hints
})

const vehicleWarningCards = computed(() => {
  if (isSystemAdmin.value) return []
  const rows = vehicles.value || []
  const available = rows.filter((v) => String(v.status) === '0').length
  const abnormal = rows.filter((v) => ['4', '5', '6'].includes(String(v.status))).length
  const moving = rows.filter((v) => ['2', '3'].includes(String(v.status))).length
  const cards = []
  if (available <= 2) {
    cards.push({ level: 'high', text: `待租车辆仅 ${available} 台，建议尽快申请派车` })
  }
  if (abnormal > 0) {
    cards.push({ level: 'mid', text: `异常车辆 ${abnormal} 台（保养/事故/停运），建议排查修复` })
  }
  if (moving >= Math.max(2, rows.length * 0.4)) {
    cards.push({ level: 'mid', text: `在途车辆 ${moving} 台，短时可用库存可能偏紧` })
  }
  if (!cards.length) {
    cards.push({ level: 'ok', text: '当前车辆结构稳定，暂无明显库存风险' })
  }
  return cards
})

const dispatchVehicleCandidates = computed(() => {
  const targetStoreId = Number(dispatchReviewForm.requestId ? (dispatchRequests.value.find((x) => x.id === dispatchReviewForm.requestId)?.storeId) : 0)
  const keyword = String(dispatchRequests.value.find((x) => x.id === dispatchReviewForm.requestId)?.targetModelName || '').trim().toLowerCase()
  return (vehicles.value || []).filter((v) => {
    const fromAnotherStore = targetStoreId ? Number(v.storeId) !== targetStoreId : true
    const unissued = isUnissuedVehicle(v)
    const modelMatch =
      !keyword ||
      String(v.modelName || '').toLowerCase().includes(keyword) ||
      String(v.brand || '').toLowerCase().includes(keyword)
    return fromAnotherStore && unissued && modelMatch
  })
})

const maintenanceVehicleOptions = computed(() => {
  const storeId = Number(adminSession.value?.storeId || 0)
  return (vehicles.value || []).filter((v) => Number(v.storeId || 0) === storeId)
})

function isUnissuedVehicle(vehicle) {
  return vehicle?.storeId == null || String(vehicle?.remark || '').includes('[未发放]')
}

function displayVehicleModelName(modelName) {
  const text = String(modelName || '').trim()
  if (!text) return ''
  return text.replace(/\s*未发放\s*$/g, '')
}

const financeExportStoreOptions = computed(() => {
  const keyword = String(financeExportStoreKeyword.value || '').trim().toLowerCase()
  if (!keyword) {
    return stores.value
  }
  return stores.value.filter((item) => {
    const storeName = String(item?.storeName || '').toLowerCase()
    const city = String(item?.city || '').toLowerCase()
    const address = String(item?.address || '').toLowerCase()
    const contactName = String(item?.contactName || '').toLowerCase()
    const contactPhone = String(item?.contactPhone || '').toLowerCase()
    return [storeName, city, address, contactName, contactPhone].some((text) => text.includes(keyword))
  })
})

async function loadAdminPageData() {
  syncTabFromRoute()
  await Promise.all([
    loadDashboard(),
    loadOrders(),
    loadFinances(),
    loadReturnRequests(),
    loadUsers(),
    loadStoreUsers(),
    loadStores(),
    loadVehicles(),
    loadDispatchRequests(),
    loadMaintenanceRequests(),
    loadBrandLogoMappings(),
    loadStoreRevenue(),
    loadRevenueTrend(),
    loadVehicleCosts(),
    loadNotices(),
    loadNoticeDisplayLimit(),
    loadTenantHomeVideoConfig(),
    loadSiteFaviconConfig(),
    loadSiteBrandLogoConfig(),
    loadSystemIntroConfig(),
    loadSystemStatus()
  ])
}

onMounted(async () => {
  if (!adminAuthed.value) {
    adminLoginOpen.value = true
    return
  }
  await loadAdminPageData()
  startStoreUsersSync()
})

onUnmounted(() => {
  stopStoreUsersSync()
})

watch(
  () => route.params.featureKey,
  () => {
    syncTabFromRoute()
  }
)

watch(
  () => vehicleForm.brand,
  (nextBrand) => {
    if (!isSystemAdmin.value) {
      return
    }
    const normalized = normalizeBrandText(nextBrand)
    if (!normalized) {
      return
    }
    const matched = brandLogoHistoryOptions.value.find((item) => normalizeBrandText(item.brand) === normalized)
    if (!matched) {
      return
    }
    const current = String(vehicleForm.brandLogo || '').trim()
    if (current) {
      return
    }
    vehicleForm.brandLogo = matched.logo
  }
)

function syncTabFromRoute() {
  const key = String(route.params.featureKey || '').trim()
  if (!key) {
    activeTab.value = 'overview'
    return
  }
  const mapped = FEATURE_TAB_MAP[key]
  if (!mapped) {
    activeTab.value = 'overview'
    return
  }
  if (!isSystemAdmin.value && mapped === 'users') {
    activeTab.value = 'overview'
    return
  }
  if (isSystemAdmin.value && mapped === 'storeUsers') {
    activeTab.value = 'overview'
    return
  }
  activeTab.value = mapped
}

async function onAdminLoginSuccess(user) {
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
  await loadAdminPageData()
  startStoreUsersSync()
}

function goFeature(featureKey) {
  if ((featureKey === 'users' || featureKey === 'dispatch') && !isSystemAdmin.value) {
    return
  }
  if (featureKey === 'store-users' && isSystemAdmin.value) {
    return
  }
  router.push(`/admin/feature/${featureKey}`)
}

function goStoreWorkspace(item) {
  if (!item?.id) {
    return
  }
  router.push({ name: 'admin-store-detail', params: { storeId: String(item.id) } })
}

function backToDashboard() {
  router.push('/admin')
}

async function loadDashboard() {
  try {
    const { data } = await fetchAdminDashboard()
    Object.assign(dashboard, data.data || {})
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '管理员看板加载失败')
  }
}

function applyOrderPage(payload) {
  const pageData = payload || {}
  orders.value = pageData.items || []
  orderPage.total = Number(pageData.total || 0)
  orderPage.page = Number(pageData.page || 1)
  orderPage.pageSize = Number(pageData.pageSize || 20)
}

function applyFinancePage(payload) {
  const pageData = payload || {}
  finances.value = pageData.items || []
  financePage.total = Number(pageData.total || 0)
  financePage.page = Number(pageData.page || 1)
  financePage.pageSize = Number(pageData.pageSize || 20)
}

async function loadOrders() {
  const phone = (orderQuery.customerPhone || '').trim()
  if (!validatePhoneIfPresent(phone, '客户手机号')) {
    return
  }
  try {
    const { data } = await fetchAdminOrders({
      ...orderQuery,
      orderStatus: sanitizeFilterValue(orderQuery.orderStatus),
      page: orderPage.page,
      pageSize: orderPage.pageSize
    })
    applyOrderPage(data.data)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '订单列表加载失败')
  }
}

function searchOrders() {
  orderPage.page = 1
  void loadOrders()
}

function onOrderPageChange(page) {
  orderPage.page = page
  void loadOrders()
}

function onOrderPageSizeChange(size) {
  orderPage.pageSize = size
  orderPage.page = 1
  void loadOrders()
}

async function loadFinances() {
  const phone = (financeQuery.customerPhone || '').trim()
  if (!validatePhoneIfPresent(phone, '客户手机号')) {
    return
  }
  try {
    const { data } = await fetchAdminFinances({
      ...financeQuery,
      storeId: sanitizeFilterValue(financeQuery.storeId),
      paymentMethod: sanitizeFilterValue(financeQuery.paymentMethod),
      depositStatus: sanitizeFilterValue(financeQuery.depositStatus),
      page: financePage.page,
      pageSize: financePage.pageSize
    })
    applyFinancePage(data.data)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '财务列表加载失败')
  }
}

function searchFinances() {
  financePage.page = 1
  void loadFinances()
}

function onFinancePageChange(page) {
  financePage.page = page
  void loadFinances()
}

function onFinancePageSizeChange(size) {
  financePage.pageSize = size
  financePage.page = 1
  void loadFinances()
}

async function loadStoreRevenue() {
  try {
    const { data } = await fetchAdminStoreRevenue()
    storeRevenueRows.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '门店核算加载失败')
  }
}

async function openStoreDetail(row) {
  try {
    const { data } = await fetchAdminStoreDetail(row.storeId)
    storeDetail.value = data.data || null
    storeDetailDialogVisible.value = true
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '门店详情加载失败')
  }
}

async function loadRevenueTrend() {
  try {
    const { data } = await fetchAdminRevenueTrend(trendGranularity.value)
    trendRows.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '趋势加载失败')
  }
}

async function loadVehicleCosts() {
  try {
    const { data } = await fetchAdminVehicleCosts({
      storeId: sanitizeFilterValue(costQuery.storeId),
      costType: sanitizeFilterValue(costQuery.costType)
    })
    costRows.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '成本台账加载失败')
  }
}

function openCostDialog(item) {
  Object.assign(costForm, {
    id: item?.id ?? null,
    vehicleId: item?.vehicleId ?? null,
    storeId: item?.storeId ?? null,
    costType: item?.costType ?? 'MAINTAIN',
    amount: item?.amount ?? '',
    description: item?.description ?? ''
  })
  costDialogVisible.value = true
}

async function submitCost() {
  try {
    await saveAdminVehicleCost({
      ...costForm,
      amount: Number(costForm.amount)
    })
    ElMessage.success('成本记录保存成功')
    costDialogVisible.value = false
    await loadVehicleCosts()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '成本记录保存失败')
  }
}

function applyVehicleFilter() {
  // 客户端筛选已由 computed 实时生效，保留按钮用于操作反馈
}

async function loadReturnRequests() {
  try {
    const { data } = await fetchAdminReturnRequests()
    returnRequests.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '还车流程记录加载失败')
  }
}

function returnTypeText(type) {
  return type === 'REMOTE' ? '异地还车' : '本地还车'
}

function returnStatusText(status) {
  const map = {
    LOCAL_PENDING_AUDIT: '本地待A店审核',
    REMOTE_PENDING_ASSIGN: '异地待分配门店',
    REMOTE_PENDING_A_AUDIT: '异地待A店审核',
    REMOTE_PENDING_B_CONFIRM: '异地待B店确认',
    COMPLETED: '已还车待结算',
    REJECTED: '已驳回'
  }
  return map[status] || status
}

async function loadUsers() {
  try {
    const { data } = await fetchAdminUsers()
    users.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '用户列表加载失败')
  }
}

async function loadStoreUsers(silent = false) {
  if (isSystemAdmin.value) {
    storeUsers.value = []
    return
  }
  try {
    const { data } = await fetchAdminStoreUsers()
    storeUsers.value = data.data || []
  } catch (error) {
    if (!silent) {
      ElMessage.error(error?.response?.data?.message || '门店用户列表加载失败')
    }
  }
}

function publishStoreUsersSync() {
  const now = String(Date.now())
  localStorage.setItem(STORE_USERS_SYNC_KEY, now)
  window.dispatchEvent(new Event(STORE_USERS_SYNC_EVENT))
}

function startStoreUsersSync() {
  stopStoreUsersSync()
  window.addEventListener('storage', handleStoreUsersSyncStorage)
  window.addEventListener(STORE_USERS_SYNC_EVENT, handleStoreUsersSyncEvent)
  document.addEventListener('visibilitychange', handleStoreUsersVisibilitySync)
  window.addEventListener('focus', handleStoreUsersFocusSync)
  storeUsersPollTimer = window.setInterval(() => {
    if (!isSystemAdmin.value) {
      void loadStoreUsers(true)
    }
  }, STORE_USERS_POLL_MS)
}

function stopStoreUsersSync() {
  if (storeUsersPollTimer != null) {
    window.clearInterval(storeUsersPollTimer)
    storeUsersPollTimer = null
  }
  window.removeEventListener('storage', handleStoreUsersSyncStorage)
  window.removeEventListener(STORE_USERS_SYNC_EVENT, handleStoreUsersSyncEvent)
  document.removeEventListener('visibilitychange', handleStoreUsersVisibilitySync)
  window.removeEventListener('focus', handleStoreUsersFocusSync)
}

function handleStoreUsersSyncStorage(event) {
  if (!isSystemAdmin.value && event.key === STORE_USERS_SYNC_KEY) {
    void loadStoreUsers(true)
  }
}

function handleStoreUsersSyncEvent() {
  if (!isSystemAdmin.value) {
    void loadStoreUsers(true)
  }
}

function handleStoreUsersVisibilitySync() {
  if (!isSystemAdmin.value && document.visibilityState === 'visible') {
    void loadStoreUsers(true)
  }
}

function handleStoreUsersFocusSync() {
  if (!isSystemAdmin.value) {
    void loadStoreUsers(true)
  }
}

async function loadStores() {
  try {
    const { data } = await fetchAdminStores()
    stores.value = data.data || []
    storeBusinessLogExpandedId.value = null
    storeBusinessLogsMap.value = {}
    storeBusinessLogLoadingId.value = null
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '门店列表加载失败')
  }
}

async function toggleStoreBusinessLogs(item) {
  const storeId = Number(item?.id)
  if (!storeId) return
  if (storeBusinessLogExpandedId.value === storeId) {
    storeBusinessLogExpandedId.value = null
    return
  }
  storeBusinessLogExpandedId.value = storeId
  if (storeBusinessLogsMap.value[storeId]) {
    return
  }
  storeBusinessLogLoadingId.value = storeId
  try {
    const { data } = await fetchAdminStoreBusinessLogs(storeId)
    storeBusinessLogsMap.value = {
      ...storeBusinessLogsMap.value,
      [storeId]: data.data || []
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '营业日志加载失败')
  } finally {
    if (storeBusinessLogLoadingId.value === storeId) {
      storeBusinessLogLoadingId.value = null
    }
  }
}

async function loadVehicles() {
  try {
    const { data } = await fetchAdminVehicles()
    vehicles.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '车辆列表加载失败')
  }
}

async function loadDispatchRequests() {
  try {
    const { data } = await fetchAdminDispatchRequests()
    dispatchRequests.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '派车申请加载失败')
  }
}

async function loadMaintenanceRequests() {
  try {
    const { data } = await fetchAdminMaintenanceRequests()
    maintenanceRequests.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '维保申请加载失败')
  }
}

async function loadBrandLogoMappings() {
  if (!isSystemAdmin.value) {
    brandLogoHistoryOptions.value = []
    return
  }
  try {
    const { data } = await fetchAdminVehicleBrandLogos()
    brandLogoHistoryOptions.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '品牌 logo 历史加载失败')
  }
}

async function loadNotices() {
  try {
    const { data } = await fetchAdminNotices()
    notices.value = data.data || []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告列表加载失败')
  }
}

async function loadNoticeDisplayLimit() {
  try {
    const { data } = await fetchAdminNoticeDisplayLimit()
    noticeDisplayLimit.value = Number(data.data || 5)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告显示条数加载失败')
  }
}

async function loadTenantHomeVideoConfig() {
  try {
    const { data } = await fetchAdminTenantHomeVideo()
    tenantHomeVideoUrl.value = String(data?.data || '').trim()
    tenantHomeVideoDraft.value = tenantHomeVideoUrl.value
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '客户端背景视频配置加载失败')
  }
}

async function loadSiteFaviconConfig() {
  try {
    const { data } = await fetchAdminSiteFavicon()
    siteFaviconUrl.value = resolveMediaUrl(String(data?.data || '').trim())
    siteFaviconDraft.value = siteFaviconUrl.value
    applySiteFavicon(siteFaviconUrl.value)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '网站图标配置加载失败')
  }
}

async function loadSiteBrandLogoConfig() {
  try {
    const { data } = await fetchAdminSiteBrandLogo()
    siteBrandLogoUrl.value = resolveMediaUrl(String(data?.data || '').trim())
    siteBrandLogoDraft.value = siteBrandLogoUrl.value
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '页头 Logo 配置加载失败')
  }
}

async function loadSystemIntroConfig() {
  try {
    const { data } = await fetchAdminSystemIntro()
    systemIntroText.value = String(data?.data || '').trim()
    systemIntroDraft.value = systemIntroText.value
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '系统简介配置加载失败')
  }
}

async function loadSystemStatus() {
  try {
    const { data } = await fetchSystemStatus()
    maintenanceStatus.value = data?.data?.maintenance ? '1' : '0'
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '系统状态加载失败')
  }
}

function goEditStaffStore(row) {
  activeTab.value = 'stores'
  const open = () => {
    const store = stores.value.find((s) => s.id === row.storeId)
    if (store) {
      openStoreDialog(store)
    } else {
      ElMessage.warning('未找到对应门店，请先同步门店列表')
    }
  }
  if (!stores.value.length) {
    void loadStores().then(() => {
      nextTick(open)
    })
    return
  }
  nextTick(open)
}

function dispatchUrgencyText(level) {
  const map = { 1: '低', 2: '中', 3: '高' }
  return map[Number(level)] || level || '-'
}

function dispatchStatusText(status) {
  const key = String(status || '').toUpperCase()
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return map[key] || status || '-'
}

function maintenanceCostTypeText(type) {
  const key = String(type || '').toUpperCase()
  const map = {
    MAINTAIN: '保养',
    ACCIDENT: '事故',
    OTHER: '其他'
  }
  return map[key] || type || '-'
}

function maintenanceStatusText(status) {
  const key = String(status || '').toUpperCase()
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return map[key] || status || '-'
}

function openDispatchRequestDialog() {
  Object.assign(dispatchRequestForm, {
    targetModelName: '',
    desiredCount: 1,
    urgencyLevel: 2,
    reason: ''
  })
  dispatchRequestDialogVisible.value = true
}

async function submitDispatchRequest() {
  try {
    await createAdminDispatchRequest({
      ...dispatchRequestForm
    })
    ElMessage.success('派车申请已提交')
    dispatchRequestDialogVisible.value = false
    await loadDispatchRequests()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '提交失败')
  }
}

function openDispatchReviewDialog(item, action) {
  Object.assign(dispatchReviewForm, {
    requestId: item?.id ?? null,
    action,
    vehicleId: null,
    reviewerNote: ''
  })
  dispatchReviewDialogVisible.value = true
}

async function submitDispatchReview() {
  if (!dispatchReviewForm.requestId) {
    ElMessage.warning('未找到申请单')
    return
  }
  if (dispatchReviewForm.action === 'APPROVE' && !dispatchReviewForm.vehicleId) {
    ElMessage.warning('请选择派发车辆')
    return
  }
  try {
    await reviewAdminDispatchRequest(dispatchReviewForm.requestId, {
      action: dispatchReviewForm.action,
      vehicleId: dispatchReviewForm.action === 'APPROVE' ? dispatchReviewForm.vehicleId : null,
      reviewerNote: dispatchReviewForm.reviewerNote
    })
    ElMessage.success('审核处理成功')
    dispatchReviewDialogVisible.value = false
    await Promise.all([loadDispatchRequests(), loadVehicles()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '审核失败')
  }
}

function openMaintenanceRequestDialog() {
  Object.assign(maintenanceRequestForm, {
    vehicleId: null,
    costType: 'MAINTAIN',
    issueDesc: '',
    estimatedCost: '',
    occurredTime: ''
  })
  maintenanceRequestDialogVisible.value = true
}

async function submitMaintenanceRequest() {
  if (!maintenanceRequestForm.vehicleId) {
    ElMessage.warning('请选择车辆')
    return
  }
  try {
    await createAdminMaintenanceRequest({
      vehicleId: maintenanceRequestForm.vehicleId,
      costType: maintenanceRequestForm.costType,
      issueDesc: String(maintenanceRequestForm.issueDesc || '').trim(),
      estimatedCost: Number(maintenanceRequestForm.estimatedCost || 0),
      occurredTime: maintenanceRequestForm.occurredTime || null
    })
    ElMessage.success('维保申请已提交')
    maintenanceRequestDialogVisible.value = false
    await loadMaintenanceRequests()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '提交失败')
  }
}

function openMaintenanceReviewDialog(item, action) {
  Object.assign(maintenanceReviewForm, {
    requestId: item?.id ?? null,
    action,
    actualCost: item?.estimatedCost ?? '',
    reviewerNote: ''
  })
  maintenanceReviewDialogVisible.value = true
}

async function submitMaintenanceReview() {
  if (!maintenanceReviewForm.requestId) {
    ElMessage.warning('未找到维保申请')
    return
  }
  try {
    await reviewAdminMaintenanceRequest(maintenanceReviewForm.requestId, {
      action: maintenanceReviewForm.action,
      actualCost:
        maintenanceReviewForm.action === 'APPROVE'
          ? Number(maintenanceReviewForm.actualCost || 0)
          : null,
      reviewerNote: maintenanceReviewForm.reviewerNote
    })
    ElMessage.success('维保申请已处理')
    maintenanceReviewDialogVisible.value = false
    await Promise.all([loadMaintenanceRequests(), loadVehicles(), loadVehicleCosts()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '审核失败')
  }
}

function openUserDialog(item, forcedRole = null) {
  if (item?.accountKind === 'staff') {
    return
  }
  const nextRole = forcedRole || item?.role || 'user'
  Object.assign(userForm, {
    id: item?.id ?? null,
    role: nextRole,
    adminType: String(item?.adminType || 'SYSTEM').toUpperCase(),
    storeId: item?.storeId ?? null,
    phone: item?.phone ?? '',
    nickname: item?.nickname ?? '',
    password: '',
    realName: item?.realName ?? '',
    idCard: item?.idCard ?? '',
    realNameStatus: item?.realNameStatus ?? 0,
    status: item?.status ?? 1
  })
  userDialogVisible.value = true
}

function openAdminCreateFromHero() {
  if (!isSystemAdmin.value) return
  if (isFeaturePage.value && activeTab.value !== 'users') {
    router.push('/admin/feature/users')
  } else {
    activeTab.value = 'users'
  }
  openUserDialog(null, 'admin')
}

function openFinanceExportDialog() {
  if (isSystemAdmin.value) {
    financeExportScope.value = 'all'
  } else {
    financeExportScope.value = 'current'
    financeExportSingleStoreId.value = adminSession.value?.storeId ?? null
  }
  financeExportStoreIds.value = []
  financeExportStoreKeyword.value = ''
  financeExportDialogVisible.value = true
}

function handleFinanceExportStoreFilter(keyword) {
  financeExportStoreKeyword.value = String(keyword || '').trim()
}

function financeExportStoreLabel(item) {
  const storeName = String(item?.storeName || '').trim()
  const city = String(item?.city || '').trim()
  const contactName = String(item?.contactName || '').trim()
  const contactPhone = String(item?.contactPhone || '').trim()
  const cityPart = city ? ` · ${city}` : ''
  const contactPart = contactName || contactPhone ? ` · ${contactName || '-'} ${contactPhone || ''}` : ''
  return `${storeName}${cityPart}${contactPart}`.trim()
}

async function handleFinanceImportUpload({ file }) {
  try {
    const { data } = await uploadAdminFinanceImport(file)
    if (!data.success) {
      ElMessage.error(data.message || '导入失败')
      return
    }
    const r = data.data || {}
    const parts = [`已更新 ${r.updatedRows ?? 0} 条`, `跳过 ${r.skippedRows ?? 0} 条`]
    const extra = Array.isArray(r.messages) ? r.messages.slice(0, 6) : []
    if (extra.length) {
      parts.push(...extra)
    }
    ElMessage.success(parts.join('；'))
    await loadFinances()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '导入失败')
  }
}

async function handleAdminFinanceExport() {
  try {
    let storeIds
    if (!isSystemAdmin.value) {
      const currentStoreId = adminSession.value?.storeId
      if (!currentStoreId) {
        ElMessage.warning('当前账号未绑定门店，无法导出')
        return
      }
      storeIds = [currentStoreId]
    } else if (financeExportScope.value === 'single') {
      if (!financeExportSingleStoreId.value) {
        ElMessage.warning('请选择门店')
        return
      }
      storeIds = [financeExportSingleStoreId.value]
    } else if (financeExportScope.value === 'multiple') {
      if (!financeExportStoreIds.value.length) {
        ElMessage.warning('请至少选择一家门店')
        return
      }
      storeIds = financeExportStoreIds.value
    }
    const res = await downloadAdminFinanceExport(storeIds)
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'finance-export.xlsx'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    financeExportDialogVisible.value = false
    financeExportStoreKeyword.value = ''
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '导出失败，请稍后重试')
  }
}

async function handleAdminLogout() {
  try {
    await adminLogout()
  } catch {
    // 忽略网络错误，本地仍清除会话
  }
  clearAdminSession()
  adminSession.value = null
  adminAuthed.value = false
  adminLoginOpen.value = true
  router.push('/')
}

function openStoreMapPicker() {
  if (!amapJsKey) {
    ElMessage.warning('未配置 VITE_AMAP_JS_KEY，请在 r304-car-rental-web/.env 中填写高德地图 JS Key')
    return
  }
  storeMapPickerVisible.value = true
}

function onStoreMapPick({ lng, lat, address, fullAddress, city }) {
  storeForm.lng = lng != null ? String(lng) : storeForm.lng
  storeForm.lat = lat != null ? String(lat) : storeForm.lat
  const safeAddress = (fullAddress || address || '').trim()
  if (safeAddress) {
    storeForm.address = safeAddress
  } else if (city) {
    storeForm.address = `${city}附近`
  } else {
    storeForm.address = '已选地图点位'
  }
  if (city) {
    storeForm.city = city
  }
}

function openStoreDialog(item) {
  const su = item?.staffUsername != null ? String(item.staffUsername).trim() : ''
  Object.assign(storeForm, {
    id: item?.id ?? null,
    storeName: item?.storeName ?? '',
    contactName: item?.contactName ?? '',
    contactPhone: item?.contactPhone ?? '',
    city: item?.city ?? '',
    address: item?.address ?? '',
    lng: item?.lng ?? '',
    lat: item?.lat ?? '',
    status: item?.status ?? 1,
    staffUsername: su,
    staffPassword: '',
    hadStaffAccount: !!su
  })
  storeDialogVisible.value = true
}

function openVehicleDialog(item) {
  const matchedStore = stores.value.find((store) => store.storeName === item?.storeName)
  Object.assign(vehicleForm, {
    id: item?.id ?? null,
    vehicleNo: item?.vehicleNo ?? '',
    plateNo: item?.plateNo ?? '',
    brand: item?.brand ?? '',
    modelName: item?.modelName ?? '',
    fuelType: item?.fuelType ?? '汽油',
    color: item?.color ?? '',
    seatCount: item?.seatCount != null ? Number(item.seatCount) : 5,
    storeId: item?.storeId ?? matchedStore?.id ?? null,
    status: item?.status ?? '0',
    dailyPrice: item?.dailyPrice ?? '',
    depositAmount: item?.depositAmount != null ? Number(item.depositAmount) : 0,
    brandLogo: item?.brandLogo ?? '',
    coverImage: item?.coverImage ?? '',
    remark: item?.remark ?? ''
  })
  vehiclePriceUnit.value = 'DAY'
  vehiclePriceInput.value = convertDailyPriceToInput(vehicleForm.dailyPrice, vehiclePriceUnit.value)
  const all = splitVehicleImagePaths(vehicleForm.coverImage)
  VEHICLE_PHOTO_SLOTS.forEach((slot, idx) => {
    vehiclePhotoSlots[slot.key] = all[idx] || ''
  })
  vehicleImageExtras.value = all.slice(VEHICLE_PHOTO_SLOTS.length)
  syncCoverImageFromUi()
  vehicleDialogVisible.value = true
}

function openReplaceBrandLogoDialog() {
  replaceBrandLogoForm.targetBrand = ''
  replaceBrandLogoForm.brandLogo = ''
  replaceBrandLogoDialogVisible.value = true
}

function adminBrandLogoSummary(item) {
  const v = String(item?.brandLogo || '').trim()
  if (!v) return '未设置'
  return '自定义'
}

async function handleVehicleImageUpload(options) {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/vehicles/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || '上传失败')
      return
    }
    const url = data.data?.url
    if (!url) {
      onError(new Error('未返回地址'))
      ElMessage.error('上传响应异常')
      return
    }
    appendVehicleImage(url)
    ElMessage.success('图片已加入列表')
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || '上传失败')
  }
}

async function handleVehicleImageUploadByType(options, slotKey) {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/vehicles/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || '上传失败')
      return
    }
    const url = data.data?.url
    if (!url) {
      onError(new Error('未返回地址'))
      ElMessage.error('上传响应异常')
      return
    }
    vehiclePhotoSlots[slotKey] = url
    syncCoverImageFromUi()
    const label = VEHICLE_PHOTO_SLOTS.find((slot) => slot.key === slotKey)?.label || '照片'
    ElMessage.success(`已更新${label}`)
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || '上传失败')
  }
}

async function handleVehicleBrandLogoUpload(options) {
  const { file, onSuccess, onError } = options
  if (hasCustomBrandLogo.value) {
    const err = new Error('logo 已存在')
    onError(err)
    ElMessage.error('logo 仅支持 1 张，请先删除后再上传')
    return
  }
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/vehicles/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || '上传失败')
      return
    }
    const url = data.data?.url
    if (!url) {
      onError(new Error('未返回地址'))
      ElMessage.error('上传响应异常')
      return
    }
    vehicleForm.brandLogo = url
    ElMessage.success('品牌 logo 已更新')
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || '上传失败')
  }
}

async function handleReplaceBrandLogoUpload(options) {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/vehicles/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || '上传失败')
      return
    }
    const url = data.data?.url
    if (!url) {
      onError(new Error('未返回地址'))
      ElMessage.error('上传响应异常')
      return
    }
    replaceBrandLogoForm.brandLogo = url
    ElMessage.success('替换 logo 已上传')
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || '上传失败')
  }
}

function clearVehicleBrandLogo() {
  vehicleForm.brandLogo = ''
  ElMessage.success('logo 已删除')
}

async function submitUser() {
  if (!userForm.id && userForm.role !== 'admin') {
    ElMessage.warning('后台仅支持新增管理员，普通租客请在租客端注册')
    return
  }
  if (userForm.role !== 'admin' && !validatePhoneIfPresent(userForm.phone, '用户手机号')) {
    return
  }
  if (userForm.role === 'admin' && !String(userForm.phone || '').trim()) {
    ElMessage.warning('管理员登录账号不能为空')
    return
  }
  if (userForm.adminType === 'STORE' && !userForm.storeId) {
    ElMessage.warning('门店管理员必须绑定门店')
    return
  }
  if (userForm.role === 'admin' && !userForm.id && !String(userForm.password || '').trim()) {
    ElMessage.warning('新增管理员时请设置登录密码')
    return
  }
  const realName = String(userForm.realName || '').trim()
  const idCard = String(userForm.idCard || '').trim().toUpperCase()
  const idCardReg = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])([0-2][1-9]|[1-3]0|31)\d{3}[0-9X]$/
  const shouldBeRealName = !!realName && !!idCard
  if (idCard && !idCardReg.test(idCard)) {
    ElMessage.warning('身份证号格式不正确')
    return
  }
  if ((realName && !idCard) || (!realName && idCard)) {
    ElMessage.warning('请同时填写姓名和身份证号')
    return
  }
  userForm.realNameStatus = shouldBeRealName ? 1 : 0
  if (!shouldBeRealName) {
    userForm.realName = ''
    userForm.idCard = ''
  }
  userForm.realName = realName
  userForm.idCard = idCard
  try {
    await saveAdminUser(userForm)
    ElMessage.success('用户保存成功')
    userDialogVisible.value = false
    await Promise.all([loadUsers(), loadDashboard()])
    publishStoreUsersSync()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '用户保存失败')
  }
}

async function toggleUserStatus(item) {
  if (item?.accountKind === 'staff') {
    return
  }
  try {
    await updateAdminUserStatus(item.id, item.status === 1 ? 0 : 1)
    ElMessage.success('用户状态更新成功')
    await loadUsers()
    publishStoreUsersSync()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '用户状态更新失败')
  }
}

async function submitStore() {
  if (!validatePhoneIfPresent(storeForm.contactPhone, '门店联系电话')) {
    return
  }
  const staffUser = (storeForm.staffUsername || '').trim()
  const staffPass = (storeForm.staffPassword || '').trim()
  if (!storeForm.id) {
    if (staffUser && !staffPass) {
      ElMessage.warning('新增门店已填写店员账号时，请填写初始密码')
      return
    }
  } else if (staffUser && !staffPass && !storeForm.hadStaffAccount) {
    ElMessage.warning('该门店尚未分配店员，请同时填写店员账号与初始密码')
    return
  }
  try {
    await saveAdminStore({
      id: storeForm.id,
      storeName: storeForm.storeName,
      contactName: storeForm.contactName,
      contactPhone: storeForm.contactPhone,
      city: storeForm.city,
      address: storeForm.address,
      lng: Number(storeForm.lng),
      lat: Number(storeForm.lat),
      status: storeForm.status,
      staffUsername: staffUser || null,
      staffPassword: staffPass || null
    })
    ElMessage.success('门店保存成功')
    storeDialogVisible.value = false
    await Promise.all([loadStores(), loadDashboard()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '门店保存失败')
  }
}

async function submitVehicle() {
  if (!isSystemAdmin.value && !vehicleForm.id) {
    ElMessage.warning('门店管理员仅可维护车辆详细信息')
    return
  }
  const plateNo = String(vehicleForm.plateNo || '').trim().toUpperCase()
  const platePattern = /^[\u4e00-\u9fa5][A-Z](?:[A-Z0-9]{5}|(?:[A-Z0-9]{5}[DF]|[DF][A-Z0-9]{5}))$/
  if (isSystemAdmin.value && !platePattern.test(plateNo)) {
    ElMessage.warning('请输入合法国内车牌号（如：苏A12345、沪AD12345）')
    return
  }
  const normalizedDailyPrice = convertInputToDailyPrice(vehiclePriceInput.value, vehiclePriceUnit.value)
  if (isSystemAdmin.value && !Number.isFinite(normalizedDailyPrice)) {
    ElMessage.warning('请输入有效租金')
    return
  }
  const depositVal = Number(vehicleForm.depositAmount ?? 0)
  if (isSystemAdmin.value && (!Number.isFinite(depositVal) || depositVal < 0)) {
    ElMessage.warning('请输入有效押金')
    return
  }
  const fuelType = String(vehicleForm.fuelType || '').trim()
  if (isSystemAdmin.value && !fuelType) {
    ElMessage.warning('请填写能源类型（如：汽油、纯电）')
    return
  }
  const seatCount = vehicleForm.seatCount != null ? Number(vehicleForm.seatCount) : null
  if (isSystemAdmin.value && seatCount != null && (!Number.isFinite(seatCount) || seatCount < 2 || seatCount > 99)) {
    ElMessage.warning('座位数须在 2-99 之间')
    return
  }
  try {
    await saveAdminVehicle({
      ...vehicleForm,
      plateNo,
      fuelType: isSystemAdmin.value ? fuelType : undefined,
      color: isSystemAdmin.value ? (vehicleForm.color || '').trim() || null : undefined,
      seatCount: isSystemAdmin.value ? seatCount : undefined,
      dailyPrice: isSystemAdmin.value ? normalizedDailyPrice : Number(vehicleForm.dailyPrice || 0),
      depositAmount: isSystemAdmin.value ? Number(vehicleForm.depositAmount ?? 0) : 0,
      coverImage: (vehicleForm.coverImage || '').trim() || null,
      brandLogo: (vehicleForm.brandLogo || '').trim() || null,
      remark: (vehicleForm.remark || '').trim() || null
    })
    ElMessage.success('车辆保存成功')
    vehicleDialogVisible.value = false
    try {
      localStorage.setItem('tenantVehiclesDirtyAt', String(Date.now()))
      window.dispatchEvent(new Event('tenant-vehicles:refresh'))
    } catch (_) {
      /* ignore */
    }
    await Promise.all([loadVehicles(), loadDashboard(), loadBrandLogoMappings()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '车辆保存失败')
  }
}

async function submitReplaceBrandLogo() {
  const brand = String(replaceBrandLogoForm.targetBrand || '').trim()
  const brandLogo = String(replaceBrandLogoForm.brandLogo || '').trim()
  if (!brand) {
    ElMessage.warning('请先选择需要替换的已有品牌')
    return
  }
  if (!brandLogo) {
    ElMessage.warning('请先选择或上传品牌 logo')
    return
  }
  try {
    await replaceAdminVehicleBrandLogo({ brand, brandLogo })
    ElMessage.success('品牌 logo 批量更换成功')
    replaceBrandLogoDialogVisible.value = false
    await Promise.all([loadVehicles(), loadBrandLogoMappings()])
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '品牌 logo 批量更换失败')
  }
}

function openNoticeEdit(item) {
  Object.assign(noticeForm, {
    id: item?.id ?? null,
    title: item?.title ?? '',
    content: item?.content ?? '',
    status: item?.status ?? '1',
    sortNo: item?.sortNo ?? 0
  })
}

function resetNoticeForm() {
  Object.assign(noticeForm, {
    id: null,
    title: '',
    content: '',
    status: '1',
    sortNo: 0
  })
}

async function submitNotice() {
  const isCreating = !noticeForm.id
  const title = String(noticeForm.title || '').trim()
  const content = String(noticeForm.content || '').trim()
  if (!title) {
    ElMessage.warning('请先填写公告标题')
    return
  }
  if (!content) {
    ElMessage.warning('请先填写公告内容')
    return
  }
  try {
    await saveAdminNotice({
      ...noticeForm,
      title,
      content,
      sortNo: 0
    })
    ElMessage.success('公告保存成功')
    resetNoticeForm()
    await loadNotices()
    if (isCreating) {
      await autoIncreaseNoticeDisplayLimit()
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告保存失败')
  }
}

async function autoIncreaseNoticeDisplayLimit() {
  const current = Number(noticeDisplayLimit.value || 0)
  const nextLimit = Math.min(7, Math.max(5, current) + 1)
  if (nextLimit === current) {
    return
  }
  noticeDisplayLimit.value = nextLimit
  try {
    await updateAdminNoticeDisplayLimit(nextLimit)
    ElMessage.success(`新增公告后展示条数已自动调整为 ${nextLimit}`)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '自动更新公告展示条数失败')
  }
}

async function saveNoticeDisplayLimit() {
  const next = Math.max(5, Math.min(Number(noticeDisplayLimit.value || 5), 7))
  noticeDisplayLimit.value = next
  try {
    await updateAdminNoticeDisplayLimit(next)
    ElMessage.success('首页公告显示条数已更新')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告显示条数更新失败')
  }
}

function applyNoticeDisplayLimitPreset(limit) {
  noticeDisplayLimit.value = Number(limit)
  void saveNoticeDisplayLimit()
}

async function handleUpdateTenantHomeVideo() {
  const nextUrl = String(tenantHomeVideoDraft.value || '').trim()
  if (nextUrl.length > 500) {
    ElMessage.warning('视频地址长度不能超过 500')
    return
  }
  tenantHomeVideoSaving.value = true
  try {
    await updateAdminTenantHomeVideo(nextUrl)
    tenantHomeVideoUrl.value = nextUrl
    ElMessage.success('客户端背景视频已更新')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '客户端背景视频更新失败')
  } finally {
    tenantHomeVideoSaving.value = false
  }
}

async function handleTenantHomeVideoUpload(options) {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/tenant-home-video/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || '视频上传失败')
      return
    }
    const url = String(data?.data?.url || '').trim()
    if (!url) {
      onError(new Error('未返回视频地址'))
      ElMessage.error('上传响应异常')
      return
    }
    tenantHomeVideoDraft.value = url
    await handleUpdateTenantHomeVideo()
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || '视频上传失败')
  }
}

async function handleUpdateSiteFavicon() {
  const nextUrl = String(siteFaviconDraft.value || '').trim()
  if (nextUrl.startsWith('data:') || nextUrl.startsWith('blob:')) {
    ElMessage.warning('请通过上传按钮选择图片，勿粘贴 base64 或浏览器临时预览地址')
    return
  }
  if (nextUrl.length > 500) {
    ElMessage.warning('图标地址长度不能超过 500')
    return
  }
  siteFaviconSaving.value = true
  try {
    await updateAdminSiteFavicon(nextUrl)
    siteFaviconUrl.value = resolveMediaUrl(nextUrl)
    applySiteFavicon(resolveMediaUrl(nextUrl))
    ElMessage.success('网站标签页图标已更新，请刷新其他已打开的标签页查看')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '网站图标更新失败')
  } finally {
    siteFaviconSaving.value = false
  }
}

async function handleClearSiteFavicon() {
  siteFaviconDraft.value = ''
  await handleUpdateSiteFavicon()
}

async function handleUpdateSiteBrandLogo() {
  const nextUrl = String(siteBrandLogoDraft.value || '').trim()
  if (nextUrl.startsWith('data:') || nextUrl.startsWith('blob:')) {
    ElMessage.warning('请通过上传按钮选择图片，勿粘贴 base64 或浏览器临时预览地址')
    return
  }
  if (nextUrl.length > 500) {
    ElMessage.warning('Logo 地址长度不能超过 500')
    return
  }
  siteBrandLogoSaving.value = true
  try {
    await updateAdminSiteBrandLogo(nextUrl)
    siteBrandLogoUrl.value = resolveMediaUrl(nextUrl)
    ElMessage.success('页头 Logo 已更新，请刷新租客端页面查看')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '页头 Logo 更新失败')
  } finally {
    siteBrandLogoSaving.value = false
  }
}

async function handleClearSiteBrandLogo() {
  siteBrandLogoDraft.value = ''
  await handleUpdateSiteBrandLogo()
}

async function handleSiteBrandLogoUpload(options) {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/site-brand-logo/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || 'Logo 上传失败')
      return
    }
    const url = String(data?.data?.url || '').trim()
    if (!url) {
      onError(new Error('未返回 Logo 地址'))
      ElMessage.error('上传响应异常')
      return
    }
    siteBrandLogoDraft.value = url
    await handleUpdateSiteBrandLogo()
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || 'Logo 上传失败')
  }
}

async function handleSiteFaviconUpload(options) {
  const { file, onSuccess, onError } = options
  const formData = new FormData()
  formData.append('file', file)
  try {
    const { data } = await http.post('/admin/dashboard/site-favicon/upload', formData)
    if (!data.success) {
      const err = new Error(data.message || '上传失败')
      onError(err)
      ElMessage.error(data.message || '图标上传失败')
      return
    }
    const url = String(data?.data?.url || '').trim()
    if (!url) {
      onError(new Error('未返回图标地址'))
      ElMessage.error('上传响应异常')
      return
    }
    siteFaviconDraft.value = url
    await handleUpdateSiteFavicon()
    onSuccess(data)
  } catch (error) {
    onError(error)
    ElMessage.error(error?.response?.data?.message || '图标上传失败')
  }
}

async function handleUpdateSystemIntro() {
  const next = String(systemIntroDraft.value || '').trim()
  if (!next) {
    ElMessage.warning('系统简介不能为空')
    return
  }
  if (next.length > 10000) {
    ElMessage.warning('系统简介长度不能超过 10000')
    return
  }
  systemIntroSaving.value = true
  try {
    await updateAdminSystemIntro(next)
    systemIntroText.value = next
    ElMessage.success('系统简介已更新')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '系统简介更新失败')
  } finally {
    systemIntroSaving.value = false
  }
}

async function handleMaintenanceSwitchBeforeChange() {
  const next = maintenanceStatus.value === '1' ? '0' : '1'
  try {
    await updateAdminSystemMaintenanceStatus(next)
    ElMessage.success('系统运行状态已更新')
    return true
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '系统运行状态更新失败')
    return false
  }
}

async function handleNoticeDisplayCheck(item, checked) {
  const enabling = Boolean(checked)
  const currentLimit = Number(noticeDisplayLimit.value || 0)
  if (enabling && String(item.status) !== '1' && enabledNoticeCount.value >= currentLimit) {
    ElMessage.warning('已达到展示条数上限，请先调大条数或取消其他公告')
    return
  }
  try {
    await updateAdminNoticeStatus(item.id, enabling ? '1' : '0')
    ElMessage.success('公告展示状态已更新')
    await loadNotices()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告展示状态更新失败')
  }
}
</script>

<style scoped>
.admin-vehicle-images__row {
  display: grid;
  grid-template-columns: 56px 1fr auto auto;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
}

.admin-vehicle-images__index {
  color: rgba(255, 235, 193, 0.75);
  font-size: 12px;
  text-align: right;
}

.admin-vehicle-images__status {
  margin: 8px 0 0;
  color: rgba(248, 222, 175, 0.82);
  font-size: 12px;
}

.admin-vehicle-images__add-row {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
}

.admin-vehicle-images__clear-row {
  display: flex;
  justify-content: flex-end;
  align-items: flex-start;
  padding-top: 18px;
}

.admin-vehicle-images__btn {
  border-radius: 10px;
  border: 1px solid rgba(248, 210, 134, 0.3);
  background: linear-gradient(140deg, rgba(38, 30, 20, 0.9), rgba(25, 22, 20, 0.9));
  color: #f8dfab;
}

.admin-vehicle-images__btn:hover {
  border-color: rgba(248, 210, 134, 0.6);
  color: #ffe7b7;
  background: linear-gradient(140deg, rgba(63, 47, 29, 0.95), rgba(40, 32, 24, 0.95));
}

.admin-vehicle-images__btn:disabled {
  opacity: 0.45;
}

.admin-vehicle-images__btn--remove {
  border-color: rgba(232, 150, 125, 0.45);
  color: #f2b8a9;
}

.admin-vehicle-images__btn--remove:hover {
  border-color: rgba(232, 150, 125, 0.75);
  color: #ffd1c6;
  background: linear-gradient(140deg, rgba(73, 36, 28, 0.95), rgba(52, 30, 24, 0.95));
}

.admin-vehicle-images__typed-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.admin-vehicle-images__typed-card {
  border: 1px solid rgba(248, 210, 134, 0.22);
  border-radius: 10px;
  padding: 12px;
  background: linear-gradient(140deg, rgba(20, 18, 17, 0.75), rgba(24, 18, 14, 0.72));
  min-height: 196px;
}

.admin-vehicle-images__typed-title {
  margin: 0 0 8px;
  color: #f6d9a2;
  font-size: 12px;
}

.admin-vehicle-images__typed-actions {
  margin-top: 8px;
  display: flex;
  gap: 8px;
}

.admin-vehicle-form__logo-block {
  margin-top: 6px;
  padding-top: 4px;
}

.admin-vehicle-form__photos-block {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px dashed rgba(248, 210, 134, 0.22);
}

.admin-vehicle-form__photos-block :deep(.el-form-item__label) {
  padding-top: 2px;
}

.admin-vehicle-logo__upload-card {
  margin-top: 8px;
}

.admin-vehicle-logo__upload-card .admin-vehicle-upload__tip {
  margin: 10px 0 0;
}

.admin-vehicle-upload--slot :deep(.el-upload-dragger) {
  padding: 14px 10px;
  border-radius: 10px;
}

.admin-vehicle-images__extra-upload-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 10px;
  align-items: start;
}

.admin-vehicle-upload--extra {
  width: 100%;
}

.admin-vehicle-upload--extra :deep(.el-upload),
.admin-vehicle-upload--extra :deep(.el-upload-dragger) {
  width: 100%;
}

/* 避免点击表单左侧标签误触发右侧下拉展开 */
.admin-vehicle-dialog :deep(.el-form-item__label) {
  pointer-events: none;
}

.admin-page__panel {
  position: relative;
}

.admin-page__panel-actions {
  position: absolute;
  top: 12px;
  right: 14px;
  z-index: 6;
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.admin-page__tabs-status {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.admin-page__tabs-status-label {
  color: #efd39d;
  font-size: 14px;
  font-weight: 600;
}

.admin-page__filters-submit,
.admin-page__toolbar-submit {
  margin-left: auto;
}

.admin-page__toolbar--users {
  align-items: center;
}

.admin-page__users-type-filter {
  width: 188px;
}

.admin-page__users-store-filter {
  width: 188px;
}

.admin-page__store-name-filter,
.admin-page__store-status-filter {
  width: 168px;
}

.admin-page__users-type-filter :deep(.el-select__wrapper),
.admin-page__users-type-filter :deep(.el-input__wrapper),
.admin-page__users-store-filter :deep(.el-select__wrapper) {
  min-height: 36px;
  padding-right: 12px !important;
  border-radius: 10px !important;
  background: linear-gradient(135deg, rgba(242, 207, 145, 0.92), rgba(220, 166, 84, 0.88)) !important;
  box-shadow: 0 0 0 1px rgba(255, 213, 142, 0.3) inset !important;
}

.admin-page__users-type-filter :deep(.el-select__selected-item),
.admin-page__users-type-filter :deep(.el-select__placeholder),
.admin-page__users-type-filter :deep(.el-input__inner),
.admin-page__users-type-filter :deep(.el-input__inner::placeholder),
.admin-page__users-store-filter :deep(.el-select__selected-item),
.admin-page__users-store-filter :deep(.el-select__placeholder) {
  color: rgba(56, 34, 10, 0.92) !important;
}

.admin-page__store-name-filter :deep(.el-select__wrapper),
.admin-page__store-name-filter :deep(.el-input__wrapper),
.admin-page__store-status-filter :deep(.el-select__wrapper),
.admin-page__store-status-filter :deep(.el-input__wrapper) {
  background: rgba(35, 24, 16, 0.9) !important;
  background-color: rgba(35, 24, 16, 0.9) !important;
  box-shadow: 0 0 0 1px rgba(255, 213, 142, 0.28) inset !important;
}

.admin-page__store-name-filter :deep(.el-select__placeholder),
.admin-page__store-name-filter :deep(.el-select__selected-item),
.admin-page__store-name-filter :deep(.el-input__inner),
.admin-page__store-status-filter :deep(.el-select__placeholder),
.admin-page__store-status-filter :deep(.el-select__selected-item),
.admin-page__store-status-filter :deep(.el-input__inner) {
  color: rgba(255, 239, 213, 0.95) !important;
}

.admin-page__store-name-filter :deep(.el-select__caret),
.admin-page__store-status-filter :deep(.el-select__caret) {
  color: rgba(239, 214, 176, 0.84) !important;
}

.admin-page__table-row--store-log {
  border-top: 1px dashed rgba(248, 210, 134, 0.22);
  background: linear-gradient(180deg, rgba(29, 22, 16, 0.78), rgba(20, 16, 13, 0.72));
}

.admin-page__store-log-timeline {
  display: flex;
  flex-direction: column;
  gap: 6px;
  align-items: flex-start;
}

.admin-page__store-log-item {
  position: relative;
  padding-left: 14px;
  color: rgba(245, 226, 193, 0.95);
}

.admin-page__store-log-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 7px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #e8b45f;
  box-shadow: 0 0 0 3px rgba(232, 180, 95, 0.14);
}

.admin-page__store-window {
  display: inline-block;
  max-width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.admin-vehicle-price-row {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 10px;
  width: 100%;
}

.admin-page__vehicle-status-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 64px;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  line-height: 1.2;
  border: 1px solid rgba(255, 214, 150, 0.24);
  background: rgba(45, 34, 23, 0.7);
  color: #f8e6c5;
}

.admin-page__vehicle-status-tag--0 {
  color: #e8fff6;
  border-color: rgba(120, 230, 190, 0.5);
  background: linear-gradient(140deg, rgba(23, 92, 73, 0.92), rgba(12, 46, 37, 0.92));
}

.admin-page__vehicle-status-tag--1 {
  color: #fff7ea;
  border-color: rgba(246, 194, 129, 0.55);
  background: linear-gradient(140deg, rgba(136, 84, 29, 0.92), rgba(68, 40, 15, 0.92));
}

.admin-page__vehicle-status-tag--2 {
  color: #eaf5ff;
  border-color: rgba(142, 196, 255, 0.56);
  background: linear-gradient(140deg, rgba(39, 78, 136, 0.92), rgba(17, 35, 62, 0.92));
}

.admin-page__vehicle-status-tag--3 {
  color: #f3eeff;
  border-color: rgba(201, 182, 255, 0.5);
  background: linear-gradient(140deg, rgba(85, 56, 124, 0.9), rgba(39, 26, 57, 0.94));
}

.admin-page__vehicle-status-tag--4 {
  color: #fff8df;
  border-color: rgba(255, 223, 128, 0.55);
  background: linear-gradient(140deg, rgba(140, 106, 30, 0.94), rgba(71, 52, 16, 0.94));
}

.admin-page__vehicle-status-tag--5 {
  color: #ffeef1;
  border-color: rgba(255, 153, 169, 0.58);
  background: linear-gradient(140deg, rgba(146, 48, 66, 0.94), rgba(75, 24, 33, 0.94));
}

.admin-page__vehicle-status-tag--6 {
  color: #eef2f6;
  border-color: rgba(179, 193, 208, 0.58);
  background: linear-gradient(140deg, rgba(73, 84, 96, 0.92), rgba(36, 44, 52, 0.94));
}

.admin-page__vehicle-status-tag--unissued {
  color: #ffe8e8;
  border-color: rgba(255, 149, 149, 0.56);
  background: linear-gradient(135deg, rgba(142, 30, 34, 0.94), rgba(92, 20, 23, 0.94));
}

.admin-page__vehicle-model-cell {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.admin-page__toolbar--users .admin-page__users-hint {
  margin: 0;
  flex: 1;
}

.admin-page__filters--finance {
  display: grid;
  grid-template-columns: repeat(5, minmax(160px, 1fr)) auto auto;
  align-items: center;
  gap: 12px;
}

.admin-page__filters--finance .admin-page__filters-submit {
  margin-left: 0;
  justify-self: end;
}

.admin-page__finance-import :deep(.el-upload) {
  display: inline-flex;
}

.admin-page__finance-import-btn {
  height: 38px;
  padding: 0 18px;
  border: 1px solid rgba(248, 210, 134, 0.42);
  border-radius: 999px;
  color: #2a1a07;
  font-weight: 700;
  background: linear-gradient(135deg, #f2cf91, #dca654);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.26);
}

.admin-page__finance-import-btn:hover {
  background: linear-gradient(135deg, #f7dba8, #e2b36c);
  color: #2a1a07;
  border-color: rgba(248, 210, 134, 0.52);
}

.admin-page__finance-import-hint {
  margin: 0 0 12px;
  font-size: 12px;
  line-height: 1.5;
  color: rgba(244, 239, 228, 0.55);
}

.admin-page__filters--vehicles {
  display: grid;
  grid-template-columns: repeat(4, minmax(160px, 1fr)) auto;
  align-items: center;
  gap: 12px;
}

.admin-page__filters--vehicles .admin-page__filters-submit {
  margin-left: 0;
  justify-self: end;
}

.admin-page__dispatch-warning-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 0 0 12px;
}

.admin-page__dispatch-warning {
  padding: 8px 12px;
  border-radius: 10px;
  font-size: 12px;
  border: 1px solid rgba(240, 204, 132, 0.3);
  background: rgba(32, 25, 18, 0.85);
  color: rgba(249, 229, 192, 0.94);
}

.admin-page__dispatch-warning--high {
  border-color: rgba(255, 153, 124, 0.58);
  color: #ffd9ce;
  background: linear-gradient(135deg, rgba(93, 43, 29, 0.82), rgba(44, 23, 19, 0.82));
}

.admin-page__dispatch-warning--mid {
  border-color: rgba(248, 210, 134, 0.46);
}

.admin-page__dispatch-warning--ok {
  border-color: rgba(128, 223, 187, 0.46);
  color: #d8ffef;
}

.admin-page__table-row--dispatch-requests {
  grid-template-columns: 1.1fr 1.2fr 0.6fr 0.8fr 1.6fr 0.9fr 1fr;
}

.admin-page__table-row--dispatch-requests-store {
  grid-template-columns: 1.2fr 1.2fr 0.6fr 0.8fr 0.9fr 1.6fr;
}

.admin-page__table--dispatch-requests .admin-page__table-row--dispatch-requests span {
  word-break: break-word;
}

.admin-page__table--dispatch-requests .admin-page__table-row--dispatch-requests-store span {
  word-break: break-word;
}

.admin-page__dispatch-approve-btn {
  border: 1px solid rgba(120, 220, 170, 0.45);
  border-radius: 10px;
  color: #d7ffe9 !important;
  background: linear-gradient(135deg, rgba(24, 78, 58, 0.92), rgba(18, 57, 43, 0.9));
}

.admin-page__dispatch-approve-btn:hover {
  border-color: rgba(152, 236, 193, 0.72);
  color: #ecfff6 !important;
  background: linear-gradient(135deg, rgba(31, 95, 69, 0.96), rgba(22, 74, 53, 0.94));
}

.admin-page__dispatch-reject-btn {
  border: 1px solid rgba(236, 142, 142, 0.45);
  border-radius: 10px;
  color: #ffe2df !important;
  background: linear-gradient(135deg, rgba(102, 43, 43, 0.9), rgba(71, 30, 30, 0.88));
}

.admin-page__dispatch-reject-btn:hover {
  border-color: rgba(246, 171, 171, 0.72);
  color: #fff1ef !important;
  background: linear-gradient(135deg, rgba(119, 52, 52, 0.94), rgba(86, 37, 37, 0.92));
}

:deep(.dispatch-request-dialog .el-radio__label) {
  color: rgba(243, 219, 171, 0.94);
  font-weight: 600;
}

:deep(.dispatch-request-dialog.el-dialog) {
  border: 1px solid rgba(232, 190, 108, 0.34);
  border-radius: 14px;
  background: linear-gradient(180deg, rgba(28, 22, 16, 0.98), rgba(16, 14, 12, 0.98));
  box-shadow: 0 16px 34px rgba(0, 0, 0, 0.45);
}

:deep(.dispatch-request-dialog .el-dialog__header) {
  margin-right: 0;
  border-bottom: 1px solid rgba(232, 190, 108, 0.18);
  padding: 18px 22px 14px;
}

:deep(.dispatch-request-dialog .el-dialog__title) {
  color: #f3ddb2;
  font-size: 40px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

:deep(.dispatch-request-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: rgba(240, 218, 173, 0.72);
  font-size: 18px;
}

:deep(.dispatch-request-dialog .el-dialog__headerbtn:hover .el-dialog__close) {
  color: #ffe7b3;
}

:deep(.dispatch-request-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
  background: linear-gradient(180deg, rgba(28, 22, 16, 0.98), rgba(16, 14, 12, 0.98));
}

:deep(.dispatch-request-dialog .el-form-item__label) {
  color: rgba(241, 214, 162, 0.86);
  font-weight: 600;
}

:deep(.dispatch-request-dialog .el-dialog__footer) {
  border-top: 1px solid rgba(232, 190, 108, 0.16);
  padding: 14px 22px 18px;
  background: linear-gradient(180deg, rgba(24, 19, 14, 0.98), rgba(16, 14, 12, 0.98));
}

:deep(.dispatch-request-dialog .el-input__wrapper),
:deep(.dispatch-request-dialog .el-textarea__inner) {
  background: rgba(38, 29, 21, 0.92);
  color: rgba(249, 229, 192, 0.96);
  box-shadow: 0 0 0 1px rgba(240, 204, 132, 0.3) inset !important;
}

:deep(.dispatch-request-dialog .el-input__inner::placeholder),
:deep(.dispatch-request-dialog .el-textarea__inner::placeholder) {
  color: rgba(222, 190, 139, 0.72);
}

:deep(.dispatch-request-dialog .el-radio__inner) {
  border-color: rgba(240, 204, 132, 0.68);
  background: rgba(44, 34, 24, 0.92);
}

:deep(.dispatch-request-dialog .el-radio__input.is-checked .el-radio__inner) {
  border-color: rgba(244, 208, 137, 0.96);
  background: linear-gradient(135deg, #f2cf91, #dca654) !important;
}

:deep(.dispatch-request-dialog .el-radio__input.is-checked + .el-radio__label) {
  color: #f7e2bc;
}

:deep(.dispatch-request-dialog .el-radio__input.is-checked .el-radio__inner::after) {
  background-color: #2e1d08 !important;
}

:deep(.dispatch-request-dialog .el-radio) {
  --el-radio-input-border-color: rgba(240, 204, 132, 0.68) !important;
  --el-radio-input-bg-color: rgba(44, 34, 24, 0.92) !important;
  --el-radio-checked-bg-color: #e2b365 !important;
  --el-radio-checked-input-border-color: rgba(244, 208, 137, 0.96) !important;
  --el-radio-checked-text-color: #f7e2bc !important;
  --el-color-primary: #e2b365 !important;
}

.dispatch-request-dialog :deep(.el-input-number) {
  width: 160px;
}

:deep(.dispatch-request-dialog .el-input-number__decrease),
:deep(.dispatch-request-dialog .el-input-number__increase) {
  color: #3a260d !important;
  border-color: rgba(243, 213, 156, 0.82) !important;
  background: linear-gradient(135deg, rgba(240, 206, 141, 0.98), rgba(220, 170, 84, 0.98)) !important;
}

:deep(.dispatch-request-dialog .el-input-number__decrease:hover),
:deep(.dispatch-request-dialog .el-input-number__increase:hover) {
  color: #2b1b08 !important;
  background: linear-gradient(135deg, rgba(246, 218, 164, 0.99), rgba(228, 182, 98, 0.99)) !important;
}

:deep(.dispatch-request-dialog .el-input-number__decrease.is-disabled),
:deep(.dispatch-request-dialog .el-input-number__increase.is-disabled) {
  color: rgba(84, 59, 25, 0.68) !important;
  background: linear-gradient(135deg, rgba(212, 183, 129, 0.72), rgba(186, 145, 75, 0.72)) !important;
}

.dispatch-request-dialog :deep(.el-input-number .el-input__wrapper) {
  background: rgba(38, 29, 21, 0.92);
  box-shadow: 0 0 0 1px rgba(240, 204, 132, 0.3) inset;
}

.dispatch-request-dialog :deep(.el-input-number .el-input__inner) {
  color: rgba(249, 229, 192, 0.96);
  font-weight: 700;
}

.dispatch-request-dialog__cancel {
  border-color: rgba(232, 190, 108, 0.36);
  color: rgba(248, 226, 184, 0.92);
  background: rgba(46, 35, 24, 0.9);
}

.dispatch-request-dialog__cancel:hover {
  border-color: rgba(232, 190, 108, 0.66);
  color: #fff0cf;
  background: rgba(61, 47, 33, 0.95);
}

.dispatch-request-dialog__confirm {
  border: none;
  color: #2a1a07;
  font-weight: 700;
  background: linear-gradient(135deg, #f2cf91, #dca654);
}

.dispatch-request-dialog__confirm:hover {
  background: linear-gradient(135deg, #f7dba8, #e2b36c);
  color: #2a1a07;
}

@media (max-width: 1280px) {
  .admin-page__filters--finance {
    grid-template-columns: repeat(2, minmax(160px, 1fr));
  }

  .admin-page__filters--finance .admin-page__filters-submit {
    grid-column: span 2;
    justify-self: end;
  }

  .admin-page__filters--vehicles {
    grid-template-columns: repeat(2, minmax(160px, 1fr));
  }

  .admin-page__filters--vehicles .admin-page__filters-submit {
    grid-column: span 2;
    justify-self: end;
  }
}

.admin-page__filters :deep(.el-select__placeholder),
.admin-page__filters :deep(.el-input__wrapper input::placeholder),
.admin-page__filters :deep(.el-input__inner::placeholder) {
  color: rgba(245, 225, 190, 0.9) !important;
  opacity: 1 !important;
}

.admin-page__tabs-status :deep(.el-switch__core) {
  border: 1px solid rgba(248, 210, 134, 0.45);
  box-shadow: inset 0 0 0 1px rgba(25, 18, 12, 0.35);
}

.admin-page__tabs-status :deep(.el-switch.is-checked .el-switch__core) {
  border-color: rgba(248, 210, 134, 0.72);
}

.admin-page__tabs-status :deep(.el-switch__action) {
  background: linear-gradient(145deg, #ffe4b0, #f3c979);
  border: 1px solid rgba(140, 97, 30, 0.45);
}

.admin-page__tabs-status :deep(.el-switch__label) {
  color: #f7ddb0 !important;
  font-weight: 600;
}

.admin-page__tabs-status :deep(.el-switch.is-checked .el-switch__inner .is-text) {
  color: #2b1908 !important;
  font-weight: 700;
}

.admin-page__tabs-status :deep(.el-switch:not(.is-checked) .el-switch__inner .is-text) {
  color: #f3d8a8 !important;
}

.admin-page__hero-admin-actions {
  display: flex;
  width: 100%;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.admin-page__hero-add-btn {
  border: 1px solid rgba(248, 210, 134, 0.42);
  color: #f9e5bf;
  background: linear-gradient(135deg, rgba(63, 45, 24, 0.96), rgba(44, 34, 23, 0.92));
  border-radius: 999px;
  padding: 0 20px;
  height: 38px;
  font-weight: 700;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.26), inset 0 1px 0 rgba(255, 225, 166, 0.12);
}

.admin-page__hero-add-btn:hover {
  color: #fff2d5;
  border-color: rgba(248, 210, 134, 0.7);
  background: linear-gradient(135deg, rgba(81, 57, 29, 0.98), rgba(55, 41, 27, 0.95));
}

.admin-page__hero-logout-btn {
  border: 1px solid rgba(248, 210, 134, 0.38);
  color: rgba(249, 226, 186, 0.95);
  background: rgba(33, 24, 17, 0.86);
  border-radius: 999px;
  height: 38px;
  padding: 0 20px;
  font-weight: 700;
}

.admin-page__hero-logout-btn:hover {
  border-color: rgba(248, 210, 134, 0.7);
  color: #fff2d5;
  background: rgba(53, 39, 27, 0.94);
}

.admin-page :deep(.el-select__caret) {
  display: inline-flex !important;
  color: rgba(239, 214, 176, 0.9) !important;
}

.admin-page__hero-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
  gap: 10px;
}

.admin-page__floating-tools {
  position: fixed;
  right: 24px;
  top: 14px;
  z-index: 90;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.admin-page__floating-export {
  height: 42px;
  padding: 0 18px;
  border: 1px solid rgba(248, 210, 134, 0.42);
  border-radius: 999px;
  color: #2a1a07;
  font-weight: 700;
  background: linear-gradient(135deg, #f2cf91, #dca654);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.36);
}

.admin-page__floating-export:hover {
  background: linear-gradient(135deg, #f7dba8, #e2b36c);
}

.admin-page__tabs-status--hero {
  padding: 6px 10px;
  border-radius: 999px;
  border: 1px solid rgba(248, 210, 134, 0.24);
  background: rgba(19, 15, 12, 0.78);
}

.admin-page__finance-export-hint {
  margin: 8px 0 0;
  color: rgba(241, 214, 162, 0.74);
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .admin-page__floating-tools {
    right: 14px;
    top: 10px;
    gap: 8px;
  }

  .admin-page__floating-export {
    height: 38px;
    padding: 0 14px;
    font-size: 12px;
  }
}

:deep(.finance-export-dialog.el-dialog) {
  border: 1px solid rgba(232, 190, 108, 0.34);
  border-radius: 14px;
  background: linear-gradient(180deg, rgba(28, 22, 16, 0.98), rgba(16, 14, 12, 0.98));
  box-shadow: 0 16px 34px rgba(0, 0, 0, 0.45);
}

:deep(.finance-export-dialog .el-dialog__header) {
  margin-right: 0;
  border-bottom: 1px solid rgba(232, 190, 108, 0.18);
  padding: 18px 22px 14px;
}

:deep(.finance-export-dialog .el-dialog__title) {
  color: #f3ddb2;
  font-size: 30px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

:deep(.finance-export-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: rgba(240, 218, 173, 0.72);
  font-size: 18px;
}

:deep(.finance-export-dialog .el-dialog__headerbtn:hover .el-dialog__close) {
  color: #ffe7b3;
}

:deep(.finance-export-dialog .el-dialog__body) {
  padding: 18px 22px 8px;
  background: linear-gradient(180deg, rgba(28, 22, 16, 0.98), rgba(16, 14, 12, 0.98));
}

:deep(.finance-export-dialog .el-form-item__label) {
  color: rgba(241, 214, 162, 0.86);
  font-weight: 600;
}

.finance-export-dialog__scope {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 18px;
}

.finance-export-dialog__scope :deep(.el-radio) {
  margin-right: 0;
}

.finance-export-dialog__scope :deep(.el-radio__label) {
  color: rgba(243, 219, 171, 0.94);
  font-weight: 600;
}

.finance-export-dialog__scope :deep(.el-radio.is-disabled .el-radio__label) {
  color: rgba(201, 172, 123, 0.42);
}

:deep(.finance-export-dialog .el-select .el-input__wrapper) {
  background: linear-gradient(135deg, rgba(240, 206, 141, 0.98), rgba(220, 170, 84, 0.98));
  border: 1px solid rgba(243, 213, 156, 0.78);
  box-shadow: none;
}

:deep(.finance-export-dialog .el-select .el-input__inner) {
  color: #3a260d;
  font-weight: 600;
}

:deep(.finance-export-dialog .el-select .el-input__wrapper:hover) {
  border-color: rgba(255, 232, 186, 0.95);
  background: linear-gradient(135deg, rgba(246, 218, 164, 0.99), rgba(228, 182, 98, 0.99));
}

:deep(.finance-export-dialog .el-select.is-focus .el-input__wrapper) {
  border-color: rgba(255, 236, 197, 0.98);
  background: linear-gradient(135deg, rgba(249, 224, 175, 1), rgba(233, 191, 112, 1));
  box-shadow: 0 0 0 1px rgba(255, 226, 165, 0.35);
}

:deep(.finance-export-dialog .el-select .el-tag) {
  border-color: rgba(232, 190, 108, 0.42);
  color: #f5deb0;
  background: rgba(63, 48, 33, 0.9);
}

:deep(.finance-export-dialog .el-select .el-input__inner::placeholder) {
  color: rgba(89, 63, 26, 0.72);
}

:deep(.finance-export-dialog__store-select .el-select__wrapper) {
  background: linear-gradient(135deg, rgba(240, 206, 141, 0.98), rgba(220, 170, 84, 0.98)) !important;
  border: 1px solid rgba(243, 213, 156, 0.78) !important;
  box-shadow: none !important;
}

:deep(.finance-export-dialog__store-select .el-select__wrapper:hover) {
  border-color: rgba(255, 232, 186, 0.95) !important;
  background: linear-gradient(135deg, rgba(246, 218, 164, 0.99), rgba(228, 182, 98, 0.99)) !important;
}

:deep(.finance-export-dialog__store-select.is-focused .el-select__wrapper) {
  border-color: rgba(255, 236, 197, 0.98) !important;
  background: linear-gradient(135deg, rgba(249, 224, 175, 1), rgba(233, 191, 112, 1)) !important;
  box-shadow: 0 0 0 1px rgba(255, 226, 165, 0.35) !important;
}

:deep(.finance-export-dialog__store-select .el-select__placeholder),
:deep(.finance-export-dialog__store-select .el-select__selected-item),
:deep(.finance-export-dialog__store-select .el-select__input-wrapper input) {
  color: #3a260d !important;
}

:deep(.finance-export-dialog .el-dialog__footer) {
  border-top: 1px solid rgba(232, 190, 108, 0.16);
  padding: 14px 22px 18px;
  background: linear-gradient(180deg, rgba(24, 19, 14, 0.98), rgba(16, 14, 12, 0.98));
}

.finance-export-dialog__cancel {
  border-color: rgba(232, 190, 108, 0.36);
  color: rgba(248, 226, 184, 0.92);
  background: rgba(46, 35, 24, 0.9);
}

.finance-export-dialog__cancel:hover {
  border-color: rgba(232, 190, 108, 0.66);
  color: #fff0cf;
  background: rgba(61, 47, 33, 0.95);
}

.finance-export-dialog__confirm {
  border: none;
  color: #2a1a07;
  font-weight: 700;
  background: linear-gradient(135deg, #f2cf91, #dca654);
}

.finance-export-dialog__confirm:hover {
  background: linear-gradient(135deg, #f7dba8, #e2b36c);
}

.admin-page__tabs-status {
  align-self: stretch;
  justify-content: flex-end;
}

.admin-page__users-type-filter :deep(.el-select__caret) {
  display: inline-flex !important;
  color: rgba(239, 214, 176, 0.9) !important;
  right: 10px;
  font-size: 14px;
}

.admin-page__users-store-filter :deep(.el-select__caret) {
  display: inline-flex !important;
  color: rgba(239, 214, 176, 0.9) !important;
  right: 10px;
  font-size: 14px;
}

.admin-page__trend-panel {
  margin: 10px 0 16px;
  border: 1px solid rgba(230, 186, 104, 0.24);
  border-radius: 16px;
  padding: 14px 16px 10px;
  background: linear-gradient(180deg, rgba(19, 16, 13, 0.92), rgba(12, 11, 10, 0.86));
}

.admin-page__trend-head p {
  margin: 0;
  font-size: 16px;
  color: #f3ddaf;
  font-weight: 700;
}

.admin-page__trend-head span {
  color: rgba(233, 211, 166, 0.72);
  font-size: 12px;
}

.admin-page__trend-chart {
  margin-top: 8px;
  height: 140px;
}

.admin-page__trend-svg {
  width: 100%;
  height: 100%;
}

.admin-page__trend-line {
  fill: none;
  stroke: #e8c17a;
  stroke-width: 1.3;
  stroke-linejoin: round;
  stroke-linecap: round;
}

.admin-page__trend-area {
  fill: url(#adminRevenueArea);
}

.admin-page__trend-foot {
  margin-top: 4px;
  display: flex;
  justify-content: space-between;
  color: rgba(237, 213, 168, 0.78);
  font-size: 12px;
}

.admin-page__stats--entry article {
  cursor: pointer;
  transition: transform 0.16s ease, border-color 0.16s ease, box-shadow 0.16s ease;
}

.admin-page__stats--entry article:hover {
  transform: translateY(-1px);
  border-color: rgba(232, 190, 108, 0.52);
  box-shadow: 0 10px 18px rgba(0, 0, 0, 0.26);
}

.admin-page__notice-entry {
  margin: 12px 0 16px;
  position: relative;
  z-index: 1;
}

.admin-page__notice-entry-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border: 1px solid rgba(232, 190, 108, 0.28);
  border-radius: 14px;
  padding: 14px 16px;
  background: linear-gradient(145deg, rgba(30, 23, 17, 0.9), rgba(16, 13, 10, 0.9));
}

.admin-page__notice-entry-card--video {
  border-color: rgba(248, 210, 134, 0.38);
  background: linear-gradient(145deg, rgba(36, 27, 18, 0.92), rgba(18, 14, 10, 0.92));
}

.admin-page__notice-entry-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.admin-page__notice-entry-label {
  color: #f6dfb0;
  font-size: 16px;
  font-weight: 700;
}

.admin-page__notice-entry-content p {
  margin: 0;
  color: rgba(239, 218, 179, 0.78);
  font-size: 13px;
}

.admin-page__notice-entry-btn {
  border: 1px solid rgba(248, 210, 134, 0.42);
  color: #f9e5bf;
  background: linear-gradient(135deg, rgba(63, 45, 24, 0.96), rgba(44, 34, 23, 0.92));
  border-radius: 999px;
  height: 36px;
  padding: 0 16px;
  font-weight: 700;
}

.admin-page__notice-entry-btn:hover {
  color: #fff2d5;
  border-color: rgba(248, 210, 134, 0.7);
  background: linear-gradient(135deg, rgba(81, 57, 29, 0.98), rgba(55, 41, 27, 0.95));
}

.admin-page__video-entry-layout {
  width: 100%;
  display: grid;
  grid-template-columns: minmax(280px, 1fr) minmax(420px, 1.4fr);
  gap: 16px;
  align-items: start;
}

.admin-page__video-entry-status {
  margin-top: 2px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: rgba(240, 222, 186, 0.86);
  font-size: 12px;
}

.admin-page__video-status-dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: linear-gradient(145deg, #f3d082, #c88c29);
  box-shadow: 0 0 0 4px rgba(237, 188, 99, 0.16);
}

.admin-page__video-entry-tools {
  margin-top: 2px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: stretch;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid rgba(248, 210, 134, 0.22);
  background: rgba(20, 15, 11, 0.6);
}

.admin-page__video-input {
  width: 100%;
}

.admin-page__video-input :deep(.el-input__wrapper) {
  background: rgba(14, 12, 10, 0.82) !important;
  box-shadow: 0 0 0 1px rgba(248, 210, 134, 0.32) inset !important;
}

.admin-page__video-input :deep(.el-input__inner),
.admin-page__video-input :deep(.el-input__inner::placeholder) {
  color: rgba(246, 226, 190, 0.9);
}

.admin-page__video-input :deep(.el-textarea__inner) {
  background: linear-gradient(145deg, rgba(53, 38, 22, 0.92), rgba(33, 24, 16, 0.9)) !important;
  color: rgba(248, 230, 196, 0.95) !important;
  border: 1px solid rgba(248, 210, 134, 0.34) !important;
}

.admin-page__video-input :deep(.el-textarea__inner::placeholder) {
  color: rgba(228, 198, 148, 0.72) !important;
}

.admin-page__video-input :deep(.el-textarea__inner:focus) {
  border-color: rgba(252, 220, 154, 0.68) !important;
  box-shadow: 0 0 0 2px rgba(232, 186, 104, 0.15) !important;
}

.admin-page__video-entry-actions {
  display: flex;
  justify-content: flex-end;
}

.admin-page__video-entry-actions .admin-page__notice-entry-btn {
  min-width: 124px;
}

.admin-page__video-upload :deep(.el-upload),
.admin-page__video-upload :deep(.el-upload-dragger) {
  width: 100%;
  height: 58px;
  border-radius: 10px;
  border-color: rgba(248, 210, 134, 0.42) !important;
  background: linear-gradient(145deg, rgba(56, 39, 21, 0.9), rgba(30, 23, 16, 0.9)) !important;
}

.admin-page__video-upload :deep(.el-upload__text) {
  color: rgba(252, 234, 201, 0.94);
  font-size: 12px;
  font-weight: 600;
}

.admin-page__brand-logo-preview {
  display: block;
  max-width: 180px;
  max-height: 56px;
  margin-top: 8px;
  object-fit: contain;
}

.admin-page__favicon-preview {
  display: block;
  width: 32px;
  height: 32px;
  margin-top: 10px;
  object-fit: contain;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.08);
}

.admin-page__video-entry-actions .admin-page__notice-entry-btn--ghost {
  margin-left: 8px;
}

@media (max-width: 980px) {
  .admin-page__video-entry-layout {
    grid-template-columns: 1fr;
  }
}

.admin-page__notice-tools {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.admin-page__notice-selected {
  color: rgba(240, 220, 183, 0.78);
  font-size: 13px;
}

.admin-page__notice-checkbox :deep(.el-checkbox__inner) {
  border-color: rgba(248, 210, 134, 0.62);
  background: rgba(27, 21, 16, 0.95);
}

.admin-page__notice-checkbox :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: linear-gradient(145deg, #c79a47, #8a6125);
  border-color: rgba(248, 210, 134, 0.78);
}

.admin-page__back-btn {
  height: 34px;
  padding: 0 12px;
  border-radius: 999px;
  border: 1px solid rgba(244, 208, 137, 0.42);
  background: linear-gradient(145deg, rgba(58, 45, 30, 0.96), rgba(36, 29, 21, 0.94));
  color: #f7ddb0;
  font-weight: 700;
}

.admin-page__back-btn:hover {
  border-color: rgba(252, 224, 166, 0.68);
  background: linear-gradient(145deg, rgba(79, 61, 40, 0.96), rgba(52, 40, 28, 0.94));
  color: #fff1ce;
}

.admin-tabs :deep(.el-tabs__header) {
  display: none;
}

.admin-page__feature-head {
  margin: 2px 0 14px;
}

.admin-page__feature-head h3 {
  margin: 0;
  color: #f2ddb4;
  font-size: 22px;
}

.admin-page__feature-head span {
  color: rgba(240, 220, 183, 0.72);
  font-size: 13px;
}

.admin-page__pagination {
  margin-top: 16px;
  justify-content: flex-end;
}

.admin-page__table-empty span {
  grid-column: 1 / -1;
  color: rgba(240, 220, 183, 0.65);
  text-align: center;
  padding: 12px 0;
}
</style>
