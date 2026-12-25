<script setup>
import { nextTick, ref, useTemplateRef } from 'vue'
import { dongCuaSo, gui, nghe } from '@/api.js'
import { gioPhut } from '@/chung/dong-ho.js'
import Icon from '@/chung/Icon.vue'
import { nhanThamSo } from '@/chung/tham-so.js'
import { dungTieng, reo } from './am-thanh.js'

/* Người dùng có thể đang gõ dở khi chuông giành bàn phím: phím trong khoảng này không tính. */
const CHO_PHIM = 800
const dangReo = ref(null)
const nutTat = useTemplateRef('nutTat')
const daXong = new Set()
let batDau = 0
let hetGio

function dung() {
  dungTieng()
  clearTimeout(hetGio)
  dangReo.value = null
}

/** Đóng cửa sổ trước rồi mới báo Java, vì Java có thể mở ngay báo thức kế tiếp trong cùng cửa sổ. */
async function xong(viec) {
  const { id } = dangReo.value
  daXong.add(id)
  dung()
  await dongCuaSo('chuong').catch(() => {})
  if (viec) await gui('chuong/' + viec, { id })
}

/* Java gửi cùng một báo thức hai lần lúc trang mới tải, và gửi lại khi số đang chờ đổi. */
async function nhan(d) {
  if (daXong.has(d.id)) return dangReo.value || dongCuaSo('chuong')
  if (dangReo.value?.id === d.id) return (dangReo.value = d)
  dung()
  dangReo.value = d
  batDau = Date.now()
  hetGio = setTimeout(xong, d.giay * 1000)
  reo(d.am)
  await nextTick()
  nutTat.value?.focus()
}
nhanThamSo('chuong', nhan)
nghe('an', dung)

function bam(v, viec) {
  if (v.detail || Date.now() - batDau > CHO_PHIM) xong(viec)
}
addEventListener('keydown', (v) => {
  if (v.key === 'Escape' && dangReo.value) bam({}, 'hoan')
})
</script>

<template>
  <div v-if="dangReo" class="reo" role="alertdialog" aria-labelledby="ten">
    <span class="bi"><Icon ten="alarm-clock" /></span>
    <time>{{ gioPhut }}</time>
    <h2 id="ten">{{ dangReo.ten || 'Báo thức' }}</h2>
    <p v-if="dangReo.lan">Báo lại lần {{ dangReo.lan }}</p>
    <p v-if="dangReo.con">Còn {{ dangReo.con }} báo thức nữa đang chờ</p>
    <div class="nut">
      <button @click="bam($event, 'hoan')">Báo lại sau {{ dangReo.lai }} phút</button>
      <button ref="nutTat" class="tat" @click="bam($event, 'tat')">Tắt báo thức</button>
    </div>
  </div>
</template>

<style scoped>
.reo {
  position: fixed;
  inset: 0;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 8px;
  padding: 22px;
  text-align: center;
  color: #fff;
  background: linear-gradient(#262052, #3b2947);
  border-radius: 26px;
}
.bi {
  width: 76px;
  height: 76px;
  border-radius: 50%;
}
.bi .i {
  width: 38px;
  height: 38px;
}
time {
  font-size: 112px;
  font-weight: 300;
  line-height: 1;
  letter-spacing: -0.04em;
}
h2 {
  font-size: 24px;
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
p {
  color: #d8d2f0;
}
.nut {
  display: flex;
  gap: 12px;
  margin-top: 14px;
}
.nut button {
  padding: 14px 22px;
  border-radius: 99px;
  font-size: 16px;
  font-weight: 800;
  background: #ffffff2e;
}
.nut button:hover {
  background: #ffffff45;
}
.nut .tat,
.nut .tat:hover {
  background: #fff;
  color: #2b2a4c;
}
@media (prefers-reduced-motion: no-preference) {
  .bi .i {
    animation: lac 0.5s ease-in-out infinite alternate;
  }
  @keyframes lac {
    from {
      rotate: -9deg;
    }
    to {
      rotate: 9deg;
    }
  }
}
</style>
