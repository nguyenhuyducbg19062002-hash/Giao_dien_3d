<script setup>
import { computed, onBeforeUnmount, onMounted, ref, useTemplateRef, watch } from 'vue'
import { batDau, dangKyLuoi, huy, keo, veLai } from '../dung-keo.js'
import { gio, tuMa } from '../du-lieu.js'
import { CAO_GIO } from '../keo-gio.js'
import { THU_NGAN, thuCua } from '../lich-thang.js'
import {
  cheDo,
  cuonDen,
  dangChon,
  homNay,
  lichCua,
  ngayHien,
  ngayXem,
  phutNay,
  toiNgay,
} from '../trang-thai.js'
import { xepCot } from '../xep-cot.js'
import KhoiLich from './KhoiLich.vue'

const CHUA_TREN = 90
const cuon = ref(null)
const cot = useTemplateRef('cot')

const laDangKeo = (l, ngay) => keo.value?.lich?.id === l.id && keo.value.ngayGoc === ngay
const cacNgay = computed(() =>
  ngayHien.value.map((ngay) => ({
    ngay,
    khoi: xepCot(lichCua(ngay)).filter((o) => !laDangKeo(o.lich, ngay)),
  })),
)
const khoiKeo = computed(() => {
  const k = keo.value
  return k && { ...(k.lich ?? { ten: k.viec?.ten ?? '', loai: k.viec?.loai ?? null }), bd: k.bd, kt: k.kt }
})
const laChon = (l, ngay) => dangChon.value?.l.id === l.id && dangChon.value.ngay === ngay

function xemNgay(ngay) {
  cheDo.value = 'ngay'
  toiNgay(ngay)
}
const cuonToi = (phut, behavior, chua = CHUA_TREN) =>
  cuon.value.scrollTo({ top: Math.max(0, (phut / 60) * CAO_GIO - chua), behavior })
watch(
  cuonDen,
  (c) => cuonToi(c.phut, matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth'),
  { flush: 'post' },
)
/* Cửa sổ hẹp: bảng chi tiết phủ nửa dưới, đưa lịch vừa chọn lên phần còn thấy. */
watch(
  () => dangChon.value && dangChon.value.l.id + dangChon.value.ngay,
  (co) => co && matchMedia('(max-width: 640px)').matches && cuonToi(dangChon.value.l.bd, 'instant', 12),
  { flush: 'post' },
)
/* Đổi ngày giữa chừng thì cột đang kéo không còn nữa. */
watch(ngayHien, huy)
onMounted(() => {
  dangKyLuoi({ cuon: cuon.value, cot: () => cot.value.map((el) => ({ ngay: el.dataset.ngay, el })) })
  cuonToi(cuonDen.value?.phut ?? phutNay.value, 'instant')
})
onBeforeUnmount(() => {
  huy()
  dangKyLuoi(null)
})
</script>

<template>
  <div class="to" :class="cheDo" :style="{ '--n': ngayHien.length, '--hh': CAO_GIO + 'px' }">
    <div v-if="cheDo === 'tuan'" class="ten-ngay">
      <span />
      <button
        v-for="n in ngayHien"
        :key="n"
        :class="{ nay: n === homNay, xem: n === ngayXem }"
        @click="xemNgay(n)"
      >
        {{ THU_NGAN[thuCua(n)] }}<b>{{ tuMa(n).getDate() }}</b>
      </button>
    </div>
    <div ref="cuon" class="cuon" :class="{ 'co-bang': dangChon }" @scroll="veLai">
      <div class="luoi">
        <div class="gio">
          <span v-for="g in 23" :key="g" :style="{ top: g * CAO_GIO + 'px' }">{{ gio(g * 60) }}</span>
        </div>
        <div
          v-for="{ ngay, khoi } in cacNgay"
          :key="ngay"
          ref="cot"
          class="cot"
          :data-ngay="ngay"
          @pointerdown="batDau($event, { kieu: 'moi', ngay })"
        >
          <KhoiLich
            v-for="o in khoi"
            :key="o.lich.id"
            :lich="o.lich"
            :ngay="ngay"
            :cot="o.cot"
            :so-cot="o.soCot"
            :rong="cheDo === 'ngay'"
            :chon="laChon(o.lich, ngay)"
          />
          <KhoiLich
            v-if="keo?.ngay === ngay"
            :lich="khoiKeo"
            :ngay="ngay"
            :rong="cheDo === 'ngay'"
            dang-keo
          />
          <div v-if="ngay === homNay" class="bay-gio" :style="{ top: (phutNay / 60) * CAO_GIO + 'px' }" />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="./luoi-gio.css"></style>
