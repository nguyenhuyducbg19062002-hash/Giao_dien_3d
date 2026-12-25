<script setup>
import { onMounted, onUnmounted, useTemplateRef } from 'vue'
import Icon from '@/chung/Icon.vue'
import { mo } from './trang-thai.js'

/* Trang chi tiết nằm trong khay. Escape quay lại chứ không đóng cả khay. */
defineProps({ ten: { type: String, required: true }, trang: { type: String, required: true } })
const emit = defineEmits(['ve'])
const nutVe = useTemplateRef('nut-ve')

function phim(e) {
  if (e.key !== 'Escape') return
  e.preventDefault()
  e.stopImmediatePropagation()
  emit('ve')
}
onMounted(() => {
  addEventListener('keydown', phim, true)
  nutVe.value.focus({ focusVisible: false })
})
onUnmounted(() => removeEventListener('keydown', phim, true))
</script>

<template>
  <div class="dau">
    <button ref="nut-ve" class="wb" aria-label="Quay lại" @click="emit('ve')">
      <Icon ten="arrow-left" />
    </button>
    <b>{{ ten }}</b>
  </div>
  <slot />
  <button class="sec" @click="mo('ms-settings:' + trang)">
    <Icon ten="settings" />Mở trong Cài đặt Windows
  </button>
</template>

<style scoped>
.dau {
  display: flex;
  align-items: center;
  gap: 10px;
}
.dau b {
  font-size: 16px;
}
.sec {
  align-self: flex-start;
}
.sec:hover {
  background: var(--acc);
  color: var(--at);
}
</style>
