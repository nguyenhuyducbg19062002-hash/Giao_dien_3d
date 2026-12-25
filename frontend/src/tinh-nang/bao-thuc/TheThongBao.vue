<script setup>
import { onUnmounted } from 'vue'
import Icon from '@/chung/Icon.vue'

defineProps({ the: { type: Object, required: true } })
const emit = defineEmits(['het', 'xong', 'sau'])

const HIEN = 9000
const SAU_KHI_RE = 4000
let hen
const giu = () => clearTimeout(hen)
function dem(ms) {
  giu()
  hen = setTimeout(() => emit('het'), ms)
}
dem(HIEN)
onUnmounted(giu)
</script>

<template>
  <article role="status" @pointerenter="giu" @pointerleave="dem(SAU_KHI_RE)">
    <span class="bi"><Icon :ten="the.hinh" /></span>
    <div>
      <b>{{ the.ten }}</b>
      <p>{{ the.noiDung }}</p>
    </div>
    <div class="nut">
      <button @click="emit('xong')">Xong</button>
      <button @click="emit('sau')">Nhắc lại sau 10 phút</button>
    </div>
  </article>
</template>

<style scoped>
article {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 10px 12px;
  padding: 13px 14px;
  border-radius: 22px;
  background: var(--dac);
  border: 1px solid var(--field);
  overflow-wrap: anywhere;
}
b,
p {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
p {
  color: var(--soft);
  font-size: 13px;
}
.nut {
  grid-column: 1/-1;
  display: flex;
  gap: 7px;
}
.nut button {
  flex: 1;
  padding: 7px;
  border-radius: 99px;
  background: var(--field);
}
.nut button:hover {
  background: var(--acc);
  color: var(--at);
}
</style>
