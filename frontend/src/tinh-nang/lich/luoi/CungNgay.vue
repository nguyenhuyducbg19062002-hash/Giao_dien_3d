<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import { cho, DUONG_CUNG } from '../cung.js'
import { gio } from '../du-lieu.js'
import { loaiCua, mauLoai } from '../loai.js'
import { chonLan, cuonToi, dangChon, homNay, lichCua, ngayXem, phutNay } from '../trang-thai.js'

const ds = computed(() => lichCua(ngayXem.value))
const daQua = (l) => ngayXem.value < homNay.value || (ngayXem.value === homNay.value && l.kt <= phutNay.value)
function chon(l) {
  chonLan(l.id, ngayXem.value)
  cuonToi(l.bd)
}
</script>

<template>
  <div class="cung">
    <svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true"><path :d="DUONG_CUNG" /></svg>
    <span v-if="ngayXem === homNay" class="mat-troi" :style="cho(phutNay)" />
    <button
      v-for="l in ds"
      :key="l.id"
      class="hat"
      :class="{ qua: daQua(l), on: dangChon?.l.id === l.id }"
      :style="{ ...cho((l.bd + l.kt) / 2), '--c': mauLoai(l.loai) }"
      :title="l.ten + ', ' + gio(l.bd)"
      :aria-label="l.ten + ', ' + gio(l.bd)"
      @click="chon(l)"
    >
      <Icon :ten="loaiCua(l.loai).hinh" />
    </button>
  </div>
</template>

<style scoped>
.cung {
  position: relative;
  height: 104px;
  flex: none;
  margin: 0 24px 12px;
}
.cung > svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
}
path {
  fill: none;
  stroke: var(--ink);
  stroke-opacity: 0.28;
  stroke-width: 2.5;
  stroke-dasharray: 1 8;
  stroke-linecap: round;
  vector-effect: non-scaling-stroke;
}
.mat-troi {
  position: absolute;
  width: 40px;
  height: 40px;
  margin: -20px;
  border-radius: 50%;
  background: var(--sun);
  box-shadow:
    0 0 0 9px #ffc24a4d,
    0 0 34px 12px #ffc24a80;
  pointer-events: none;
}
.hat {
  position: absolute;
  width: 34px;
  height: 34px;
  margin: -17px;
  border-radius: 50%;
  background: var(--c);
  color: var(--base);
  display: grid;
  place-items: center;
  transition: scale 0.16s var(--ease);
}
.hat.qua {
  background: color-mix(in srgb, var(--c) 38%, var(--base));
}
.hat.on {
  box-shadow:
    0 0 0 4px var(--base),
    0 0 0 7px var(--c);
  z-index: 1;
}
.hat:hover {
  scale: 1.14;
}
.hat:active {
  scale: 0.95;
}
@media (max-height: 560px) {
  .cung {
    display: none;
  }
}
</style>
