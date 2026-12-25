<script setup>
import { ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { coAnhNho, hinhTep, ngayChu } from './tep-gan-day.js'

defineProps({ ds: { type: Array, required: true } })
const emit = defineEmits(['mo'])
const hong = ref(new Set())
const anh = (t) => '/api/tep/anh-nho?duong=' + encodeURIComponent(t.duong)
</script>

<template>
  <div class="tep">
    <button v-for="t in ds" :key="t.duong" :title="t.duong" @click="emit('mo', t)">
      <img
        v-if="coAnhNho(t.ten) && !hong.has(t.duong)"
        alt=""
        draggable="false"
        :src="anh(t)"
        @error="hong.add(t.duong)"
      />
      <span v-else class="hinh"><Icon :ten="hinhTep(t.ten)" /></span>
      <span class="chu"
        ><b>{{ t.ten }}</b
        ><small>{{ ngayChu(t.sua) }}</small></span
      >
    </button>
    <p v-if="!ds.length">Chưa có tệp nào mở gần đây.</p>
  </div>
</template>

<style scoped>
.tep {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px;
}
button {
  display: flex;
  align-items: center;
  gap: 10px;
  text-align: left;
  padding: 5px 7px;
  border-radius: 15px;
  min-width: 0;
}
button:hover {
  background: var(--field);
}
img,
.hinh {
  width: 40px;
  height: 34px;
  flex: none;
  border-radius: 8px;
  object-fit: cover;
}
.hinh {
  display: grid;
  place-items: center;
  background: var(--field);
}
.chu {
  min-width: 0;
}
b {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
small,
p {
  color: var(--soft);
  font-size: 12.5px;
}
small {
  display: block;
}
p {
  grid-column: 1/-1;
  padding: 6px;
}
</style>
