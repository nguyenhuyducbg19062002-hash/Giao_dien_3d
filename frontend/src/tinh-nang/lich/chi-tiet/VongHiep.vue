<script setup>
import { computed } from 'vue'
import { mauLoai } from '../loai.js'
import { demHiep } from '../viec-va-bai.js'

const props = defineProps({ l: { type: Object, required: true }, ngay: { type: String, required: true } })
const dem = computed(() => demHiep(props.l, props.ngay))
</script>

<template>
  <div
    class="vong"
    :style="{ '--c': mauLoai('gym') }"
    role="img"
    :aria-label="`Xong ${dem.xong} trên ${dem.tong} hiệp`"
  >
    <svg viewBox="0 0 80 80" aria-hidden="true">
      <circle cx="40" cy="40" r="34" />
      <circle
        v-if="dem.xong"
        class="p"
        cx="40"
        cy="40"
        r="34"
        pathLength="1"
        :stroke-dasharray="dem.phan + ' 1'"
      />
    </svg>
    <b>{{ dem.xong }}/{{ dem.tong }}</b>
  </div>
</template>

<style scoped>
.vong {
  position: relative;
  width: 78px;
  height: 78px;
  flex: none;
}
svg {
  transform: rotate(-90deg);
}
circle {
  fill: none;
  stroke: color-mix(in srgb, var(--c) 20%, var(--base));
  stroke-width: 9;
}
.p {
  stroke: var(--c);
  stroke-linecap: round;
  transition: stroke-dasharray 0.3s var(--ease);
}
b {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  font-size: 17px;
  font-weight: 800;
}
</style>
