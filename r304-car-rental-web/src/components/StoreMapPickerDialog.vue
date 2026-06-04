<template>
  <el-dialog
    v-model="visibleProxy"
    width="640px"
    title="地图选点"
    class="store-map-picker-dialog"
    destroy-on-close
    append-to-body
    align-center
    @opened="onOpened"
    @closed="onClosed"
  >
    <div class="store-map-picker__toolbar">
      <el-input
        v-model="searchKeyword"
        clearable
        placeholder="输入地名、道路或门牌搜索（回车或点搜索）"
        @input="onSearchInput"
        @keyup.enter="runPlaceSearch"
      />
      <el-button type="primary" :loading="searchBusy" @click="runPlaceSearch">搜索</el-button>
    </div>
    <div v-if="suggestions.length" class="store-map-picker__suggestions">
      <button
        v-for="item in suggestions"
        :key="item.id"
        type="button"
        class="store-map-picker__suggestion"
        @click="selectSuggestion(item)"
      >
        <span class="store-map-picker__suggestion-name">{{ item.name }}</span>
        <span class="store-map-picker__suggestion-meta">{{ item.district || item.address || '地图候选点' }}</span>
      </button>
    </div>
    <div v-if="hasSearchAttempt" class="store-map-picker__results">
      <p class="store-map-picker__results-title">搜索结果（点击定位）</p>
      <template v-if="searchResults.length">
        <button
          v-for="item in searchResults"
          :key="item.id"
          type="button"
          class="store-map-picker__result"
          @click="selectSuggestion(item)"
        >
          <span class="store-map-picker__result-name">{{ item.name }}</span>
          <span class="store-map-picker__result-meta">{{ item.district || item.address || '地图候选点' }}</span>
        </button>
      </template>
      <template v-else-if="currentLocationCandidate">
        <button
          type="button"
          class="store-map-picker__result store-map-picker__result--fallback"
          @click="selectSuggestion(currentLocationCandidate)"
        >
          <span class="store-map-picker__result-name">{{ currentLocationCandidate.name }}</span>
          <span class="store-map-picker__result-meta">{{ currentLocationCandidate.district }}</span>
        </button>
      </template>
      <p v-else class="store-map-picker__results-empty">暂无候选，请换关键词或点击地图选点</p>
    </div>
    <div v-if="searchError" class="store-map-picker__search-msg">{{ searchError }}</div>
    <div id="admin-store-map-picker" class="store-map-picker__map"></div>
    <p v-if="resolvedAddressPreview" class="store-map-picker__resolved">
      已识别地址：{{ resolvedAddressPreview }}
    </p>
    <p v-if="resolvedAddressFullPreview" class="store-map-picker__resolved-sub">
      完整地址：{{ resolvedAddressFullPreview }}
    </p>
    <p class="store-map-picker__tip">
      点击地图或拖动标记调整位置；确认时将根据高德<strong>省 / 市 / 区</strong>自动填写「城市」栏，并把不含行政区划前缀的<strong>详细地址</strong>与经纬度写回表单（仍可手改）。
    </p>
    <template #footer>
      <el-button class="store-map-picker__footer-btn store-map-picker__footer-btn--ghost" @click="visibleProxy = false">取消</el-button>
      <el-button
        class="store-map-picker__footer-btn store-map-picker__footer-btn--primary"
        type="primary"
        :loading="confirmBusy"
        :disabled="!canUsePickedLocation"
        @click="confirmPick"
      >
        使用此位置
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: Boolean, required: true },
  /** 与门店表单一致，可为数字或字符串 */
  lng: { type: [String, Number], default: '' },
  lat: { type: [String, Number], default: '' },
  address: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'pick'])

const amapKey = import.meta.env.VITE_AMAP_JS_KEY || ''
const DEFAULT_ADDRESS = '江苏省淮安市盱眙县'
const DEFAULT_CENTER = [118.544322, 33.00439]

const visibleProxy = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

const searchKeyword = ref('')
const searchBusy = ref(false)
const searchError = ref('')
const confirmBusy = ref(false)
const suggestions = ref([])
const searchResults = ref([])
const hasSearchAttempt = ref(false)

const lngNum = ref(null)
const latNum = ref(null)
const addressText = ref('')
const resolvedAddressPreview = ref('')
const resolvedAddressFullPreview = ref('')

let map = null
let marker = null
let geocoder = null
let placeSearch = null
let autoComplete = null
const geocodeCache = new Map()
let suggestionTimer = null

const pickedValid = computed(
  () => lngNum.value != null && latNum.value != null && Number.isFinite(lngNum.value) && Number.isFinite(latNum.value)
)
const canUsePickedLocation = computed(() => {
  if (!pickedValid.value) return false
  const text = String(resolvedAddressPreview.value || '').trim()
  return text !== '' && text !== '未找到位置'
})

const displayLng = computed(() => (pickedValid.value ? lngNum.value.toFixed(6) : '—'))
const displayLat = computed(() => (pickedValid.value ? latNum.value.toFixed(6) : '—'))
const currentLocationCandidate = computed(() => {
  if (!pickedValid.value) return null
  const name = (resolvedAddressPreview.value || '当前位置').trim()
  const district = (resolvedAddressFullPreview.value || '').trim() || `坐标 ${displayLng.value}, ${displayLat.value}`
  return {
    id: `current-${displayLng.value}-${displayLat.value}`,
    name,
    district,
    address: '',
    location: { lng: lngNum.value, lat: latNum.value }
  }
})

function parseCoord(v) {
  if (v == null) return null
  const raw = String(v).trim()
  if (!raw) return null
  const n = Number(raw)
  return Number.isFinite(n) ? n : null
}

/** 行政地址（省/市/区/县/镇/路/号）优先地址解析，避免先走 POI 慢一拍 */
function shouldPreferGeocode(keyword) {
  return /省|市|区|县|镇|乡|街道|路|号/.test(keyword)
}

/**
 * 提升搜索命中率：
 * 1) 去掉 emoji/特殊符号
 * 2) 去掉“附近”等口语后缀
 * 3) 折叠多余空白
 */
function normalizeSearchKeyword(raw) {
  const s = String(raw || '')
    .replace(/[\uD800-\uDBFF][\uDC00-\uDFFF]/g, ' ')
    .replace(/[^\u4e00-\u9fa5A-Za-z0-9\s\-·()（）]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
  if (!s) return ''
  return s.replace(/(附近|周边|这里|这儿|这边|旁边)$/g, '').trim() || s
}

/** 从详细到模糊生成候选词，逐个尝试 */
function buildSearchCandidates(raw) {
  const normalized = normalizeSearchKeyword(raw)
  if (!normalized) return []
  const cands = [normalized]
  const noAdminPrefix = normalized.replace(/^(.*?(省|市|自治区|特别行政区))/, '').trim()
  if (noAdminPrefix && noAdminPrefix !== normalized) cands.push(noAdminPrefix)
  const noDistrict = normalized.replace(/^(.*?(区|县|市))/, '').trim()
  if (noDistrict && !cands.includes(noDistrict)) cands.push(noDistrict)
  return cands.filter(Boolean)
}

/** 从关键词中提取城市/区县提示，提升跨城地址命中率 */
function extractCityHintsFromKeyword(keyword) {
  const s = String(keyword || '').trim()
  if (!s) return []
  const hints = []
  const cityMatch = s.match(/([\u4e00-\u9fa5]{2,}(?:市|自治州|地区))/)
  if (cityMatch?.[1]) hints.push(cityMatch[1])
  const districtMatch = s.match(/([\u4e00-\u9fa5]{2,}(?:区|县))/)
  if (districtMatch?.[1] && !hints.includes(districtMatch[1])) hints.push(districtMatch[1])
  return hints
}

function uniqueStrings(arr) {
  return [...new Set((arr || []).map((v) => String(v || '').trim()).filter(Boolean))]
}

function normalizeCityHintForAmap(cityHint) {
  const hint = String(cityHint || '').trim()
  if (!hint || hint === '全国') return undefined
  return hint
}

function setMapCenterByCityHint(cityHint) {
  if (!map || !window.AMap) return Promise.resolve(false)
  const hint = String(cityHint || '').trim()
  if (!hint) return Promise.resolve(false)
  return new Promise((resolve) => {
    map.setCity(hint, () => {
      const center = map.getCenter?.()
      if (!center) {
        resolve(false)
        return
      }
      const lng = typeof center.getLng === 'function' ? center.getLng() : center.lng
      const lat = typeof center.getLat === 'function' ? center.getLat() : center.lat
      if (!Number.isFinite(lng) || !Number.isFinite(lat)) {
        resolve(false)
        return
      }
      setMarkerPosition(lng, lat, true)
      resolve(true)
    })
  })
}

function buildLooseFallbackKeys(keys) {
  return uniqueStrings(
    (keys || []).flatMap((k) => {
      const v = String(k || '').trim()
      if (!v) return []
      const roadOnly = v.replace(/(\d+号.*$)/, '').trim()
      const stripped = v.replace(/^(.*?(省|市|区|县))/, '').trim()
      const tail = v.split(/[省市区县]/).filter(Boolean).pop() || ''
      return [v, roadOnly, stripped, tail]
    })
  )
}

function poiText(poi) {
  return [poi?.pname, poi?.cityname, poi?.adname, poi?.district, poi?.address, poi?.name].filter(Boolean).join('')
}

function pickBestPoi(pois, cityHints = []) {
  const list = Array.isArray(pois) ? pois : []
  if (!list.length) return null
  const hints = uniqueStrings(cityHints)
  if (!hints.length) return list[0]
  for (const hint of hints) {
    const matched = list.find((poi) => poiText(poi).includes(hint))
    if (matched) return matched
  }
  return list[0]
}

/** 高德 city 字段在部分直辖市下为空数组 */
function normalizeAmapCityField(city) {
  if (city == null) return ''
  if (Array.isArray(city)) {
    const first = city[0]
    return first != null ? String(first) : ''
  }
  return String(city)
}

/** 拼成「省 + 市 + 区」写入管理员门店表单的「城市」一栏 */
function buildCityLineFromComponent(ac) {
  if (!ac) return ''
  const province = (ac.province || '').trim()
  const city = normalizeAmapCityField(ac.city).trim()
  const district = (ac.district || '').trim()
  const parts = []
  if (province) parts.push(province)
  if (city && city !== province) parts.push(city)
  if (district) {
    const joined = parts.join('')
    if (!joined.includes(district)) parts.push(district)
  }
  return parts.join('')
}

/** 从完整地址中去掉省市区前缀，得到门牌/道路级「详细地址」 */
function stripLeadingAdminRegion(formatted, regionLine) {
  if (!formatted) return ''
  const f = formatted.trim()
  const r = (regionLine || '').trim()
  if (r && f.startsWith(r)) {
    return f.slice(r.length).replace(/^[，,\s]+/, '').trim()
  }
  return f
}

/** 逆地理结果尽量提取“街道/门牌/附近地标”作为详细地址 */
function buildDetailAddressFromRegeocode(regeocode) {
  if (!regeocode) return ''
  const ac = regeocode.addressComponent || {}
  const sn = ac.streetNumber || {}
  const parts = []
  const township = String(ac.township || '').trim()
  const street = String(sn.street || '').trim()
  const number = String(sn.number || '').trim()
  if (township) parts.push(township)
  if (street) {
    parts.push(number ? `${street}${number}` : street)
  }
  const primary = parts.join('')
  if (primary) return primary

  const firstPoi = Array.isArray(regeocode.pois) ? regeocode.pois[0] : null
  const poiName = String(firstPoi?.name || '').trim()
  if (poiName) return poiName

  const firstRoad = Array.isArray(regeocode.roads) ? regeocode.roads[0] : null
  const roadName = String(firstRoad?.name || '').trim()
  if (roadName) return roadName

  const firstCross = Array.isArray(regeocode.roadinters) ? regeocode.roadinters[0] : null
  const crossA = String(firstCross?.first_name || '').trim()
  const crossB = String(firstCross?.second_name || '').trim()
  if (crossA && crossB) return `${crossA}与${crossB}交叉口`
  if (crossA) return crossA
  if (crossB) return crossB
  return ''
}

function applyRegeocode(regeocode) {
  if (regeocode?.formattedAddress) {
    addressText.value = regeocode.formattedAddress
  }
}

async function resolveAddressDetail({ lng, lat, regeocode, fallbackKeyword }) {
  const formatted = (regeocode?.formattedAddress || addressText.value || '').trim()
  const ac = regeocode?.addressComponent
  const cityLine = buildCityLineFromComponent(ac)
  let detail = buildDetailAddressFromRegeocode(regeocode)
  if (!detail) {
    detail = await nearbyPoiNamePromise(lng, lat)
  }
  if (!detail) {
    detail = stripLeadingAdminRegion(formatted, cityLine)
  }
  if (!detail && formatted && formatted !== cityLine) detail = formatted
  if (!detail && cityLine) detail = cityLine
  if (!detail) detail = String(fallbackKeyword || '').trim()
  if (!detail) detail = '已选地图点位'
  const full = formatted || cityLine || detail
  return {
    detail,
    formatted: full,
    cityLine,
    preview: detail,
    previewFull: full
  }
}

async function updateResolvedPreviewByCoord(lng, lat, fallbackKeyword = '') {
  const rg = await regeocodePromise(lng, lat)
  if (!rg) {
    const nearby = await nearbyPoiNamePromise(lng, lat)
    const fallbackText = nearby || String(fallbackKeyword || '').trim() || '未找到位置'
    resolvedAddressPreview.value = fallbackText
    resolvedAddressFullPreview.value = ''
    searchKeyword.value = fallbackText
    searchError.value = ''
    return null
  }
  applyRegeocode(rg)
  const resolved = await resolveAddressDetail({
    lng,
    lat,
    regeocode: rg,
    fallbackKeyword
  })
  resolvedAddressPreview.value = resolved.preview || resolved.detail || resolved.formatted
  resolvedAddressFullPreview.value = resolved.previewFull || resolved.formatted || ''
  // 地图点选/拖拽后，输入框同步显示当前位置地址
  searchKeyword.value = resolved.previewFull || resolved.preview || resolved.detail || fallbackKeyword || searchKeyword.value
  searchError.value = ''
  return resolved
}

function toLngLat(loc) {
  if (!loc) return null
  const lng = typeof loc.getLng === 'function' ? loc.getLng() : loc.lng
  const lat = typeof loc.getLat === 'function' ? loc.getLat() : loc.lat
  if (!Number.isFinite(lng) || !Number.isFinite(lat)) return null
  return { lng, lat }
}

function toCandidateRow(item, idx) {
  return {
    id: `${String(item?.id || item?.name || 'row')}-${idx}`,
    name: String(item?.name || '').trim(),
    district: String(item?.district || item?.adname || '').trim(),
    address: String(item?.address || item?.pname || '').trim(),
    location: toLngLat(item?.location)
  }
}

function dedupeCandidates(rows) {
  const map = new Map()
  for (const row of rows || []) {
    const key = `${row.name}::${row.district}::${row.address}`
    if (!map.has(key)) map.set(key, row)
  }
  return Array.from(map.values())
}

function rowText(row) {
  return [row?.district, row?.address, row?.name].filter(Boolean).join('')
}

function sortCandidatesByCityHint(rows, cityHint) {
  const hint = String(cityHint || '').trim()
  if (!hint) return rows
  const matched = []
  const others = []
  for (const row of rows || []) {
    if (rowText(row).includes(hint)) matched.push(row)
    else others.push(row)
  }
  return [...matched, ...others]
}

function splitCityAndKeyword(rawKeyword) {
  const raw = normalizeSearchKeyword(rawKeyword)
  const hints = extractCityHintsFromKeyword(raw)
  const cityHint = hints[0] || ''
  if (!cityHint) return { cityHint: '', poiKeyword: raw }
  const poiKeyword = raw.replace(cityHint, '').trim() || raw
  return { cityHint, poiKeyword }
}

function regeocodePromise(lng, lat) {
  if (!geocoder) {
    console.error('[地图调试] geocoder 未初始化')
    return Promise.resolve(null)
  }
  return new Promise((resolve) => {
    console.log('[地图调试] 调用 getAddress:', lng, lat)
    geocoder.getAddress([lng, lat], (status, result) => {
      console.log('[地图调试] getAddress 回调 - status:', status, 'result:', result)
      if (status === 'complete' && result?.regeocode) {
        console.log('[地图调试] 成功获取地址:', result.regeocode.formattedAddress)
        resolve(result.regeocode)
      } else {
        console.warn('[地图调试] 逆地理编码失败 - status:', status, 'result:', result)
        resolve(null)
      }
    })
  })
}

/** 逆地理拿不到门牌时，用周边 POI 名称兜底 */
function nearbyPoiNamePromise(lng, lat) {
  if (!placeSearch) {
    return Promise.resolve('')
  }
  const searchNearByOnce = (keyword) =>
    new Promise((resolve) => {
      let done = false
      const finish = (value) => {
        if (done) return
        done = true
        resolve(value)
      }
      const timeoutId = setTimeout(() => finish(''), 520)
      placeSearch.searchNearBy(keyword, [lng, lat], 600, (status, result) => {
        clearTimeout(timeoutId)
        if (status !== 'complete') {
          finish('')
          return
        }
        const pois = result?.poiList?.pois || []
        const first = pois[0]
        finish(String(first?.name || '').trim())
      })
    })
  return (async () => {
    // 覆盖更多真实场景地标类型，避免只命中“路/学校”导致明明有 POI 仍显示“该位置附近”
    for (const kw of ['博物馆', '商场', '超市', '医院', '小区', '公园', '广场', '路', '街', '学校']) {
      const name = await searchNearByOnce(kw)
      if (name) return name
    }
    return ''
  })()
}

function searchSuggestions(rawKeyword) {
  const kw = normalizeSearchKeyword(rawKeyword)
  if (!kw || !autoComplete) {
    suggestions.value = []
    return Promise.resolve([])
  }
  return new Promise((resolve) => {
    autoComplete.search(kw, (status, result) => {
      if (status !== 'complete') {
        suggestions.value = []
        resolve([])
        return
      }
      const tips = Array.isArray(result?.tips) ? result.tips : []
      const rows = tips
        .filter((t) => String(t?.name || '').trim())
        .slice(0, 8)
        .map((t, idx) => toCandidateRow(t, idx))
      suggestions.value = rows
      resolve(rows)
    })
  })
}

function searchPlaceCandidates(rawKeyword) {
  const kw = normalizeSearchKeyword(rawKeyword)
  if (!kw || !placeSearch) return Promise.resolve([])
  return new Promise((resolve) => {
    placeSearch.search(kw, (status, result) => {
      if (status !== 'complete' || !result?.poiList?.pois?.length) {
        resolve([])
        return
      }
      const pois = result.poiList.pois || []
      resolve(pois.map((poi, idx) => toCandidateRow(poi, idx)).filter((item) => item.name))
    })
  })
}

function searchGeocodeCandidates(rawKeyword, cityHint = '') {
  const kw = normalizeSearchKeyword(rawKeyword)
  if (!kw || !geocoder) return Promise.resolve([])
  return new Promise((resolve) => {
    geocoder.getLocation(
      kw,
      (status, result) => {
        const geocodes = result?.geocodes || []
        if (status !== 'complete' || !geocodes.length) {
          resolve([])
          return
        }
        const rows = geocodes.slice(0, 8).map((gc, idx) => {
          const addr = String(gc.formattedAddress || '').trim()
          const district = [gc.province, gc.city, gc.district].filter(Boolean).join('')
          return {
            id: `geo-${idx}-${addr || kw}`,
            name: addr || kw,
            district,
            address: '',
            location: toLngLat(gc.location)
          }
        })
        resolve(rows)
      },
      normalizeCityHintForAmap(cityHint)
    )
  })
}

async function runAutoCompleteFallback(keyword) {
  const kw = normalizeSearchKeyword(keyword)
  if (!kw || !autoComplete) return false
  const tips = await searchSuggestions(kw)
  if (!tips.length) return false
  searchResults.value = tips
  const tipKeys = uniqueStrings(
    tips.flatMap((t) => {
      const n = String(t.name || '').trim()
      const d = String(t.district || '').trim()
      return [d && n ? `${d}${n}` : '', n]
    })
  )
  if (!tipKeys.length) return false
  return runPlaceSearchCandidates(tipKeys)
}

function onSearchInput(v) {
  const val = String(v || '')
  if (suggestionTimer) clearTimeout(suggestionTimer)
  if (!val.trim()) {
    suggestions.value = []
    searchResults.value = []
    hasSearchAttempt.value = false
    return
  }
  suggestionTimer = setTimeout(() => {
    void (async () => {
      const [tips, pois] = await Promise.all([searchSuggestions(val), searchPlaceCandidates(val)])
      suggestions.value = dedupeCandidates([...(tips || []), ...(pois || [])]).slice(0, 8)
    })()
  }, 180)
}

function selectSuggestion(item) {
  const name = String(item?.name || '').trim()
  const district = String(item?.district || '').trim()
  if (!name) return
  searchKeyword.value = district ? `${district}${name}` : name
  suggestions.value = []
  if (item?.location) {
    setMarkerPosition(item.location.lng, item.location.lat, true)
    addressText.value = [item.district, item.address, item.name].filter(Boolean).join('') || searchKeyword.value
    void updateResolvedPreviewByCoord(item.location.lng, item.location.lat, searchKeyword.value)
    searchError.value = ''
    return
  }
  void runGeocodeFallback([searchKeyword.value, name], true)
}

function loadAmapBase() {
  return new Promise((resolve, reject) => {
    if (window.AMap) {
      console.log('[地图调试] AMap 已从全局加载')
      resolve()
      return
    }
    if (!amapKey) {
      reject(new Error('no-key'))
      return
    }
    // 如果全局没有，再尝试动态加载
    console.log('[地图调试] AMap 未全局加载，尝试动态加载...')
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${amapKey}`
    script.async = true
    script.onload = () => {
      console.log('[地图调试] AMap 动态加载成功')
      resolve()
    }
    script.onerror = () => {
      console.error('[地图调试] AMap 动态加载失败')
      reject(new Error('load-fail'))
    }
    document.head.appendChild(script)
  })
}

function ensureAmapPlugins() {
  return new Promise((resolve, reject) => {
    if (!window.AMap) {
      reject(new Error('no-amap'))
      return
    }
    window.AMap.plugin(['AMap.Geocoder', 'AMap.PlaceSearch', 'AMap.AutoComplete'], () => {
      try {
        geocoder = new window.AMap.Geocoder({
          extensions: 'all',
          radius: 1000
        })
        placeSearch = new window.AMap.PlaceSearch({
          pageSize: 8,
          city: '全国',
          citylimit: false
        })
        autoComplete = new window.AMap.AutoComplete({
          city: '全国',
          citylimit: false
        })
        resolve()
      } catch (e) {
        reject(e)
      }
    })
  })
}

function setMarkerPosition(lng, lat, moveMap) {
  lngNum.value = lng
  latNum.value = lat
  searchError.value = ''
  const pos = [lng, lat]
  if (marker) {
    marker.setPosition(pos)
  }
  if (map && moveMap) {
    map.setCenter(pos)
    map.setZoom(16)
  }
  reverseGeocode(lng, lat)
}

async function reverseGeocode(lng, lat) {
  if (!geocoder) return
  await updateResolvedPreviewByCoord(lng, lat, searchKeyword.value)
}

function destroyMap() {
  if (map) {
    map.destroy()
    map = null
  }
  marker = null
}

async function onOpened() {
  searchError.value = ''
  if (!amapKey) {
    ElMessage.warning('未配置 VITE_AMAP_JS_KEY，无法使用地图选点')
    visibleProxy.value = false
    return
  }
  const lng0 = parseCoord(props.lng)
  const lat0 = parseCoord(props.lat)
  const center = lng0 != null && lat0 != null ? [lng0, lat0] : DEFAULT_CENTER
  searchKeyword.value = (props.address || '').trim()
  suggestions.value = []

  try {
    await loadAmapBase()
    await ensureAmapPlugins()
  } catch {
    ElMessage.error('高德地图加载失败，请检查网络与 Key 配置')
    visibleProxy.value = false
    return
  }

  destroyMap()
  await new Promise((r) => requestAnimationFrame(r))

  map = new window.AMap.Map('admin-store-map-picker', {
    zoom: lng0 != null && lat0 != null ? 16 : 11,
    center,
    viewMode: '2D'
  })

  marker = new window.AMap.Marker({
    position: center,
    draggable: true,
    cursor: 'move'
  })
  map.add(marker)
  setMarkerPosition(center[0], center[1], false)

  map.on('click', (e) => {
    const { lng, lat } = e.lnglat
    setMarkerPosition(lng, lat, false)
  })

  marker.on('dragend', () => {
    const p = marker.getPosition()
    if (p) {
      lngNum.value = p.getLng()
      latNum.value = p.getLat()
      reverseGeocode(lngNum.value, latNum.value)
    }
  })

  setTimeout(() => map && map.resize(), 200)
}

function onClosed() {
  destroyMap()
  searchKeyword.value = ''
  searchError.value = ''
  suggestions.value = []
  searchResults.value = []
  hasSearchAttempt.value = false
  lngNum.value = null
  latNum.value = null
  addressText.value = ''
  resolvedAddressPreview.value = ''
  resolvedAddressFullPreview.value = ''
  if (suggestionTimer) {
    clearTimeout(suggestionTimer)
    suggestionTimer = null
  }
}

function runPlaceSearch() {
  const candidates = buildSearchCandidates(searchKeyword.value)
  const kw = candidates[0] || ''
  if (!kw) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  searchKeyword.value = kw
  hasSearchAttempt.value = true
  searchBusy.value = true
  searchError.value = ''
  void (async () => {
    const { cityHint, poiKeyword } = splitCityAndKeyword(kw)
    if (cityHint) {
      await setMapCenterByCityHint(cityHint)
    }
    const queries = uniqueStrings([kw, poiKeyword, cityHint && poiKeyword ? `${cityHint}${poiKeyword}` : ''])
    const rowsAll = []
    for (const q of queries) {
      const [tips, pois, geos] = await Promise.all([
        searchSuggestions(q),
        searchPlaceCandidates(q),
        searchGeocodeCandidates(q, cityHint)
      ])
      rowsAll.push(...(tips || []), ...(pois || []), ...(geos || []))
    }
    const rows = sortCandidatesByCityHint(dedupeCandidates(rowsAll), cityHint).slice(0, 12)
    searchBusy.value = false
    suggestions.value = rows.slice(0, 8)
    searchResults.value = rows
    if (rows.length > 0) {
      searchError.value = ''
      ElMessage.info('请选择一个候选地址进行定位')
      return
    }
    // 兜底：没有候选时再尝试自动定位，保证不至于无反馈
    if (shouldPreferGeocode(kw)) {
      void runGeocodeFallback(candidates, true)
      return
    }
    const hitByTips = await runAutoCompleteFallback(kw)
    if (hitByTips) {
      searchError.value = ''
      return
    }
    void runGeocodeFallback(candidates, true)
  })()
}

function runPlaceSearchCandidates(candidates) {
  if (!placeSearch || !map || !marker) return Promise.resolve(false)
  const keys = uniqueStrings(candidates)
  if (!keys.length) return Promise.resolve(false)
  const searchOne = (kw) =>
    new Promise((resolve) => {
      placeSearch.search(kw, (status, result) => {
        if (status !== 'complete' || !result?.poiList?.pois?.length) {
          resolve(false)
          return
        }
        const pois = result.poiList.pois || []
        searchResults.value = pois.map((poi, idx) => toCandidateRow(poi, idx)).filter((item) => item.name).slice(0, 8)
        const cityHints = extractCityHintsFromKeyword(kw)
        const poi = pickBestPoi(pois, cityHints) || result.poiList.pois[0]
        const loc = poi.location
        const lng = typeof loc.getLng === 'function' ? loc.getLng() : loc.lng
        const lat = typeof loc.getLat === 'function' ? loc.getLat() : loc.lat
        setMarkerPosition(lng, lat, true)
        if (poi.address && poi.name) {
          addressText.value = `${poi.address}${poi.name}`.replace(/\s/g, '')
        } else if (poi.name) {
          addressText.value = poi.name
        }
        resolve(true)
      })
    })
  return (async () => {
    for (const kw of keys) {
      const ok = await searchOne(kw)
      if (ok) return true
    }
    return false
  })()
}

/** PlaceSearch 偏 POI 检索；完整地址匹配不到时退回地址解析。 */
function runGeocodeFallback(keywordOrCandidates, allowPlaceSearchRetry = false) {
  const keys = uniqueStrings(Array.isArray(keywordOrCandidates) ? keywordOrCandidates : buildSearchCandidates(keywordOrCandidates))
  if (!keys.length) return
  if (!geocoder) {
    searchError.value = '未找到匹配地点，请换关键词或直接在地图上点击'
    return
  }
  searchBusy.value = true
  const geocodeWithCity = (queryKey, cityHint, timeoutMs = 3600) =>
    new Promise((resolve) => {
      let done = false
      const finish = (value) => {
        if (done) return
        done = true
        resolve(value)
      }
      const timeoutId = setTimeout(() => finish(null), timeoutMs)
      geocoder.getLocation(
        queryKey,
        (status, result) => {
          clearTimeout(timeoutId)
          const geocodes = result?.geocodes || []
          if (status !== 'complete' || !geocodes.length) {
            finish(null)
            return
          }
          const gc = geocodes[0]
          const loc = gc.location
          if (!loc) {
            finish(null)
            return
          }
          finish({
            lng: typeof loc.getLng === 'function' ? loc.getLng() : loc.lng,
            lat: typeof loc.getLat === 'function' ? loc.getLat() : loc.lat,
            formattedAddress: gc.formattedAddress || ''
          })
        },
        normalizeCityHintForAmap(cityHint)
      )
    })
  const onSuccess = (payload) => {
    searchBusy.value = false
    for (const k of keys) {
      geocodeCache.set(k, payload)
    }
    setMarkerPosition(payload.lng, payload.lat, true)
    if (payload.formattedAddress) {
      addressText.value = payload.formattedAddress
    }
    searchError.value = ''
  }
  const onFail = () => {
    searchBusy.value = false
    searchError.value = '未找到候选地点：请补充城市（如“南京三江学院”）或在地图上点选后微调'
  }

  ;(async () => {
    for (const key of keys) {
      const hit = geocodeCache.get(key)
      if (hit) {
        onSuccess(hit)
        return
      }
      const cityHints = uniqueStrings([
        ...extractCityHintsFromKeyword(key),
        '',
        '全国'
      ])
      for (const hint of cityHints) {
        const oneHit = await geocodeWithCity(key, hint, hint === '全国' ? 4200 : 3600)
        if (oneHit) {
          onSuccess(oneHit)
          return
        }
      }
    }
    if (allowPlaceSearchRetry) {
      const shorterKeys = uniqueStrings(
        buildLooseFallbackKeys(keys).flatMap((v) => {
          const byRoad = String(v || '').match(/([\u4e00-\u9fa5A-Za-z0-9]+(?:路|街|大道|广场|公园|大厦|国际))/g) || []
          return [v, ...byRoad]
        })
      )
      const hitByPoi = await runPlaceSearchCandidates(shorterKeys)
      if (hitByPoi) {
        searchBusy.value = false
        searchError.value = ''
        return
      }
    }
    // 最后兜底：至少定位到城市/区县中心，避免“完全无响应”
    const hintFallback = uniqueStrings(keys.flatMap((k) => extractCityHintsFromKeyword(k)))
    for (const hint of hintFallback) {
      const centerHit = await geocodeWithCity(hint, hint, 2600)
      if (centerHit) {
        onSuccess(centerHit)
        searchError.value = '未精确匹配门牌，已定位到区域中心，可在地图上微调'
        return
      }
    }
    // 最后兜底：按输入中的城市/区县强制把地图跳过去，至少先到“附近”
    for (const hint of hintFallback) {
      const moved = await setMapCenterByCityHint(hint)
      if (moved) {
        searchBusy.value = false
        searchError.value = `未精确命中，已跳转到${hint}，请在地图上微调`
        return
      }
    }
    onFail()
  })()
}

async function confirmPick() {
  if (!canUsePickedLocation.value) {
    ElMessage.warning('未找到位置，无法使用该位置，请重新选点或搜索')
    return
  }
  confirmBusy.value = true
  try {
    const lng = lngNum.value
    const lat = latNum.value
    const rg = await regeocodePromise(lng, lat)
    applyRegeocode(rg)

    const resolved = await resolveAddressDetail({
      lng,
      lat,
      regeocode: rg,
      fallbackKeyword: searchKeyword.value
    })
    const detail = resolved.detail
    const formatted = resolved.formatted
    const cityLine = resolved.cityLine
    resolvedAddressPreview.value = resolved.preview || detail
    resolvedAddressFullPreview.value = resolved.previewFull || formatted

    emit('pick', {
      lng,
      lat,
      address: detail,
      fullAddress: formatted || cityLine || undefined,
      city: cityLine || undefined
    })
    visibleProxy.value = false
  } finally {
    confirmBusy.value = false
  }
}
</script>
