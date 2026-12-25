<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import OTep from './OTep.vue'
import { cuonToi, oNhin, soCotVua } from './o-nhin.js'

const props = defineProps({
  ds: { type: Array, required: true },
  luoi: { type: Boolean, required: true },
  tt: { type: Object, required: true },
  daCat: { type: Set, required: true },
  nhan: { type: String, default: '' },
  keoDuoc: { type: Boolean, required: true },
  loiNhan: { type: String, required: true },
})
const emit = defineEmits(['bam', 'mo', 'menu', 'keo', 'keo-qua', 'keo-ra', 'tha'])

const KHE = 8
const khung = ref(null)
const rong = ref(600)
const cao = ref(400)
const cuon = ref(0)
const cot = computed(() => (props.luoi ? soCotVua(rong.value, 128, KHE) : 1))
const caoHang = computed(() => (props.luoi ? 158 + KHE : 48))
const nhin = computed(() =>
  oNhin({ tong: props.ds.length, cot: cot.value, caoHang: caoHang.value, cuon: cuon.value, cao: cao.value }),
)
const dangVe = computed(() => props.ds.slice(nhin.value.tu, nhin.value.den))
const lop = computed(() => ({
  gridTemplateColumns: `repeat(${cot.value}, minmax(0, 1fr))`,
  gridAutoRows: caoHang.value + 'px',
}))

let doCo
onMounted(() => {
  doCo = new ResizeObserver(([e]) => {
    rong.value = e.contentRect.width
    cao.value = e.contentRect.height
  })
  doCo.observe(khung.value)
  khung.value.focus()
})
onBeforeUnmount(() => doCo.disconnect())
watch(
  () => props.luoi,
  () => (khung.value.scrollTop = 0),
)

const viTri = (v) => {
  const o = v.target.closest('[data-i]')
  return o ? Number(o.dataset.i) : -1
}
function keo(v) {
  const i = viTri(v)
  if (i < 0 || !props.keoDuoc) return v.preventDefault()
  emit('keo', i, v)
}
defineExpose({
  cot,
  hangMotTrang: computed(() => Math.max(1, Math.floor(cao.value / caoHang.value))),
  veDau: () => (khung.value.scrollTop = 0),
  layPhim: () => khung.value.focus({ preventScroll: true }),
  thay(i) {
    const moi = cuonToi(i, {
      cot: cot.value,
      caoHang: caoHang.value,
      cuon: khung.value.scrollTop,
      cao: cao.value,
    })
    khung.value.scrollTop = moi
  },
  /** Chỗ mở menu khi gọi bằng bàn phím. */
  gocCua(i) {
    const k = khung.value.getBoundingClientRect()
    if (i < 0) return { x: k.left + 40, y: k.top + 40 }
    const rongCot = rong.value / cot.value
    return {
      x: k.left + (i % cot.value) * rongCot + Math.min(60, rongCot / 2),
      y: k.top + Math.floor(i / cot.value) * caoHang.value - khung.value.scrollTop + 40,
    }
  },
})
</script>

<template>
  <div
    ref="khung"
    class="khung"
    :class="{ nhan: nhan === 'khung' }"
    role="listbox"
    aria-label="Tệp"
    aria-multiselectable="true"
    tabindex="0"
    @scroll.passive="cuon = khung.scrollTop"
    @click="emit('bam', viTri($event), $event)"
    @dblclick="viTri($event) >= 0 && emit('mo', viTri($event))"
    @contextmenu.prevent.stop="emit('menu', viTri($event), $event)"
    @dragstart="keo"
    @dragover="emit('keo-qua', viTri($event), $event)"
    @dragleave="khung.contains($event.relatedTarget) || emit('keo-ra')"
    @drop.prevent.stop="emit('tha', viTri($event), $event)"
  >
    <p v-if="!ds.length" class="tr">{{ loiNhan }}</p>
    <div v-else class="het" :style="{ height: nhin.caoTong + 'px' }">
      <div class="lop" :style="{ ...lop, translate: '0 ' + nhin.dem + 'px' }">
        <OTep
          v-for="(m, k) in dangVe"
          :key="m.duong"
          :data-i="nhin.tu + k"
          :draggable="keoDuoc"
          :muc="m"
          :luoi="luoi"
          :chon="tt.chon.has(m.duong)"
          :dung="tt.tieu === m.duong"
          :mo="daCat.has(m.duong)"
          :nhan="nhan === m.duong"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.khung {
  flex: 1;
  min-height: 0;
  overflow: auto;
  scrollbar-width: thin;
  padding: 3px;
  outline: none;
  border-radius: 18px;
}
.khung.nhan {
  box-shadow: inset 0 0 0 2.5px var(--acc);
}
.het {
  overflow: hidden;
}
.lop {
  display: grid;
  column-gap: 8px;
}
</style>
