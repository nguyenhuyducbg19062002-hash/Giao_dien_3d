<script setup>
import { computed, onBeforeUnmount } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { nhanThamSo } from '@/chung/tham-so.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import CotTrai from './cot-trai/CotTrai.vue'
import ChiTiet from './chi-tiet/ChiTiet.vue'
import { kieuKeo } from './dung-keo.js'
import { moTheoMa } from './hanh-dong.js'
import { ghiNgay } from './kho-lich.js'
import CungNgay from './luoi/CungNgay.vue'
import DauTrang from './luoi/DauTrang.vue'
import LoiMoi from './luoi/LoiMoi.vue'
import LuoiGio from './luoi/LuoiGio.vue'
import BongViec from './phu/BongViec.vue'
import HoiLap from './phu/HoiLap.vue'
import ThongBaoNho from './phu/ThongBaoNho.vue'
import { cheDo, dangChon, moNgan } from './trang-thai.js'
import './kieu/mau.css'

const tong = computed(() => timGiaoDien(cauHinh.giaoDien.ui).lich ?? 'troi')
nhanThamSo('lich', (v) => v.mo && moTheoMa(v.mo))

/* Đóng hay rời cửa sổ thì lưu ngay chữ đang gõ. */
window.addEventListener('blur', ghiNgay)
window.addEventListener('pagehide', ghiNgay)
onBeforeUnmount(() => {
  window.removeEventListener('blur', ghiNgay)
  window.removeEventListener('pagehide', ghiNgay)
})
</script>

<template>
  <div class="trang-lich" :data-tong="tong" :class="kieuKeo && 'keo keo-' + kieuKeo">
    <div v-if="moNgan" class="man" @click="moNgan = false" />
    <CotTrai class="trai" :class="{ mo: moNgan }" />
    <main class="giua">
      <DauTrang />
      <CungNgay v-if="cheDo === 'ngay'" />
      <LoiMoi />
      <LuoiGio />
    </main>
    <ChiTiet class="phai" :class="{ co: dangChon }" />
    <BongViec />
    <HoiLap />
    <ThongBaoNho />
  </div>
</template>

<style scoped>
.trang-lich {
  position: relative;
  height: 100%;
  overflow: hidden;
  display: grid;
  grid-template-columns: 232px minmax(0, 1fr) 318px;
  grid-template-rows: minmax(0, 1fr);
  gap: 16px;
  padding: 16px;
  background: var(--bg);
  color: var(--ink);
  font-weight: 500;
}
.giua {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
}
.keo.keo-doi,
.keo.keo-viec,
.keo.keo-doi :deep(*),
.keo.keo-viec :deep(*) {
  cursor: grabbing !important;
}
.keo.keo-moi :deep(*),
.keo.keo-dau :deep(*),
.keo.keo-cuoi :deep(*) {
  cursor: ns-resize !important;
}
@media (max-width: 1240px) {
  .trang-lich {
    grid-template-columns: 200px minmax(0, 1fr) 286px;
    gap: 10px;
  }
}
@media (max-width: 940px) {
  .trang-lich {
    grid-template-columns: minmax(0, 1fr) 286px;
  }
  .man {
    position: absolute;
    inset: 0;
    z-index: 20;
    background: #17183b66;
  }
  .trai {
    position: absolute;
    inset: 0 auto 0 0;
    z-index: 21;
    width: 264px;
    padding: 18px;
    background: var(--dac);
    visibility: hidden;
    translate: -100%;
    transition:
      translate 0.2s var(--ease),
      visibility 0.2s;
  }
  .trai.mo {
    visibility: visible;
    translate: 0;
  }
  /* Kéo việc từ ngăn này thì ngăn phải nhường chỗ cho lưới. */
  .keo-viec .trai,
  .keo-viec .man {
    visibility: hidden;
    transition: none;
  }
}
@media (max-width: 640px) {
  .trang-lich {
    grid-template-columns: minmax(0, 1fr);
    padding: 10px;
  }
  .phai {
    position: absolute;
    inset: auto 0 0;
    z-index: 15;
    max-height: 58%;
    border-radius: 28px 28px 0 0;
    background: var(--dac);
    box-shadow: 0 -12px 40px #1f174840;
    visibility: hidden;
    translate: 0 100%;
    transition:
      translate 0.2s var(--ease),
      visibility 0.2s;
  }
  /* Hiện ngay, không chuyển dần visibility: ô tên còn ẩn thì không nhận con trỏ. */
  .phai.co {
    visibility: visible;
    transition: translate 0.2s var(--ease);
    translate: 0;
  }
}
@media (prefers-reduced-motion: reduce) {
  .trai,
  .phai {
    transition: none !important;
  }
}
</style>
