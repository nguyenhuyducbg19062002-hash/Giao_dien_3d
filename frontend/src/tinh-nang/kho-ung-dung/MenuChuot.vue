<script setup>
import { computed, onMounted, ref } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { boGhim, ghim } from '@/chung/ung-dung.js'
import { cuaWindows } from './moi.js'

/* Menu chuột phải của một ứng dụng. x, y: chỗ bấm chuột; menu tự lùi vào cho khỏi tràn cửa sổ. */
const props = defineProps({
  ungDung: { type: Object, required: true },
  x: { type: Number, required: true },
  y: { type: Number, required: true },
})
const emit = defineEmits(['mo', 'go', 'dong'])
const goc = ref(null)
const cho = ref({ left: props.x + 'px', top: props.y + 'px' })
const daGhim = computed(() => cauHinh.dock.includes(props.ungDung.id))

function xepCho() {
  const { offsetWidth: w, offsetHeight: h } = goc.value
  cho.value = {
    left: Math.max(8, Math.min(props.x, innerWidth - w - 8)) + 'px',
    top: Math.max(8, Math.min(props.y, innerHeight - h - 8)) + 'px',
  }
}
function doiGhim() {
  if (daGhim.value) boGhim(props.ungDung.id)
  else ghim(props.ungDung.id)
  emit('dong')
}
onMounted(xepCho)
</script>

<template>
  <div
    ref="goc"
    class="menu-chuot"
    :style="cho"
    role="menu"
    :aria-label="ungDung.ten"
    @click.stop
    @contextmenu.prevent.stop
  >
    <b>{{ ungDung.ten }}</b>
    <button role="menuitem" @click="emit('mo', ungDung)">Mở</button>
    <button role="menuitem" @click="doiGhim">
      {{ daGhim ? 'Bỏ ghim khỏi thanh ứng dụng' : 'Ghim vào thanh ứng dụng' }}
    </button>
    <button v-if="cuaWindows(ungDung)" role="menuitem" @click="emit('go', ungDung)">Gỡ cài đặt</button>
  </div>
</template>

<style scoped>
.menu-chuot {
  position: fixed;
  z-index: 5;
  display: grid;
  width: 250px;
  padding: 7px;
  border-radius: 18px;
  color: var(--ink);
  background: var(--dac);
  box-shadow:
    0 0 0 1px color-mix(in srgb, var(--soft) 35%, #0000),
    0 10px 24px #0d082a50;
}
b {
  padding: 5px 14px;
  font-size: 13px;
  color: var(--soft);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
[role='menuitem'] {
  padding: 7px 14px;
  border-radius: 12px;
  text-align: left;
}
[role='menuitem']:hover,
[role='menuitem']:focus-visible {
  background: var(--acc);
  color: var(--at);
}
</style>
