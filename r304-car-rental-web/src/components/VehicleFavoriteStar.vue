<template>
  <button
    type="button"
    class="vehicle-card__favorite"
    :class="{ 'vehicle-card__favorite--active': active }"
    :aria-pressed="active"
    :aria-label="active ? '取消收藏' : '收藏车辆'"
    :title="active ? '取消收藏' : '收藏'"
    @click.stop="emit('click')"
  >
    <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
      <path
        d="M12 2.5l2.86 5.8 6.39.93-4.62 4.5 1.09 6.36L12 17.77l-5.72 3.02 1.09-6.36-4.62-4.5 6.39-.93L12 2.5z"
      />
    </svg>
  </button>
</template>

<script setup>
defineProps({
  active: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['click'])
</script>
