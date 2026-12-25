<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import { themVaoGioTrong } from '../hanh-dong.js'
import { tenNgay, tenTuan } from '../lich-thang.js'
import {
  cheDo,
  cuonToi,
  doiCheDo,
  homNay,
  luiToi,
  moNgan,
  namNay,
  ngayXem,
  phutNay,
  toiNgay,
} from '../trang-thai.js'

const ten = computed(() => (cheDo.value === 'ngay' ? tenNgay : tenTuan)(ngayXem.value, namNay.value))
const buoc = computed(() => (cheDo.value === 'ngay' ? 'Ngày' : 'Tuần'))
function veHomNay() {
  toiNgay(homNay.value)
  cuonToi(phutNay.value)
}
</script>

<template>
  <header class="dau-trang">
    <button class="wb ngan" aria-label="Mở lịch tháng" title="Lịch tháng" @click="moNgan = true">
      <Icon ten="calendar-days" />
    </button>
    <button class="wb lui" :aria-label="buoc + ' trước'" :title="buoc + ' trước'" @click="luiToi(-1)">
      <Icon ten="chevron-right" />
    </button>
    <button class="wb" :aria-label="buoc + ' sau'" :title="buoc + ' sau'" @click="luiToi(1)">
      <Icon ten="chevron-right" />
    </button>
    <h1 :title="ten">{{ ten }}</h1>
    <div class="nut">
      <button class="btn" @click="veHomNay">Hôm nay</button>
      <div class="seg">
        <button class="btn" :aria-pressed="cheDo === 'ngay'" @click="doiCheDo('ngay')">Ngày</button>
        <button class="btn" :aria-pressed="cheDo === 'tuan'" @click="doiCheDo('tuan')">Tuần</button>
      </div>
      <button class="btn them" @click="themVaoGioTrong"><Icon ten="plus" />Thêm</button>
    </div>
  </header>
</template>

<style scoped>
.dau-trang {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 2px 0 8px 4px;
}
h1 {
  flex: 1;
  min-width: 0;
  margin-left: 6px;
  font-size: 27px;
  font-weight: 800;
  letter-spacing: -0.02em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.wb {
  background: var(--panel);
  flex: none;
}
.lui .i {
  rotate: 180deg;
}
.ngan {
  display: none;
}
.nut {
  display: flex;
  align-items: center;
  gap: 8px;
}
.btn {
  padding: 8px 16px;
  border-radius: 99px;
  font-weight: 700;
  white-space: nowrap;
  transition: scale 0.14s var(--ease);
}
.btn:active {
  scale: 0.95;
}
.btn:hover {
  background: var(--field);
}
.seg {
  display: flex;
  background: var(--panel);
  border-radius: 99px;
  padding: 3px;
}
.seg .btn {
  padding: 6px 15px;
}
.seg [aria-pressed='true'] {
  background: var(--field);
}
.them,
.them:hover {
  background: var(--acc);
  color: var(--at);
  display: flex;
  gap: 6px;
  align-items: center;
}
@media (max-width: 1240px) {
  h1 {
    font-size: 21px;
  }
}
@media (max-width: 940px) {
  .ngan {
    display: grid;
  }
}
@media (max-width: 1100px) {
  .dau-trang {
    flex-wrap: wrap;
  }
  h1 {
    font-size: 19px;
  }
  .nut {
    width: 100%;
  }
  .them {
    margin-left: auto;
  }
}
</style>
