<script setup>
import { computed, ref } from 'vue'
import { nghe } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import HinhNen from '@/tinh-nang/hinh-nen/HinhNen.vue'

const cheKin = ref(false)
nghe('che-kin', (v) => (cheKin.value = v))
const nen = computed(() => timGiaoDien(cauHinh.giaoDien.nen))
</script>

<template>
  <main @contextmenu.prevent>
    <HinhNen :giao-dien="nen" :nghi="cheKin && cauHinh.boCuc.game" />
    <slot />
  </main>
</template>

<style scoped>
main {
  position: fixed;
  inset: 0;
}
</style>
