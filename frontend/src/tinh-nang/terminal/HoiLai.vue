<script setup>
import { onMounted, useTemplateRef } from 'vue'

defineProps({ hoi: { type: Object, required: true } })
defineEmits(['dong-y', 'thoi'])
const thoi = useTemplateRef('thoi')
onMounted(() => thoi.value.focus())
</script>

<template>
  <section role="alertdialog" aria-labelledby="hoi-ly-do" @keydown.esc="$emit('thoi')">
    <b id="hoi-ly-do">{{ hoi.lyDo }}</b>
    <code>{{ hoi.lenh }}</code>
    <div>
      <button ref="thoi" @click="$emit('thoi')">Không chạy</button>
      <button class="van" @click="$emit('dong-y')">Vẫn chạy</button>
    </div>
  </section>
</template>

<style scoped>
section {
  margin: 0 20px 6px;
  padding: 14px 18px;
  border-radius: 18px;
  background: #ffffff1c;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
code {
  font:
    500 14px/1.5 'Cascadia Mono',
    Consolas,
    monospace;
  color: #d9d3ee;
  max-height: 90px;
  overflow: auto;
  overflow-wrap: anywhere;
}
div {
  display: flex;
  gap: 8px;
}
button {
  padding: 8px 18px;
  border-radius: 99px;
  background: #ffffff2b;
  font-weight: 800;
}
button:hover {
  background: #ffffff45;
}
.van {
  background: #ff9d9d;
  color: #3a0d12;
}
.van:hover {
  background: #ffbcbc;
}
</style>
