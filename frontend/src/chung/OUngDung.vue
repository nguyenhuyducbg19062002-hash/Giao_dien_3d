<script setup>
import { computed } from 'vue'
import { cauHinh } from './cau-hinh.js'
import Icon from './Icon.vue'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'

/* Ô biểu tượng theo dáng của giao diện. ungDung.anh: biểu tượng thật của ứng dụng Windows. */
const props = defineProps({
  ungDung: { type: Object, required: true },
  giaoDien: { type: Object, default: null },
})
const g = computed(() => props.giaoDien ?? timGiaoDien(cauHinh.giaoDien.ui))
const mau = computed(() => {
  const s = props.ungDung.id
  let n = 0
  for (let i = 0; i < s.length; i++) n = (n * 31 + s.charCodeAt(i)) >>> 0
  return g.value.mau[(props.ungDung.stt ?? n) % 5]
})
</script>

<template>
  <span class="ai" :class="g.dang" :style="{ '--b': mau, '--g': g.net || undefined }">
    <img v-if="ungDung.anh" class="anh-that" alt="" draggable="false" :src="ungDung.anh" />
    <Icon v-else :ten="ungDung.hinh" />
  </span>
</template>

<style scoped>
.anh-that {
  position: relative;
  width: 64%;
  height: 64%;
  object-fit: contain;
}
</style>
