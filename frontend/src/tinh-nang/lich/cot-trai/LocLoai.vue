<script setup>
import Icon from '@/chung/Icon.vue'
import { LOAI_LICH } from '../du-lieu.js'
import { mauLoai } from '../loai.js'
import { anLoai, batLoai } from '../trang-thai.js'
</script>

<template>
  <section>
    <h2>Hiển thị</h2>
    <div class="cac-loai">
      <label v-for="(l, k) in LOAI_LICH" :key="k" :style="{ '--c': mauLoai(k) }">
        <input type="checkbox" :checked="!anLoai.has(k)" @change="batLoai(k)" /><Icon :ten="l.hinh" />{{
          l.ten
        }}
      </label>
    </div>
  </section>
</template>

<style scoped>
.cac-loai {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
label {
  position: relative;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 11px 5px 8px;
  border-radius: 99px;
  font-weight: 600;
  font-size: 13.5px;
  color: var(--soft);
  text-decoration: line-through;
  cursor: pointer;
}
label .i {
  width: 16px;
  height: 16px;
}
input {
  position: absolute;
  opacity: 0;
  width: 1px;
  height: 1px;
}
label:has(:checked) {
  background: var(--field);
  color: var(--ink);
  text-decoration: none;
}
label:has(:checked) .i {
  color: var(--c);
}
label:has(:focus-visible) {
  outline: 3px solid var(--sun);
}
</style>
