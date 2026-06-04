<template>
  <aside
    class="compare-basket"
    :class="{
      'compare-basket--mini': !panelOpen,
      'compare-basket--panel': panelOpen
    }"
  >
    <!-- 收起：贴边小条，不占大屏 -->
    <button
      v-if="!panelOpen"
      type="button"
      class="compare-basket__chip"
      :class="{
        'compare-basket__chip--has': compareCount > 0,
        'compare-basket__chip--flash': flashHighlight
      }"
      aria-label="打开车辆对比"
      @click="openPanel"
    >
      <span class="compare-basket__chip-text">对比</span>
      <span v-if="compareCount > 0" class="compare-basket__chip-badge">{{ compareCount }}</span>
    </button>

    <!-- 展开：完整对比区 -->
    <template v-else>
      <div class="compare-basket__head">
        <div>
          <p>对比</p>
          <span>最多同时对比 3 台车</span>
        </div>
        <div class="compare-basket__head-actions">
          <div class="compare-basket__count" title="当前对比数量">
            <el-icon class="compare-basket__count-icon"><Tickets /></el-icon>
            <span class="compare-basket__count-num">{{ compareCount }}</span>
          </div>
          <el-tooltip content="收起对比面板" placement="top">
            <button type="button" class="compare-basket__icon-btn compare-basket__icon-btn--fold" aria-label="收起对比面板" @click="closePanel">
              <el-icon><Back /></el-icon>
            </button>
          </el-tooltip>
        </div>
      </div>

      <div v-if="basket.length" class="compare-basket__list">
        <article v-for="vehicle in basket" :key="vehicle.id" class="compare-basket__item">
          <div>
            <strong>{{ vehicle.brand }} {{ vehicle.modelName }}</strong>
            <p>¥{{ vehicle.dailyPrice }}/天</p>
          </div>
          <el-tooltip content="从对比中移除" placement="top">
            <button type="button" class="compare-basket__icon-btn compare-basket__icon-btn--trash" :aria-label="`移除 ${vehicle.modelName}`" @click="emit('remove', vehicle.id)">
              <el-icon><Delete /></el-icon>
            </button>
          </el-tooltip>
        </article>
      </div>

      <div v-else class="compare-basket__empty">在车辆卡片上点击「加入对比」后，车辆会出现在这里。</div>

      <div class="compare-basket__footer">
        <el-button round class="compare-basket__btn compare-basket__btn--clear" @click="emit('clear')">清空</el-button>
        <el-button round class="compare-basket__btn compare-basket__btn--go" :disabled="compareCount < 2" @click="emit('compare')">
          开始对比
        </el-button>
      </div>
    </template>
  </aside>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Back, Delete, Tickets } from '@element-plus/icons-vue'

const props = defineProps({
  basket: {
    type: Array,
    required: true
  },
  compareCount: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['remove', 'clear', 'compare'])

const panelOpen = ref(false)
const flashHighlight = ref(false)
let flashTimer

watch(
  () => props.compareCount,
  (next, prev) => {
    if (prev === undefined) {
      return
    }
    if (next === 0) {
      panelOpen.value = false
      flashHighlight.value = false
      return
    }
    if (next > prev) {
      flashHighlight.value = true
      clearTimeout(flashTimer)
      flashTimer = setTimeout(() => {
        flashHighlight.value = false
      }, 4200)
    }
  }
)

function openPanel() {
  panelOpen.value = true
  flashHighlight.value = false
}

function closePanel() {
  panelOpen.value = false
}
</script>

<style scoped>
.compare-basket {
  position: fixed;
  z-index: 20;
  font-family: inherit;
}

.compare-basket--mini {
  right: 18px;
  bottom: 22px;
}

.compare-basket--panel {
  right: 24px;
  bottom: 24px;
  width: min(360px, calc(100vw - 32px));
  padding: 18px;
  border-radius: 22px;
  border: 1px solid rgba(136, 191, 255, 0.2);
  background: rgba(7, 16, 28, 0.82);
  backdrop-filter: blur(18px) saturate(150%);
  -webkit-backdrop-filter: blur(18px) saturate(150%);
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.35);
}

.compare-basket__chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  margin: 0;
  border: 1px solid rgba(212, 175, 95, 0.42);
  border-radius: 999px;
  cursor: pointer;
  font: inherit;
  font-weight: 600;
  font-size: 13px;
  letter-spacing: 0.08em;
  color: rgba(255, 248, 236, 0.95);
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.1), rgba(12, 20, 34, 0.55));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.12), 0 8px 22px rgba(0, 0, 0, 0.25);
  backdrop-filter: blur(12px);
  transition: transform 160ms ease, border-color 180ms ease, box-shadow 200ms ease;
}

.compare-basket__chip:hover {
  transform: translateY(-1px);
  border-color: rgba(232, 200, 130, 0.65);
}

.compare-basket__chip--has {
  border-color: rgba(220, 185, 110, 0.55);
}

.compare-basket__chip--flash {
  animation: compare-basket-flash 0.9s ease-in-out infinite;
}

@keyframes compare-basket-flash {
  0%,
  100% {
    box-shadow:
      inset 0 1px 0 rgba(255, 255, 255, 0.12),
      0 0 0 0 rgba(255, 200, 120, 0);
  }
  50% {
    box-shadow:
      inset 0 1px 0 rgba(255, 255, 255, 0.18),
      0 0 0 10px rgba(255, 200, 100, 0.28),
      0 0 28px rgba(255, 190, 90, 0.45);
  }
}

.compare-basket__chip-text {
  line-height: 1;
}

.compare-basket__chip-badge {
  min-width: 22px;
  height: 22px;
  padding: 0 6px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #1a1410;
  background: linear-gradient(125deg, #c49a3c, #e8c878);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.compare-basket__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.compare-basket__head p {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  color: rgba(255, 248, 238, 0.96);
}

.compare-basket__head span {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: rgba(210, 220, 240, 0.65);
}

.compare-basket__head-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.compare-basket__count {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px 4px 8px;
  border-radius: 999px;
  border: 1px solid rgba(212, 175, 95, 0.45);
  background: linear-gradient(125deg, rgba(90, 62, 28, 0.55), rgba(36, 28, 18, 0.75));
  box-shadow: inset 0 1px 0 rgba(255, 220, 170, 0.12);
}

.compare-basket__count-icon {
  font-size: 16px;
  color: rgba(255, 220, 170, 0.9);
}

.compare-basket__count-num {
  font-size: 14px;
  font-weight: 700;
  color: #fff4e0;
  min-width: 1ch;
  text-align: center;
}

.compare-basket__icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  margin: 0;
  padding: 0;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 12px;
  cursor: pointer;
  color: rgba(240, 236, 228, 0.92);
  background: rgba(255, 255, 255, 0.06);
  transition: transform 160ms ease, border-color 180ms ease, background 200ms ease, color 200ms ease;
}

.compare-basket__icon-btn .el-icon {
  font-size: 18px;
}

.compare-basket__icon-btn:hover {
  transform: translateY(-1px);
  border-color: rgba(212, 175, 95, 0.55);
  background: rgba(255, 255, 255, 0.1);
  color: #fff8f0;
}

.compare-basket__icon-btn:active {
  transform: translateY(0);
}

.compare-basket__icon-btn--trash:hover {
  border-color: rgba(255, 120, 100, 0.45);
  color: #ffc9be;
}

.compare-basket__icon-btn--fold:hover {
  border-color: rgba(200, 220, 255, 0.38);
  color: #eaf2ff;
}

.compare-basket__list {
  display: grid;
  gap: 12px;
  margin: 16px 0;
}

.compare-basket__item {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: center;
  padding: 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.compare-basket__item strong {
  display: block;
  font-size: 14px;
  color: rgba(248, 250, 255, 0.95);
}

.compare-basket__item p {
  margin: 4px 0 0;
  font-size: 13px;
  color: rgba(200, 215, 240, 0.75);
}

.compare-basket__empty {
  margin: 18px 0;
  font-size: 13px;
  line-height: 1.55;
  color: rgba(210, 220, 240, 0.65);
}

.compare-basket__footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  margin-top: 4px;
}

.compare-basket__btn {
  min-width: 108px;
  height: 40px !important;
  padding: 0 18px !important;
  margin: 0 !important;
  font-size: 13px !important;
  font-weight: 600 !important;
  letter-spacing: 0.03em;
  border-radius: 999px !important;
  transition: transform 160ms ease, box-shadow 200ms ease, border-color 200ms ease, background 200ms ease, opacity 200ms ease !important;
}

.compare-basket__btn:hover:not(:disabled) {
  transform: translateY(-1px);
}

.compare-basket__btn:active:not(:disabled) {
  transform: translateY(0);
}

.compare-basket__btn--clear.el-button {
  color: rgba(255, 248, 238, 0.94) !important;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.03)) !important;
  border: 1px solid rgba(212, 175, 95, 0.42) !important;
  box-shadow: inset 0 1px 0 rgba(255, 235, 200, 0.12);
}

.compare-basket__btn--clear.el-button:hover,
.compare-basket__btn--clear.el-button:focus-visible {
  border-color: rgba(232, 200, 130, 0.65) !important;
  background: linear-gradient(145deg, rgba(255, 230, 190, 0.14), rgba(255, 255, 255, 0.06)) !important;
  color: #fffdf6 !important;
}

.compare-basket__btn--go.el-button {
  border: none !important;
  color: #1a1410 !important;
  background: linear-gradient(125deg, #8a6230, #c49a3c 42%, #e8c878) !important;
  box-shadow: 0 8px 22px rgba(120, 78, 28, 0.38), inset 0 1px 0 rgba(255, 250, 235, 0.42);
}

.compare-basket__btn--go.el-button:hover:not(:disabled),
.compare-basket__btn--go.el-button:focus-visible:not(:disabled) {
  background: linear-gradient(125deg, #9a7038, #d4a84b 45%, #f0d090) !important;
  box-shadow: 0 10px 26px rgba(130, 86, 32, 0.45), inset 0 1px 0 rgba(255, 252, 240, 0.5);
}

.compare-basket__btn--go.el-button:disabled {
  opacity: 0.42;
  filter: grayscale(0.2);
  box-shadow: none;
}

@media (prefers-reduced-motion: reduce) {
  .compare-basket__chip--flash {
    animation: none;
    outline: 2px solid rgba(255, 200, 120, 0.55);
    outline-offset: 2px;
  }
}
</style>
