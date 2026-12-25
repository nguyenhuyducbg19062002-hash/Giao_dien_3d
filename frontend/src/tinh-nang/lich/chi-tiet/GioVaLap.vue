<script setup>
import { computed, ref } from 'vue'
import LichThang from '../cot-trai/LichThang.vue'
import { gio } from '../du-lieu.js'
import { doiCho, doiKieuLap } from '../hanh-dong.js'
import { BUOC, CA_NGAY, CAC_MOC } from '../keo-gio.js'
import { tenNgay, THU_DAI, THU_NGAN, THU_TU, thuCua } from '../lich-thang.js'
import { namNay } from '../trang-thai.js'

const props = defineProps({ l: { type: Object, required: true }, ngay: { type: String, required: true } })
const chonNgay = ref(false)

/* Giờ lẻ (không theo bước 15 phút) vẫn phải có trong danh sách. */
const moc = (them) => [...new Set([...CAC_MOC, them])].sort((a, b) => a - b)
const mocDau = computed(() => moc(props.l.bd).filter((p) => p < CA_NGAY))
const mocCuoi = computed(() => moc(props.l.kt).filter((p) => p > props.l.bd))

/* Trả ô về giờ cũ trước, vì lịch lặp còn phải hỏi và người dùng có thể bấm Thôi. */
function lay(v, cu) {
  const moi = Number(v.target.value)
  v.target.value = cu
  return moi
}
const doi = (phan) =>
  doiCho(props.l, props.ngay, { ngay: props.ngay, bd: props.l.bd, kt: props.l.kt, ...phan })
function doiDau(v) {
  const { bd, kt } = props.l
  const moi = lay(v, bd)
  doi({ bd: moi, kt: Math.max(moi + BUOC, Math.min(CA_NGAY, moi + kt - bd)) })
}
const doiCuoi = (v) => doi({ kt: lay(v, props.l.kt) })
function doiNgay(n) {
  chonNgay.value = false
  doi({ ngay: n })
}

const kieu = computed(() => (Array.isArray(props.l.lap) ? 'thu' : props.l.lap))
const doiKieu = (v) =>
  doiKieuLap(props.l, props.ngay, v.target.value === 'thu' ? [thuCua(props.ngay)] : v.target.value)
function batThu(t) {
  const { lap } = props.l
  const moi = lap.includes(t) ? lap.filter((x) => x !== t) : [...lap, t]
  if (moi.length) doiKieuLap(props.l, props.ngay, moi)
}
</script>

<template>
  <div class="gio">
    <select aria-label="Bắt đầu" :value="l.bd" @change="doiDau">
      <option v-for="p in mocDau" :key="p" :value="p">{{ gio(p) }}</option>
    </select>
    <span>đến</span>
    <select aria-label="Kết thúc" :value="l.kt" @change="doiCuoi">
      <option v-for="p in mocCuoi" :key="p" :value="p">{{ gio(p) }}</option>
    </select>
  </div>
  <button class="o-nhap ngay" :aria-expanded="chonNgay" title="Đổi ngày" @click="chonNgay = !chonNgay">
    {{ tenNgay(ngay, namNay) }}
  </button>
  <div v-if="chonNgay" class="o-nhap bang-ngay"><LichThang :ngay="ngay" @chon="doiNgay" /></div>
  <select aria-label="Lặp lại" :value="kieu" @change="doiKieu">
    <option value="khong">Không lặp</option>
    <option value="ngay">Hằng ngày</option>
    <option value="tuan">Hằng tuần</option>
    <option value="thu">Chọn các thứ</option>
  </select>
  <div v-if="kieu === 'thu'" class="cac-thu">
    <button
      v-for="t in THU_TU"
      :key="t"
      :aria-pressed="l.lap.includes(t)"
      :aria-label="THU_DAI[t]"
      @click="batThu(t)"
    >
      {{ THU_NGAN[t] }}
    </button>
  </div>
</template>

<style scoped>
.gio {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 14px 0 8px;
}
.ngay {
  text-align: left;
  padding-left: 16px;
  margin-bottom: 8px;
}
.bang-ngay {
  margin-bottom: 8px;
  padding: 12px;
}
.cac-thu {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
}
.cac-thu button {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  font-size: 13px;
  font-weight: 700;
  color: var(--soft);
  background: var(--field);
}
.cac-thu [aria-pressed='true'] {
  background: var(--acc);
  color: var(--at);
}
</style>
