<script setup>
import { computed } from 'vue'
import { batDau } from '../dung-keo.js'
import { gio } from '../du-lieu.js'
import { CAO_GIO, doDai } from '../keo-gio.js'
import { mauLoai } from '../loai.js'
import DauLoai from '../phu/DauLoai.vue'
import { chonLan } from '../trang-thai.js'
import { coBaiTap, demHiep, hiepDaXong } from '../viec-va-bai.js'

const props = defineProps({
  lich: { type: Object, required: true },
  ngay: { type: String, required: true },
  cot: { type: Number, default: 0 },
  soCot: { type: Number, default: 1 },
  /** Chế độ ngày: đủ chỗ cho biểu tượng và tên từng bài. */
  rong: { type: Boolean, default: false },
  chon: { type: Boolean, default: false },
  dangKeo: { type: Boolean, default: false },
})
const THAP_NHAT = 26
const NHO = 46
const DU_CHO_BAI = 60
const DU_CHO_TEN_BAI = 78

const cao = computed(() => Math.max(THAP_NHAT, ((props.lich.kt - props.lich.bd) / 60) * CAO_GIO - 4))
const nho = computed(() => cao.value < NHO)
const cho = computed(() => ({
  '--c': props.lich.loai ? mauLoai(props.lich.loai) : 'var(--sun)',
  top: (props.lich.bd / 60) * CAO_GIO + 2 + 'px',
  height: cao.value + 'px',
  left: `calc(${(props.cot * 100) / props.soCot}% + var(--le))`,
  width: `calc(${100 / props.soCot}% - 2 * var(--le))`,
}))
const khoangGio = computed(() => gio(props.lich.bd) + ' – ' + gio(props.lich.kt))
const dem = computed(() => (coBaiTap(props.lich) ? demHiep(props.lich, props.ngay) : null))
const keoTu = (v, kieu) => batDau(v, { kieu, ngay: props.ngay, lich: props.lich })
</script>

<template>
  <div
    class="khoi"
    :class="{ nho, chon, hep: !rong, dang: dangKeo, moi: dangKeo && !lich.id }"
    :style="cho"
    role="button"
    :tabindex="dangKeo ? -1 : 0"
    :aria-label="lich.ten + ', ' + khoangGio"
    :aria-pressed="chon"
    @pointerdown.stop="keoTu($event, 'doi')"
    @keydown.enter="chonLan(lich.id, ngay)"
    @keydown.space.prevent="chonLan(lich.id, ngay)"
  >
    <DauLoai v-if="rong && lich.loai" :loai="lich.loai" class="dau" />
    <div v-if="lich.ten" class="chu">
      <b>{{ lich.ten }}</b>
      <small v-if="(rong || !nho) && !dangKeo">
        {{ khoangGio }}<template v-if="dem && rong">, xong {{ dem.xong }}/{{ dem.tong }} hiệp</template>
      </small>
      <template v-if="dem && cao >= DU_CHO_BAI">
        <div v-if="rong" class="cac-bai">
          <span v-for="(b, i) in lich.baiTap" :key="i">
            <span class="cham">
              <i v-for="(_, j) in b.hiep" :key="j" :class="{ d: hiepDaXong(lich, ngay, i, j) }" />
            </span>
            <em v-if="cao > DU_CHO_TEN_BAI">{{ b.ten }}</em>
          </span>
        </div>
        <span v-else class="thanh"><i :style="{ width: dem.phan * 100 + '%' }" /></span>
      </template>
    </div>
    <i class="mep dau-gio" @pointerdown.stop="keoTu($event, 'dau')" />
    <i class="mep cuoi-gio" @pointerdown.stop="keoTu($event, 'cuoi')" />
    <div v-if="dangKeo" class="khung-nhan">
      <span class="nhan"
        >{{ khoangGio }}<template v-if="rong">, {{ doDai(lich.kt - lich.bd) }}</template></span
      >
    </div>
  </div>
</template>

<style scoped src="./khoi-lich.css"></style>
