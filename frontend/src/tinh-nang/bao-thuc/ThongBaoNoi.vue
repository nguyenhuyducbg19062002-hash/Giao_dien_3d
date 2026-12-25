<script setup>
import { ref } from 'vue'
import { dongCuaSo, gui, nghe } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { nhanThamSo } from '@/chung/tham-so.js'
import { keu } from './am-thanh.js'
import TheThongBao from './TheThongBao.vue'
import { xepThe } from './the-noi.js'

const ds = ref([])
const daHien = new Set()

nhanThamSo('thong-bao', ({ ds: moi = [] }) => {
  const dau = ds.value[0]?.id
  ds.value = xepThe(ds.value, daHien, moi)
  if (ds.value[0]?.id !== dau) keu('nhe', 0.12)
})
nghe('an', () => (ds.value = []))

function bo(t) {
  ds.value = ds.value.filter((x) => x.id !== t.id)
  if (!ds.value.length) dongCuaSo('thong-bao')
}

function xong(t) {
  bo(t)
  dat('thongBao', {
    danhSach: cauHinh.thongBao.danhSach.map((x) => (x.id === t.id ? { ...x, moi: false } : x)),
  })
}

async function sau(t) {
  try {
    await gui('chuong/hoan', { id: t.id })
    bo(t)
  } catch (e) {
    t.noiDung = 'Không nhắc lại được: ' + e.message
  }
}
</script>

<template>
  <TransitionGroup tag="div" class="chong" name="the">
    <TheThongBao v-for="t in ds" :key="t.id" :the="t" @het="bo(t)" @xong="xong(t)" @sau="sau(t)" />
  </TransitionGroup>
</template>

<style scoped>
.chong {
  position: fixed;
  top: 8px;
  right: 12px;
  width: min(350px, calc(100vw - 24px));
  display: grid;
  gap: 9px;
}
@media (prefers-reduced-motion: no-preference) {
  .the-enter-active,
  .the-move {
    transition:
      opacity 0.3s var(--ease),
      translate 0.3s var(--ease),
      transform 0.3s var(--ease);
  }
  .the-enter-from {
    opacity: 0;
    translate: 40px;
  }
}
</style>
