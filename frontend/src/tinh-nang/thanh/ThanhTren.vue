<script setup>
import { computed } from 'vue'
import { gui, moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { gioPhut } from '@/chung/dong-ho.js'
import Icon from '@/chung/Icon.vue'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { doiNgauNhien } from '@/tinh-nang/giao-dien/doi.js'
import TrangThaiMay from './TrangThaiMay.vue'

const bieuTuong = computed(() => timGiaoDien(cauHinh.giaoDien.ui).hinh)
const chay = computed(() => cauHinh.giaoDien.chay)
const soMoi = computed(() => cauHinh.thongBao.danhSach.filter((t) => t.moi).length)
</script>

<template>
  <header
    :class="{
      an: cauHinh.boCuc.anTren && cauHinh.boCuc.dock !== 'thanh',
      thanh: cauHinh.boCuc.dock === 'thanh',
    }"
  >
    <button class="ten" aria-label="Menu chính" @click="moCuaSo('menu')">
      <Icon :ten="bieuTuong" /><span>Nhịp Ngày</span>
    </button>
    <button
      :aria-label="chay ? 'Dừng hình động' : 'Chạy hình động'"
      @click="dat('giaoDien', { chay: !chay })"
    >
      <Icon :ten="chay ? 'pause' : 'play'" />
    </button>
    <button @click="doiNgauNhien"><Icon ten="shuffle" /><span>Đổi giao diện</span></button>
    <button @click="gui('man-hinh-cho')"><Icon ten="lock" /><span>Màn hình chờ</span></button>
    <button aria-label="Chia màn hình" @click="moCuaSo('chia')"><Icon ten="columns-2" /></button>
    <button
      class="chuong"
      :aria-label="soMoi ? `Thông báo, ${soMoi} mới` : 'Thông báo'"
      @click="moCuaSo('bang-thong-bao')"
    >
      <Icon :ten="cauHinh.thongBao.imLang ? 'bell-off' : 'bell'" /><b v-if="soMoi">{{ soMoi }}</b>
    </button>
    <button @click="moCuaSo('kho')"><Icon ten="search" /><span>Tìm ứng dụng</span></button>
    <button aria-label="Nút nhanh và ứng dụng chạy ngầm" @click="moCuaSo('khay')"><TrangThaiMay /></button>
    <b class="gio">{{ gioPhut }}</b>
  </header>
</template>

<style scoped>
header {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 14px;
  color: var(--ink);
  font-weight: 700;
  background: color-mix(in srgb, var(--dac) 78%, #0000);
  transition: translate 0.28s var(--ease);
}
.ten {
  margin-right: auto;
  margin-left: -9px;
}
button {
  display: flex;
  gap: 6px;
  align-items: center;
  height: 26px;
  padding: 0 9px;
  border-radius: 9px;
}
button:hover {
  background: color-mix(in srgb, var(--acc) 22%, #0000);
}
header :deep(.i) {
  width: 17px;
  height: 17px;
}
.chuong {
  position: relative;
}
.chuong b {
  position: absolute;
  left: 19px;
  top: -1px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 99px;
  background: #d8322f;
  color: #fff;
  font-size: 11px;
  line-height: 16px;
}
/* sát mép dưới: chung hàng với thanh ứng dụng, chỉ hai đầu nhận chuột */
.thanh {
  background: none;
  pointer-events: none;
}
.thanh > * {
  pointer-events: auto;
}
.thanh button:not(.ten) span:not(.may) {
  display: none;
}
.an::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -3px;
  height: 4px;
  background: #00000003;
}
.an:not(:hover, :has(:focus-visible)) {
  translate: 0 -100%;
}
</style>
