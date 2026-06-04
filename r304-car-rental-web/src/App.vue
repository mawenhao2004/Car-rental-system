<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { fetchSystemStatus } from './services/notice'
import { applySiteFavicon } from './utils/siteFavicon'

onMounted(async () => {
  try {
    const { data } = await fetchSystemStatus()
    applySiteFavicon(data?.data?.faviconUrl)
  } catch {
    /* 使用 index.html 默认占位 */
  }
})
</script>
