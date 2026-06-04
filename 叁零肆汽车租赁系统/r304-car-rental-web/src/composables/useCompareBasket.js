import { computed, ref, watch } from 'vue'

const STORAGE_KEY = 'r304-compare-basket'
const basket = ref(loadInitial())

function loadInitial() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
  } catch {
    return []
  }
}

watch(
  basket,
  (value) => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(value))
  },
  { deep: true }
)

export function useCompareBasket() {
  const compareCount = computed(() => basket.value.length)

  function isSelected(vehicleId) {
    return basket.value.some((item) => item.id === vehicleId)
  }

  function toggleVehicle(vehicle) {
    if (isSelected(vehicle.id)) {
      basket.value = basket.value.filter((item) => item.id !== vehicle.id)
      return
    }
    if (basket.value.length >= 3) {
      basket.value = [...basket.value.slice(1), vehicle]
      return
    }
    basket.value = [...basket.value, vehicle]
  }

  function removeVehicle(vehicleId) {
    basket.value = basket.value.filter((item) => item.id !== vehicleId)
  }

  function clearBasket() {
    basket.value = []
  }

  return {
    basket,
    compareCount,
    isSelected,
    toggleVehicle,
    removeVehicle,
    clearBasket
  }
}
