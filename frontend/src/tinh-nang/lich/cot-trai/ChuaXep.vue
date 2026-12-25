<script setup>
import { ref } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import { batDau } from '../dung-keo.js'
import { LOAI_LICH } from '../du-lieu.js'
import { boViecChuaXep, themViecChuaXep } from '../hanh-dong.js'
import { doDai } from '../keo-gio.js'
import DauLoai from '../phu/DauLoai.vue'

const PHUT = [15, 30, 45, 60, 90, 120, 180]
const ten = ref('')
const loai = ref('me')
const phut = ref(30)
function them() {
  if (!ten.value.trim()) return
  themViecChuaXep({ ten: ten.value.trim(), loai: loai.value, phut: phut.value })
  ten.value = ''
}
</script>

<template>
  <section>
    <h2>Chưa xếp giờ</h2>
    <div
      v-for="v in cauHinh.viecChuaXep"
      :key="v.id"
      class="viec"
      @pointerdown="batDau($event, { kieu: 'viec', viec: v })"
    >
      <DauLoai :loai="v.loai" />
      <span
        >{{ v.ten }}<small>{{ doDai(v.phut) }}</small></span
      >
      <button
        class="wb"
        :aria-label="'Xóa ' + v.ten"
        title="Xóa"
        @pointerdown.stop
        @click="boViecChuaXep(v.id)"
      >
        <Icon ten="x" />
      </button>
    </div>
    <p class="nhac">
      {{
        cauHinh.viecChuaXep.length
          ? 'Kéo việc vào lịch để chọn giờ.'
          : 'Ghi việc muốn làm mà chưa biết lúc nào.'
      }}
    </p>
    <form @submit.prevent="them">
      <input v-model="ten" class="o-nhap" aria-label="Việc chưa xếp giờ" placeholder="Thêm việc, bấm Enter" />
      <div v-show="ten" class="chon">
        <select v-model="loai" aria-label="Loại">
          <option v-for="(l, k) in LOAI_LICH" :key="k" :value="k">{{ l.ten }}</option>
        </select>
        <select v-model="phut" aria-label="Thời gian">
          <option v-for="p in PHUT" :key="p" :value="p">{{ doDai(p) }}</option>
        </select>
      </div>
    </form>
  </section>
</template>

<style scoped>
.viec {
  display: flex;
  gap: 11px;
  align-items: center;
  padding: 8px 10px;
  margin-bottom: 7px;
  border-radius: 20px;
  background: color-mix(in srgb, var(--field) 70%, #0000);
  cursor: grab;
  touch-action: none;
  font-weight: 700;
  line-height: 1.2;
}
.viec:hover {
  background: var(--field);
}
.viec > span:nth-child(2) {
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
}
small {
  display: block;
  font-weight: 500;
  color: var(--soft);
}
.wb {
  width: 26px;
  height: 26px;
  background: none;
  color: var(--soft);
  opacity: 0;
  flex: none;
}
.viec:hover .wb,
.wb:focus-visible {
  opacity: 1;
}
.wb .i {
  width: 14px;
  height: 14px;
}
.nhac {
  color: var(--soft);
  font-size: 13px;
  margin-bottom: 9px;
}
.chon {
  display: grid;
  gap: 6px;
  margin-top: 6px;
}
</style>
