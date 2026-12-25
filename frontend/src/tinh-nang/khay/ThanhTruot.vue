<script setup>
import { onUnmounted, ref, watch } from 'vue'
import Icon from '@/chung/Icon.vue'

/* Khi đang kéo thì tin cũ từ Java không được giật thanh trượt về chỗ cũ. */
const props = defineProps({
  hinh: { type: String, required: true },
  ten: { type: String, required: true },
  muc: { type: Number, required: true },
  nut: { type: String, default: '' },
  nhat: { type: Boolean, default: false },
})
const emit = defineEmits(['doi', 'bam'])
const nay = ref(props.muc)
let dangKeo = 0

watch(
  () => props.muc,
  (v) => {
    if (!dangKeo) nay.value = v
  },
)

function keo(e) {
  nay.value = Number(e.target.value)
  clearTimeout(dangKeo)
  dangKeo = setTimeout(() => {
    dangKeo = 0
    nay.value = props.muc
  }, 900)
  emit('doi', nay.value)
}
onUnmounted(() => clearTimeout(dangKeo))
</script>

<template>
  <div class="ka" :class="{ nhat }">
    <button v-if="nut" class="kj" :aria-label="nut" :title="nut" @click="emit('bam')">
      <Icon :ten="hinh" />
    </button>
    <span v-else class="kj"><Icon :ten="hinh" /></span>
    <label class="kn">
      <span>{{ ten }}</span>
      <input type="range" min="0" max="100" :value="nay" :aria-label="ten" @input="keo" />
    </label>
    <b>{{ nay }}%</b>
  </div>
</template>

<style scoped>
.ka {
  display: flex;
  align-items: center;
  gap: 10px;
}
.kj {
  width: 34px;
  height: 34px;
  flex: none;
  display: grid;
  place-items: center;
  border-radius: 12px;
  background: var(--panel);
}
button.kj:hover {
  background: var(--acc);
  color: var(--at);
}
.nhat .kj:not(:hover) {
  background: var(--field);
}
.kn {
  flex: 1;
  min-width: 0;
  font-size: 12.5px;
  color: var(--soft);
}
.kn span {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.kn input {
  display: block;
  width: 100%;
  margin: 3px 0 0;
  accent-color: var(--acc);
  cursor: pointer;
}
.ka > b {
  width: 44px;
  text-align: right;
}
</style>
