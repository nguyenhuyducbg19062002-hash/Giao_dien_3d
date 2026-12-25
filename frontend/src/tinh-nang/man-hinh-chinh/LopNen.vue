<script setup>
import { computed, ref } from 'vue'
import { doc, nghe } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import HinhNen from '@/tinh-nang/hinh-nen/HinhNen.vue'

const cheKin = ref(false)
nghe('che-kin', (v) => (cheKin.value = v))
const dungPin = ref(false)
const xemPin = (m) => (dungPin.value = !!m && m.pin !== null && !m.dangSac)
nghe('trang-thai-may', xemPin)
doc('trang-thai-may').then(xemPin, () => {})

const nghi = computed(() => (cheKin.value && cauHinh.boCuc.game) || (dungPin.value && cauHinh.boCuc.pin))
const nen = computed(() => timGiaoDien(cauHinh.giaoDien.nen))
</script>

<template>
  <main @contextmenu.prevent>
    <HinhNen :giao-dien="nen" :nghi="nghi" />
    <slot />
  </main>
</template>

<style scoped>
main {
  position: fixed;
  inset: 0;
}
</style>
