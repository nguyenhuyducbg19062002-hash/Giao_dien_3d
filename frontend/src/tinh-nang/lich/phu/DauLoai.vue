<script setup>
import Icon from '@/chung/Icon.vue'
import { loaiCua, mauLoai } from '../loai.js'

defineProps({ loai: { type: String, required: true } })
</script>

<template>
  <span class="dau" :style="{ '--c': mauLoai(loai) }"><Icon :ten="loaiCua(loai).hinh" /></span>
</template>

<style scoped>
.dau {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--c);
  color: var(--base);
  display: grid;
  place-items: center;
  flex: none;
}
</style>
