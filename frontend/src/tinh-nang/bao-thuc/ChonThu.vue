<script setup>
import { cungNgay, NGAY_TRONG_TUAN, NHOM_NGAY, TEN_NGAN } from './du-lieu.js'

const ngay = defineModel({ type: Array, required: true })
const doi = (i) =>
  (ngay.value = ngay.value.includes(i) ? ngay.value.filter((x) => x !== i) : [...ngay.value, i])
</script>

<template>
  <div class="r2">
    <span>Lặp lại</span>
    <div class="hai">
      <div class="chips">
        <button
          v-for="i in NGAY_TRONG_TUAN"
          :key="i"
          type="button"
          :class="{ on: ngay.includes(i) }"
          :aria-pressed="ngay.includes(i)"
          @click="doi(i)"
        >
          {{ TEN_NGAN[i] }}
        </button>
      </div>
      <div class="chips">
        <button
          v-for="n in NHOM_NGAY"
          :key="n.ten"
          type="button"
          :class="{ on: cungNgay(n.ngay, ngay) }"
          @click="ngay = [...n.ngay]"
        >
          {{ n.ten }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.r2 {
  align-items: flex-start;
}
.r2 > span {
  padding-top: 6px;
}
.hai {
  min-width: 0;
  display: grid;
  gap: 8px;
}
</style>
