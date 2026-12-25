<script setup>
import { nextTick, ref, watch } from 'vue'
import { cauHoi, traLoi } from '../hanh-dong.js'

const nutDau = ref(null)
const hop = ref(null)
watch(cauHoi, (h) => h && nextTick(() => nutDau.value?.focus()))

/* Giữ Tab trong hộp. */
function vong(v) {
  const nut = [...hop.value.getElementsByTagName('button')]
  const toi = nut.indexOf(document.activeElement) + (v.shiftKey ? -1 : 1)
  nut.at(toi % nut.length).focus()
}
</script>

<template>
  <div
    v-if="cauHoi"
    class="phu"
    @pointerdown.self="traLoi()"
    @keydown.esc.stop="traLoi()"
    @keydown.tab.prevent="vong"
  >
    <div ref="hop" class="hop" role="alertdialog" aria-modal="true" aria-labelledby="cau-hoi-lap">
      <p id="cau-hoi-lap">{{ cauHoi.cau }}</p>
      <button ref="nutDau" class="pri" @click="traLoi('mot')">Chỉ ngày này</button>
      <button v-if="cauHoi.tatCa" class="sec" @click="traLoi('tatCa')">Tất cả các lần</button>
      <button class="thoi" @click="traLoi()">Thôi</button>
    </div>
  </div>
</template>

<style scoped>
.phu {
  position: absolute;
  inset: 0;
  z-index: 50;
  display: grid;
  place-items: center;
  padding: 16px;
  background: #17183b59;
}
.hop {
  width: min(340px, 100%);
  display: grid;
  gap: 8px;
  padding: 22px;
  border-radius: 28px;
  background: var(--dac);
}
p {
  font-size: 17px;
  font-weight: 700;
  margin-bottom: 8px;
  overflow-wrap: anywhere;
}
.sec {
  justify-content: center;
  padding: 11px;
  font-weight: 700;
  background: color-mix(in srgb, var(--ink) 9%, #0000);
}
.thoi {
  padding: 9px;
  border-radius: 99px;
  color: var(--soft);
  font-weight: 700;
}
.thoi:hover {
  color: var(--ink);
}
</style>
