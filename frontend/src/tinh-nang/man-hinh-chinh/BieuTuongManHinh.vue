<script setup>
import { moCuaSo } from '@/api.js'
import OUngDung from '@/chung/OUngDung.vue'
import { moUngDung, timUngDung } from '@/chung/ung-dung.js'
import { anhTep, moTep, tepManHinh, theoDoiTepManHinh } from './tep-man-hinh.js'

const ds = ['file', 'lich', 'rac'].map(timUngDung)
const moTepHoacThuMuc = (t) => (t.thuMuc ? moCuaSo('tep', { mo: t.duong }) : moTep(t))
theoDoiTepManHinh()
</script>

<template>
  <nav class="bieu-tuong" aria-label="Biểu tượng màn hình">
    <button v-for="a in ds" :key="a.id" @dblclick="moUngDung(a)" @keydown.enter="moUngDung(a)">
      <OUngDung :ung-dung="a" /><span class="ten">{{ a.ten }}</span>
    </button>
    <button
      v-for="t in tepManHinh"
      :key="t.duong"
      :title="t.ten"
      @dblclick="moTepHoacThuMuc(t)"
      @keydown.enter="moTepHoacThuMuc(t)"
    >
      <img :src="anhTep(t)" alt="" draggable="false" loading="lazy" /><span class="ten">{{ t.ten }}</span>
    </button>
  </nav>
</template>

<style scoped>
.bieu-tuong {
  position: absolute;
  left: 20px;
  top: 54px;
  height: calc(100vh - 54px - 150px);
  display: grid;
  grid-auto-flow: column;
  grid-template-rows: repeat(auto-fill, 92px);
  grid-auto-columns: 88px;
  row-gap: 6px;
  color: var(--wt);
  text-shadow: var(--ws);
  font-size: 13px;
}
button {
  width: 84px;
  padding: 4px 3px;
  text-shadow: inherit;
  border-radius: 14px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}
button:hover {
  background: rgb(255 255 255 / 0.14);
}
button:focus {
  background: rgb(255 255 255 / 0.26);
}
button > img {
  width: 48px;
  height: 48px;
  object-fit: contain;
  filter: drop-shadow(0 2px 5px rgb(0 0 0 / 0.3));
}
.ten {
  max-width: 100%;
  line-height: 1.2;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  overflow-wrap: anywhere;
}
[data-dock='trai'] .bieu-tuong {
  left: 116px;
}
[data-dock='trai'] .bieu-tuong,
[data-dock='phai'] .bieu-tuong {
  height: calc(100vh - 54px - 24px);
}
[data-icon='phai'] .bieu-tuong {
  left: auto;
  right: 20px;
  direction: rtl;
}
[data-icon='phai'] button {
  direction: ltr;
}
[data-icon='phai'][data-dock='phai'] .bieu-tuong {
  right: 116px;
}
[data-icon='an'] .bieu-tuong {
  display: none;
}
</style>
