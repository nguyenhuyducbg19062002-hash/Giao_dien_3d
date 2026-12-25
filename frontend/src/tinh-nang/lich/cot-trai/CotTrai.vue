<script setup>
import { computed } from 'vue'
import { ngayXem, toiNgay } from '../trang-thai.js'
import { dsLich } from '../kho-lich.js'
import ChuaXep from './ChuaXep.vue'
import LichThang from './LichThang.vue'
import LocLoai from './LocLoai.vue'

const coLich = computed(() => dsLich.value.length > 0)
</script>

<template>
  <aside class="cot-trai" aria-label="Lịch tháng và bộ lọc">
    <LichThang :ngay="ngayXem" lon @chon="toiNgay" />
    <LocLoai v-if="coLich" />
    <ChuaXep />
  </aside>
</template>

<style scoped>
.cot-trai {
  padding: 8px 6px 8px 10px;
  overflow: auto;
  scrollbar-width: none;
}
.cot-trai :deep(h2) {
  font-size: 15px;
  font-weight: 800;
  margin: 20px 0 9px;
}
@media (max-width: 1240px) {
  .cot-trai {
    padding-inline: 4px;
  }
}
</style>
