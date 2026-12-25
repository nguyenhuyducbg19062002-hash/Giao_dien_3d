<script setup>
import { computed, onBeforeUnmount } from 'vue'
import Icon from '@/chung/Icon.vue'
import { thoiNghi } from '../dem-nghi.js'
import { LOAI_LICH } from '../du-lieu.js'
import { doiLoai, xoaLich } from '../hanh-dong.js'
import { go } from '../kho-lich.js'
import { mauLoai } from '../loai.js'
import DauLoai from '../phu/DauLoai.vue'
import OChu from '../phu/OChu.vue'
import { boChon, vuaTao } from '../trang-thai.js'
import { coBaiTap } from '../viec-va-bai.js'
import BaiTap from './BaiTap.vue'
import GioVaLap from './GioVaLap.vue'
import ViecCanLam from './ViecCanLam.vue'
import VongHiep from './VongHiep.vue'

const props = defineProps({ l: { type: Object, required: true }, ngay: { type: String, required: true } })
const laTap = computed(() => props.l.loai === 'gym')
const goTen = (v) => go(props.l.id, 'ten', (x) => ({ ...x, ten: v.trim() || 'Lịch mới' }))
const goGhiChu = (v) => go(props.l.id, 'ghiChu', (x) => ({ ...x, ghiChu: v }))
onBeforeUnmount(thoiNghi)
</script>

<template>
  <div class="dau-bang">
    <VongHiep v-if="coBaiTap(l)" :l="l" :ngay="ngay" />
    <DauLoai v-else :loai="l.loai" />
    <OChu
      class="ten"
      aria-label="Tên lịch"
      maxlength="120"
      :gia-tri="l.ten"
      :vao-san="vuaTao === l.id"
      @go="goTen"
      @keydown.enter="$event.target.blur()"
    />
    <button class="wb dong" aria-label="Đóng chi tiết" @click="boChon"><Icon ten="x" /></button>
  </div>
  <GioVaLap :l="l" :ngay="ngay" />
  <div class="cac-loai">
    <button
      v-for="(k, ma) in LOAI_LICH"
      :key="ma"
      :class="{ on: ma === l.loai }"
      :aria-pressed="ma === l.loai"
      :title="k.ten"
      :aria-label="k.ten"
      :style="{ '--c': mauLoai(ma) }"
      @click="doiLoai(l, ma)"
    >
      <Icon :ten="k.hinh" />
    </button>
  </div>
  <BaiTap v-if="laTap" :l="l" :ngay="ngay" />
  <ViecCanLam :l="l" :ngay="ngay" />
  <OChu
    class="o-nhap ghi-chu"
    nhieu-dong
    rows="2"
    aria-label="Ghi chú"
    placeholder="Ghi chú"
    :gia-tri="l.ghiChu"
    @go="goGhiChu"
  />
  <button class="xoa" @click="xoaLich(l, ngay)"><Icon ten="trash-2" />Xóa lịch</button>
</template>

<style scoped>
.dau-bang {
  display: flex;
  align-items: center;
  gap: 14px;
}
.ten {
  flex: 1;
  min-width: 0;
  border: 0;
  background: none;
  font-size: 23px;
  font-weight: 800;
  letter-spacing: -0.02em;
  border-radius: 10px;
  padding: 2px 4px;
  text-overflow: ellipsis;
}
.dong {
  display: none;
}
.cac-loai {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
}
.cac-loai button {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: var(--c);
  background: var(--field);
  transition: scale 0.14s var(--ease);
}
.cac-loai button:active {
  scale: 0.95;
}
.cac-loai .on {
  background: var(--c);
  color: var(--base);
}
.ghi-chu {
  display: block;
  margin-top: 8px;
  resize: vertical;
}
.xoa {
  display: flex;
  gap: 7px;
  align-items: center;
  margin: 14px auto 0;
  padding: 8px 16px;
  border-radius: 99px;
  color: var(--soft);
  font-weight: 700;
}
.xoa:hover {
  background: var(--field);
  color: var(--ink);
}
@media (max-width: 640px) {
  .dong {
    display: grid;
    flex: none;
  }
}
</style>
