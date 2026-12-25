<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import { chuDung, dangLam } from './loc.js'
import { boKhoiBang, dungViec, viec } from './viec.js'

const HINH = { xong: 'shield-check', loi: 'shield-alert', huy: 'x', 'chua-ro': 'shield-alert' }
const chay = computed(() => viec.value.some(dangLam))
const donBang = () => (viec.value = viec.value.filter(dangLam))
</script>

<template>
  <section v-if="viec.length" class="bang" aria-label="Việc đang làm" aria-live="polite">
    <div class="tua">
      <b>{{ chay ? 'Đang làm' : 'Vừa xong' }}</b>
      <button v-if="!chay && viec.length > 1" class="mo" @click="donBang">Dọn hết</button>
    </div>
    <ul>
      <li v-for="v in viec" :key="v.viec" :class="v.trangThai">
        <span v-if="v.trangThai === 'dang-chay'" class="xoay" />
        <Icon v-else :ten="HINH[v.trangThai] ?? 'layers'" />
        <span class="chu">{{ v.trangThai === 'cho' ? v.ten + ': ' + v.chu.toLowerCase() : v.chu }}</span>
        <button v-if="dangLam(v) && v.dungDuoc" class="sec" @click="dungViec(v)">{{ chuDung(v) }}</button>
        <button v-else-if="!dangLam(v)" class="wb" aria-label="Bỏ khỏi bảng" @click="boKhoiBang(v)">
          <Icon ten="x" />
        </button>
        <span v-if="v.trangThai === 'dang-chay'" class="vach" />
      </li>
    </ul>
  </section>
</template>

<style scoped>
.bang {
  max-width: 1056px;
  margin: 0 22px 18px;
  padding: 12px 16px;
  border-radius: 22px;
  background: var(--field);
}
.tua {
  display: flex;
  justify-content: space-between;
}
.mo {
  color: var(--soft);
}
ul {
  margin: 0;
  padding: 0;
  list-style: none;
  max-height: 152px;
  overflow: auto;
  scrollbar-width: thin;
}
li {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 46px;
  padding: 6px 0;
}
.cho {
  color: var(--soft);
}
.chu {
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
}
.sec {
  background: var(--dac);
  padding: 6px 14px;
  color: var(--ink);
}
.wb {
  background: var(--dac);
  flex: none;
}
.xoay {
  width: 18px;
  height: 18px;
  margin: 1px;
  border-radius: 50%;
  border: 3px solid var(--acc);
  border-right-color: #0000;
  animation: xoay 0.9s linear infinite;
  flex: none;
}
.vach {
  position: absolute;
  inset: auto 0 0;
  height: 3px;
  border-radius: 3px;
  background: linear-gradient(90deg, #0000, var(--acc), #0000) 0 0/40% 100% no-repeat;
  animation: chay 1.6s linear infinite;
}
@keyframes xoay {
  to {
    rotate: 1turn;
  }
}
@keyframes chay {
  from {
    background-position: -70% 0;
  }
  to {
    background-position: 170% 0;
  }
}
@media (prefers-reduced-motion: reduce) {
  .vach,
  .xoay {
    animation-duration: 6s;
  }
}
@media (max-width: 700px) {
  .bang {
    margin: 0 12px 12px;
  }
}
</style>
