<script setup>
import { nextTick, ref, watch } from 'vue'
import { VIEC_NGUON, VIEC_NHIP_NGAY } from './nguon.js'

/* mo: đang hiện. Bấm việc nguy hiểm thì đổi sang câu hỏi lại ngay tại chỗ. */
const mo = defineModel('mo', { type: Boolean, required: true })
const emit = defineEmits(['lam'])
const hoi = ref(null)
const nutThoi = ref(null)
watch(mo, () => (hoi.value = null))

function chon(v) {
  if (!v.hoi) return lam(v)
  hoi.value = v
  nextTick(() => nutThoi.value.focus())
}
function lam(v) {
  mo.value = false
  emit('lam', v)
}
</script>

<template>
  <div v-if="mo" class="nguon" :role="hoi ? 'alertdialog' : 'menu'" :aria-label="hoi ? hoi.ten : 'Nguồn'">
    <template v-if="hoi">
      <h3>{{ hoi.ten }}?</h3>
      <p>{{ hoi.hoi }}</p>
      <div class="hai">
        <button ref="nutThoi" class="sec" @click="hoi = null">Thôi</button>
        <button class="pri" @click="lam(hoi)">{{ hoi.ten }}</button>
      </div>
    </template>
    <template v-else>
      <button v-for="v in VIEC_NGUON" :key="v.ten" role="menuitem" class="viec" @click="chon(v)">
        {{ v.ten }}
      </button>
      <hr />
      <button v-for="v in VIEC_NHIP_NGAY" :key="v.ten" role="menuitem" class="viec" @click="chon(v)">
        {{ v.ten }}
      </button>
    </template>
  </div>
</template>

<style scoped>
.nguon {
  position: absolute;
  right: 0;
  bottom: 50px;
  z-index: 2;
  display: grid;
  width: 230px;
  padding: 7px;
  border-radius: 20px;
  background: var(--dac);
  box-shadow:
    0 0 0 1px color-mix(in srgb, var(--soft) 35%, #0000),
    0 10px 24px #0d082a50;
}
.nguon[role='alertdialog'] {
  width: 330px;
  padding: 18px;
  gap: 10px;
}
.viec {
  padding: 7px 16px;
  border-radius: 12px;
  text-align: left;
}
.viec:hover,
.viec:focus-visible {
  background: var(--acc);
  color: var(--at);
}
hr {
  border: 0;
  height: 1px;
  margin: 6px 12px;
  background: color-mix(in srgb, var(--soft) 35%, #0000);
}
h3 {
  font-size: 18px;
  font-weight: 800;
}
p {
  color: var(--soft);
}
.hai {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 4px;
}
.hai .pri {
  padding: 9px 18px;
}
</style>
