import { ref } from 'vue'
import { fetchSystemStatus } from '../services/notice'
import { resolveMediaUrl } from '../utils/mediaUrl.js'

const siteBrandLogoUrl = ref('')

export function useSiteBrand() {
  async function loadSiteBrand() {
    try {
      const { data } = await fetchSystemStatus()
      siteBrandLogoUrl.value = resolveMediaUrl(data?.data?.brandLogoUrl || '')
    } catch {
      siteBrandLogoUrl.value = ''
    }
  }

  return {
    siteBrandLogoUrl,
    loadSiteBrand
  }
}
