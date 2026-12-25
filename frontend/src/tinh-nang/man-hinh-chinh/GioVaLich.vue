<script setup>
import { computed } from 'vue'
import { moCuaSo } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { bayGio, gioPhut, thuNgay } from '@/chung/dong-ho.js'
import Icon from '@/chung/Icon.vue'
import { gio, lichTrongNgay, LOAI_LICH, maNgay, phutHienTai } from '@/tinh-nang/lich/du-lieu.js'

/* Vòng cung mặt trời từ 5 giờ sáng đến 23 giờ. */
const DAU = 300
const DAI = 1080
const viTri = (phut) => {
  const f = Math.max(0, Math.min(1, (phut - DAU) / DAI))
  return [f * 100, 88 - 76 * Math.sin(Math.PI * f)]
}
const duong = 'M' + Array.from({ length: 61 }, (_, i) => viTri(DAU + i * 18).join(' ')).join('L')
const cho = ([x, y]) => ({ left: x + '%', top: y + '%' })

const phut = computed(() => phutHienTai(bayGio.value))
const homNay = computed(() => lichTrongNgay(cauHinh.lich, maNgay(bayGio.value)))
const sapToi = computed(() => homNay.value.filter((l) => l.kt > phut.value).slice(0, 3))
</script>

<template>
  <section class="gio-lich" aria-label="Giờ và lịch hôm nay">
    <div class="cung">
      <svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true"><path :d="duong" /></svg>
      <span class="sun" :style="cho(viTri(phut))" />
      <i
        v-for="l in homNay"
        :key="l.id"
        class="bead"
        :style="{
          ...cho(viTri((l.bd + l.kt) / 2)),
          background: l.kt <= phut ? '#fff' : LOAI_LICH[l.loai].mau,
        }"
      />
    </div>
    <div class="ck">{{ gioPhut }}</div>
    <div>{{ thuNgay }}</div>
    <ul>
      <li v-for="l in sapToi" :key="l.id">
        <button @click="moCuaSo('lich', { mo: l.id })">
          <span :style="{ background: LOAI_LICH[l.loai].mau }"><Icon :ten="LOAI_LICH[l.loai].hinh" /></span>
          <b>{{ l.ten }}</b><time>{{ gio(l.bd) }}</time>
        </button>
      </li>
      <li v-if="!sapToi.length" class="het">
        <button @click="moCuaSo('lich')">
          {{ homNay.length ? 'Hôm nay đã xong hết lịch' : 'Hôm nay chưa có lịch, bấm để thêm' }}
        </button>
      </li>
    </ul>
  </section>
</template>

<style scoped src="./gio-va-lich.css"></style>
