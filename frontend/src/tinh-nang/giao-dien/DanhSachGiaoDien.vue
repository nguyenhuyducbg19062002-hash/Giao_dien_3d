<script setup>
import { cauHinh } from '@/chung/cau-hinh.js'
import { thuNho } from './thu-nho.js'

defineProps({
  ds: { type: Array, required: true },
  chon: { type: String, default: null },
})
defineEmits(['chon'])
</script>

<template>
  <div class="ds" role="group" aria-label="Danh sách giao diện">
    <button
      v-for="g in ds"
      :key="g.id"
      :class="{ on: g.id === chon }"
      :aria-pressed="g.id === chon"
      @click="$emit('chon', g.id)"
    >
      <img alt="" draggable="false" loading="lazy" :src="thuNho(g)" />
      <span>{{ g.ten }}<b v-if="g.id === cauHinh.giaoDien.nen">Đang dùng</b></span>
    </button>
  </div>
</template>

<style scoped>
.ds {
  overflow: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 3px;
  scrollbar-width: thin;
}
button {
  position: relative;
  flex: none;
  height: 136px;
  border-radius: 18px;
  overflow: hidden;
  text-align: left;
}
.on {
  box-shadow: 0 0 0 3px var(--acc);
}
img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}
span {
  position: absolute;
  inset: auto 0 0;
  padding: 24px 12px 8px;
  display: flex;
  gap: 6px;
  justify-content: space-between;
  align-items: end;
  color: #fff;
  font-weight: 700;
  overflow-wrap: anywhere;
  background: linear-gradient(#0000, #14102ec9);
}
b {
  flex: none;
  padding: 1px 8px;
  border-radius: 99px;
  background: #fff;
  color: #2b2a4c;
  font-size: 12px;
}
@media (max-width: 760px) {
  .ds {
    flex-direction: row;
  }
  button {
    width: 168px;
    height: 96px;
  }
}
</style>
