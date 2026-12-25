<script setup>
import OUngDung from '@/chung/OUngDung.vue'
import { moUngDung, timUngDung } from '@/chung/ung-dung.js'

const ds = ['file', 'lich', 'rac'].map(timUngDung)
</script>

<template>
  <nav class="bieu-tuong" aria-label="Biểu tượng màn hình">
    <button v-for="a in ds" :key="a.id" @click="moUngDung(a)"><OUngDung :ung-dung="a" />{{ a.ten }}</button>
  </nav>
</template>

<style scoped>
.bieu-tuong {
  position: absolute;
  left: 20px;
  top: 54px;
  display: grid;
  gap: 18px;
  color: var(--wt);
  text-shadow: var(--ws);
  font-size: 13px;
}
button {
  width: 78px;
  text-shadow: inherit;
  border-radius: 14px;
}
button :deep(.ai) {
  margin: 0 auto 5px;
}
[data-dock='trai'] .bieu-tuong {
  left: 116px;
}
[data-icon='phai'] .bieu-tuong {
  left: auto;
  right: 20px;
}
[data-icon='phai'][data-dock='phai'] .bieu-tuong {
  right: 116px;
}
[data-icon='an'] .bieu-tuong {
  display: none;
}
</style>
