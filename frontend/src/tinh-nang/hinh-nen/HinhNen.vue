<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { bienTheCua } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { khiCardHoiLai } from './mat-card.js'
import { VeCanh } from './ve-canh.js'

/* Ba nguồn: cảnh vẽ bằng canvas; ảnh hoặc video tải lên; gói web chạy trong khung cách ly. */
const props = defineProps({
  giaoDien: { type: Object, required: true },
  nghi: { type: Boolean, default: false },
})
const HINH_MOI_GIAY = 30
const CHO_WEB_VE_XONG = 4000
const canvas = ref(null)
const video = ref(null)
const khung = ref(null)
const chay = computed(() => cauHinh.giaoDien.chay && !props.nghi)
const loai = computed(() => (props.giaoDien.goi ? 'web' : (props.giaoDien.kieuTep ?? 'canh')))
const nguonWeb = computed(() => {
  const g = props.giaoDien
  if (!g.tepVao) return `/goi/${g.id}/index.html#${bienTheCua(g)}`
  return `/tai-len/${g.id}/` + g.tepVao.split('/').map(encodeURIComponent).join('/')
})
/* thẻ img không dừng được ảnh động, nên lúc nghỉ thay bằng ảnh tĩnh */
const tepAnh = computed(() => (props.giaoDien.dong && !chay.value ? 'thu-nho.jpg' : props.giaoDien.tep))
let ve = null
let vong = 0
let giay = 7
let truoc = 0
let webXong = false
let henWeb = 0
const lanDung = ref(0)

function moiHinh(luc) {
  vong = chay.value && loai.value === 'canh' ? requestAnimationFrame(moiHinh) : 0
  if (luc - truoc < 1000 / HINH_MOI_GIAY - 2) return
  giay += Math.min(0.1, (luc - truoc) / 1000)
  truoc = luc
  veMot()
}

function veMot() {
  if (!canvas.value || loai.value !== 'canh') return
  if (ve?.canvas !== canvas.value) ve = new VeCanh(canvas.value)
  ve.ve(props.giaoDien.id, giay)
}

function capNhat() {
  veMot()
  if (!vong && chay.value && loai.value === 'canh') vong = requestAnimationFrame(moiHinh)
  if (video.value) chay.value ? video.value.play().catch(() => {}) : video.value.pause()
  baoWeb()
}

function baoWeb() {
  if (chay.value || webXong) khung.value?.contentWindow?.postMessage(chay.value ? 'chay' : 'dung', '*')
}

/** Gói web cần vài hình đầu để vẽ xong cảnh, dừng ngay sẽ ra màn hình đen. */
function webTaiXong() {
  webXong = false
  clearTimeout(henWeb)
  henWeb = setTimeout(() => {
    webXong = true
    baoWeb()
  }, CHO_WEB_VE_XONG)
}

khiCardHoiLai(() => {
  ve = null
  webXong = false
  lanDung.value++
  veMot()
})

watch(nguonWeb, () => (webXong = false))
watch([() => props.giaoDien, chay], capNhat, { flush: 'post' })
onMounted(() => {
  capNhat()
  addEventListener('resize', veMot)
})
onBeforeUnmount(() => {
  cancelAnimationFrame(vong)
  clearTimeout(henWeb)
  removeEventListener('resize', veMot)
})
</script>

<template>
  <div class="hinh-nen" aria-hidden="true">
    <canvas v-if="loai === 'canh'" ref="canvas" />
    <img v-else-if="loai === 'anh'" alt="" draggable="false" :src="`/tai-len/${giaoDien.id}/${tepAnh}`" />
    <video
      v-else-if="loai === 'video'"
      ref="video"
      muted
      loop
      playsinline
      :src="`/tai-len/${giaoDien.id}/${giaoDien.tep}`"
      @loadeddata="capNhat"
    />
    <iframe
      v-else
      ref="khung"
      :key="nguonWeb + lanDung"
      :src="nguonWeb"
      sandbox="allow-scripts"
      tabindex="-1"
      :title="'Hình nền ' + giaoDien.ten"
      @load="webTaiXong"
    />
  </div>
</template>

<style scoped>
.hinh-nen,
.hinh-nen > * {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  border: 0;
  object-fit: cover;
}
.hinh-nen {
  background: #111;
}
</style>
