<script setup>
import { computed, ref, watch } from 'vue'
import Icon from '@/chung/Icon.vue'
import { congThang, oThang, tenThang, THU_NGAN, THU_TU, thangCua, tuanCua } from '../lich-thang.js'
import { cheDo, homNay, lichCua, namNay } from '../trang-thai.js'

/* Dùng ở cột trái (lon: to, tô đậm tuần đang xem) và để chọn ngày trong bảng chi tiết. */
const props = defineProps({
  ngay: { type: String, required: true },
  lon: { type: Boolean, default: false },
})
const emit = defineEmits(['chon'])
const thang = ref(thangCua(props.ngay))
watch(
  () => props.ngay,
  (n) => (thang.value = thangCua(n)),
)

const o = computed(() => oThang(thang.value))
const tuan = computed(() => (props.lon && cheDo.value === 'tuan' ? tuanCua(props.ngay) : []))
const cham = computed(() => new Set(props.lon ? o.value.ngay.filter((n) => lichCua(n).length) : []))
</script>

<template>
  <section class="lich-thang">
    <div class="dau">
      <h2 :class="{ lon }">{{ tenThang(thang, namNay) }}</h2>
      <button
        class="wb lui"
        aria-label="Tháng trước"
        title="Tháng trước"
        @click="thang = congThang(thang, -1)"
      >
        <Icon ten="chevron-right" />
      </button>
      <button class="wb" aria-label="Tháng sau" title="Tháng sau" @click="thang = congThang(thang, 1)">
        <Icon ten="chevron-right" />
      </button>
    </div>
    <div class="o">
      <span v-for="t in THU_TU" :key="t">{{ THU_NGAN[t] }}</span>
      <button
        v-for="(n, i) in o.ngay"
        :key="n"
        :style="i ? null : { gridColumnStart: o.trong + 1 }"
        :class="{ tuan: tuan.includes(n), nay: n === homNay, chon: n === ngay, cham: cham.has(n) }"
        :aria-current="n === homNay ? 'date' : null"
        :aria-pressed="n === ngay"
        :aria-label="'Ngày ' + (i + 1) + (cham.has(n) ? ', có lịch' : '')"
        @click="emit('chon', n)"
      >
        {{ i + 1 }}
      </button>
    </div>
  </section>
</template>

<style scoped>
.dau {
  display: flex;
  align-items: center;
  gap: 4px;
  margin: 0 0 8px;
}
.lich-thang .dau h2 {
  flex: 1;
  margin: 0;
  font-size: 15px;
  font-weight: 800;
}
.lich-thang .dau h2.lon {
  font-size: 21px;
}
.wb {
  width: 28px;
  height: 28px;
  background: none;
}
.wb:hover {
  background: var(--field);
  color: var(--ink);
}
.lui .i {
  rotate: 180deg;
}
.o {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  font-size: 13px;
  row-gap: 1px;
}
.o > * {
  position: relative;
  height: 28px;
  display: grid;
  place-items: center;
  border-radius: 14px;
}
.o span {
  color: var(--soft);
}
.o button:hover {
  background: var(--field);
}
.o .tuan {
  font-weight: 800;
  background: var(--panel);
}
.o .nay {
  font-weight: 800;
  box-shadow: inset 0 0 0 2px var(--sun);
}
.o .chon,
.o .chon:hover {
  font-weight: 800;
  background: var(--acc);
  color: var(--at);
}
.cham:after {
  content: '';
  position: absolute;
  bottom: 2px;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.6;
}
</style>
