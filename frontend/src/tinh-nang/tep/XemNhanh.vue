<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { doc } from '@/api.js'
import Icon from '@/chung/Icon.vue'
import HinhTep from './HinhTep.vue'
import { duoi, laChu, loaiTep } from './loai-tep.js'

const props = defineProps({ muc: { type: Object, required: true } })
const emit = defineEmits(['dong', 'buoc', 'mo'])
const nut = ref(null)
const chu = ref('')
const hong = ref(false)
const cat = ref(false)

const thamSo = computed(() => '?duong=' + encodeURIComponent(props.muc.duong) + '&v=' + props.muc.sua)
const noiDung = computed(() => '/api/tep/noi-dung' + thamSo.value)
const kieu = computed(() => {
  const t = props.muc.ten
  if (duoi(t) === 'svg') return 'svg'
  if (duoi(t) === 'pdf') return navigator.pdfViewerEnabled ? 'pdf' : 'khac'
  if (laChu(t)) return 'chu'
  return ['img', 'vid', 'aud'].includes(loaiTep(t)) ? loaiTep(t) : 'khac'
})
/* SVG tải từ mạng có thể mang mã chạy; đưa qua data: vào thẻ img thì mã đó không bao giờ chạy. */
const anhSvg = computed(() => 'data:image/svg+xml,' + encodeURIComponent(chu.value))

watch(
  () => props.muc,
  async (m) => {
    chu.value = ''
    hong.value = false
    cat.value = false
    if (!['chu', 'svg'].includes(kieu.value)) return
    try {
      const d = await doc('tep/chu' + thamSo.value)
      if (m !== props.muc) return
      chu.value = d.chu
      cat.value = d.catBot
    } catch {
      if (m === props.muc) hong.value = true
    }
  },
  { immediate: true },
)

function phim(v) {
  const media = v.target.closest?.('video, audio')
  if (v.key === 'Escape' || (v.key === ' ' && !media)) emit('dong')
  else if (v.key === 'ArrowRight' && !media) emit('buoc', 1)
  else if (v.key === 'ArrowLeft' && !media) emit('buoc', -1)
  else if (v.key === 'Enter' && v.target.tagName !== 'BUTTON') emit('mo')
  else if (v.key !== 'Tab') return v.stopPropagation()
  else return
  v.preventDefault()
  v.stopPropagation()
}
onMounted(() => {
  nut.value.focus()
  addEventListener('keydown', phim, true)
})
onBeforeUnmount(() => removeEventListener('keydown', phim, true))
</script>

<template>
  <div
    class="xem"
    role="dialog"
    aria-modal="true"
    :aria-label="'Xem nhanh ' + muc.ten"
    @click.self="emit('dong')"
  >
    <header>
      <b>{{ muc.ten }}</b>
      <button class="sec" @click="emit('mo')">Mở</button>
      <button ref="nut" class="wb" aria-label="Đóng" @click="emit('dong')"><Icon ten="x" /></button>
    </header>
    <div class="than" @click.self="emit('dong')">
      <div v-if="hong || kieu === 'khac'" class="khong">
        <HinhTep :key="muc.duong" :muc="muc" lon />
        <p>Không xem nhanh được tệp này. Bấm Mở để xem bằng ứng dụng khác.</p>
      </div>
      <img
        v-else-if="kieu === 'img'"
        :key="noiDung"
        :src="noiDung"
        :alt="muc.ten"
        draggable="false"
        @error="hong = true"
      />
      <img v-else-if="kieu === 'svg'" class="svg" :src="anhSvg" :alt="muc.ten" draggable="false" />
      <video
        v-else-if="kieu === 'vid'"
        :key="noiDung"
        :src="noiDung"
        controls
        autoplay
        @error="hong = true"
      ></video>
      <audio
        v-else-if="kieu === 'aud'"
        :key="noiDung"
        :src="noiDung"
        controls
        autoplay
        @error="hong = true"
      ></audio>
      <iframe v-else-if="kieu === 'pdf'" :key="noiDung" :src="noiDung" :title="muc.ten"></iframe>
      <pre v-else tabindex="0">{{ chu }}<i v-if="cat">

Tệp còn dài, bấm Mở để xem hết.</i></pre>
    </div>
  </div>
</template>

<style scoped>
.xem {
  position: fixed;
  inset: 0;
  z-index: 40;
  background: #120e2ef2;
  color: #fff;
  display: flex;
  flex-direction: column;
  padding: 16px 22px 26px;
  gap: 12px;
}
header {
  display: flex;
  align-items: center;
  gap: 10px;
}
header b {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.wb,
.sec {
  background: #ffffff2b;
}
.wb:hover,
.sec:hover {
  background: #ffffff45;
  color: #fff;
}
.than {
  flex: 1;
  min-height: 0;
  display: grid;
  place-items: center;
  grid-template: minmax(0, 1fr) / minmax(0, 1fr);
}
.than > img,
video {
  max-width: 100%;
  max-height: 100%;
  min-height: 0;
  border-radius: 16px;
  object-fit: contain;
}
.svg {
  background: #fff;
  min-width: 40%;
}
audio {
  width: min(520px, 100%);
}
iframe {
  width: 100%;
  height: 100%;
  border: 0;
  border-radius: 14px;
  background: #fff;
}
pre {
  width: min(900px, 100%);
  height: 100%;
  overflow: auto;
  background: var(--dac);
  color: var(--ink);
  border-radius: 16px;
  padding: 18px 22px;
  font:
    14px/1.55 Consolas,
    monospace;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  user-select: text;
}
pre i {
  color: var(--soft);
}
.khong {
  width: min(420px, 100%);
  text-align: center;
  display: grid;
  gap: 18px;
  --nen-to: #ffffff24;
}
.khong :deep(.to-tep) {
  color: #fff;
}
.khong :deep(img:not(.app)) {
  max-height: 60vh;
  object-fit: contain;
}
</style>
