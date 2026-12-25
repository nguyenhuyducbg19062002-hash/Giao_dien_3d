<script setup>
import { computed } from 'vue'
import { keo } from '../dung-keo.js'
import DauLoai from './DauLoai.vue'

/* Bóng của việc chưa xếp giờ khi con trỏ còn ở ngoài lưới. */
const viec = computed(() => (keo.value?.kieu === 'viec' && !keo.value.ngay ? keo.value.viec : null))
</script>

<template>
  <div v-if="viec" class="bong" :style="{ left: keo.x + 'px', top: keo.y + 'px' }">
    <DauLoai :loai="viec.loai" />{{ viec.ten }}
  </div>
</template>

<style scoped>
.bong {
  position: fixed;
  z-index: 40;
  translate: -20px -50%;
  display: flex;
  align-items: center;
  gap: 10px;
  max-width: 240px;
  padding: 7px 16px 7px 8px;
  border-radius: 20px;
  background: var(--dac);
  font-weight: 700;
  pointer-events: none;
  box-shadow: 0 10px 26px #1f174840;
}
</style>
