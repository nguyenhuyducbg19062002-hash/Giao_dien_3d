<script setup>
import { coChu } from './loai-tep.js'

defineProps({
  bao: { type: Object, required: true },
  viec: { type: Array, required: true },
})
const emit = defineEmits(['lam', 'huy'])
const phan = (v) => (v.tong ? Math.min(100, (v.xong / v.tong) * 100) : 0)
</script>

<template>
  <div class="duoi">
    <div v-for="v in viec" :key="v.id" class="viec">
      <span>{{ v.chuyen ? 'Đang chuyển' : 'Đang chép' }} {{ v.ten }}</span>
      <small>{{ coChu(v.xong) }} / {{ coChu(v.tong) }}</small>
      <button @click="emit('huy', v.id)">Dừng</button>
      <progress max="100" :value="phan(v)" aria-label="Tiến độ"></progress>
    </div>
    <div v-if="bao.chu" class="bao" role="status">
      <span>{{ bao.chu }}</span>
      <button v-if="bao.nut" @click="emit('lam')">{{ bao.nut }}</button>
    </div>
  </div>
</template>

<style scoped>
.duoi {
  position: fixed;
  z-index: 60;
  left: 50%;
  bottom: 22px;
  translate: -50%;
  width: max-content;
  max-width: calc(100% - 32px);
  display: grid;
  justify-items: center;
  gap: 8px;
  pointer-events: none;
}
.bao,
.viec {
  pointer-events: auto;
  background: #2b2a4c;
  color: #fff;
  border-radius: 24px;
  padding: 10px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  max-width: 100%;
  overflow-wrap: anywhere;
}
.bao {
  box-shadow: 0 0 0 1px #ffffff2b;
}
button {
  flex: none;
  font-weight: 800;
  padding: 4px 12px;
  border-radius: 99px;
  background: #ffffff2b;
}
button:hover {
  background: #ffffff45;
}
.viec {
  display: grid;
  grid-template-columns: 1fr auto auto;
  width: 420px;
}
.viec span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.viec small {
  opacity: 0.8;
}
progress {
  grid-column: 1/-1;
  width: 100%;
  height: 7px;
  appearance: none;
  border: 0;
}
progress::-webkit-progress-bar {
  background: #ffffff2b;
  border-radius: 9px;
}
progress::-webkit-progress-value {
  background: #ffc24a;
  border-radius: 9px;
}
</style>
