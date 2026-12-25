<script setup>
import { onMounted, ref } from 'vue'

const props = defineProps({ hoi: { type: Object, required: true } })
const laNhap = props.hoi.nhap !== undefined
const chu = ref(props.hoi.nhap ?? '')
const o = ref(null)
const dongY = ref(null)
onMounted(() => {
  if (!laNhap) return dongY.value.focus()
  o.value.focus()
  o.value.setSelectionRange(0, props.hoi.boiDen ?? chu.value.length)
})
const xong = () => {
  if (!laNhap) props.hoi.xong(true)
  else if (chu.value.trim()) props.hoi.xong(chu.value)
}
</script>

<template>
  <div class="phu" @pointerdown.self="hoi.xong(null)" @keydown.stop @keydown.esc="hoi.xong(null)">
    <form role="dialog" aria-modal="true" :aria-label="hoi.tieuDe" @submit.prevent="xong">
      <b>{{ hoi.tieuDe }}</b>
      <p v-if="hoi.noiDung">{{ hoi.noiDung }}</p>
      <input
        v-if="laNhap"
        ref="o"
        v-model="chu"
        type="text"
        :aria-label="hoi.tieuDe"
        maxlength="255"
        spellcheck="false"
      />
      <div>
        <button type="button" class="sec" @click="hoi.xong(null)">Thôi</button>
        <button ref="dongY" class="pri" :disabled="laNhap && !chu.trim()">{{ hoi.nut }}</button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.phu {
  position: fixed;
  inset: 0;
  z-index: 50;
  background: #120e2e80;
  display: grid;
  place-items: center;
  padding: 20px;
}
form {
  width: min(400px, 100%);
  background: var(--dac);
  border-radius: 24px;
  padding: 22px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  box-shadow: 0 20px 60px #0d082a70;
}
b {
  font-size: 17px;
  font-weight: 800;
  overflow-wrap: anywhere;
}
p {
  color: var(--soft);
}
input {
  border: 0;
  border-radius: 14px;
  background: var(--field);
  padding: 11px 14px;
}
form > div {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
