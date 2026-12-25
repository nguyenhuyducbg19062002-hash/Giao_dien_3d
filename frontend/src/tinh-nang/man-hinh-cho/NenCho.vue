<script setup>
import { computed } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import HinhNen from '@/tinh-nang/hinh-nen/HinhNen.vue'
import { thoatKhiDungMay } from './thoat-cho.js'

const nen = computed(() => timGiaoDien(cauHinh.giaoDien.cho))
thoatKhiDungMay()
</script>

<template>
  <main @contextmenu.prevent>
    <HinhNen class="hinh" :giao-dien="nen" />
    <slot />
  </main>
</template>

<style scoped>
main {
  position: fixed;
  inset: 0;
  overflow: hidden;
}
/* gói web chạy trong khung riêng, để nó nhận chuột thì trang này không biết mà thoát */
.hinh {
  pointer-events: none;
}
</style>
