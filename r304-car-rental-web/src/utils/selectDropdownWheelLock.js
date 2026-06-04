/**
 * Element Plus Select 下拉挂在 body 上时，滚轮会连带滚动背后长页面。
 * 在下拉面板内消费 wheel，避免整页滚动；鼠标移出后面板后行为恢复。
 */
export function installSelectDropdownWheelLock() {
  document.addEventListener(
    'wheel',
    (e) => {
      const panel = e.target instanceof Element ? e.target.closest('.el-select-dropdown') : null
      if (!panel) return

      const wrap =
        panel.querySelector('.el-scrollbar__wrap') || panel.querySelector('.el-select-dropdown__wrap')
      e.preventDefault()
      if (!wrap) return

      const maxScroll = Math.max(0, wrap.scrollHeight - wrap.clientHeight)
      wrap.scrollTop = Math.max(0, Math.min(maxScroll, wrap.scrollTop + e.deltaY))
    },
    { passive: false, capture: true }
  )
}
