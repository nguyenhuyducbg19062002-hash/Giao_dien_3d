<script setup>
import { computed, ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { batNghi, thoiNghi } from '../dem-nghi.js'
import { sua } from '../kho-lich.js'
import { mauLoai } from '../loai.js'
import { batHiep, hiepDaXong, themHiep, tomTatBai } from '../viec-va-bai.js'
import SuaBai from './SuaBai.vue'

const props = defineProps({
  l: { type: Object, required: true },
  ngay: { type: String, required: true },
  so: { type: Number, required: true },
  nay: { type: Boolean, default: false },
})
const dangSua = ref(false)
const bai = computed(() => props.l.baiTap[props.so])
const xong = (j) => hiepDaXong(props.l, props.ngay, props.so, j)
function bam(j) {
  if (xong(j)) thoiNghi()
  else batNghi(bai.value.nghi || 0)
  sua(props.l.id, (x) => batHiep(x, props.ngay, props.so, j))
}
</script>

<template>
  <div class="bai" :class="{ nay: nay || dangSua }" :style="{ '--c': mauLoai('gym') }">
    <SuaBai v-if="dangSua" :l="l" :so="so" @xong="dangSua = false" />
    <template v-else>
      <div class="dau">
        <b>{{ bai.ten }}</b>
        <button class="sua" :aria-label="'Sửa ' + bai.ten" @click="dangSua = true">Sửa</button>
      </div>
      <small>{{ tomTatBai(bai) }}</small>
      <div class="hiep">
        <button
          v-for="(h, j) in bai.hiep"
          :key="j"
          :class="{ d: xong(j) }"
          :aria-pressed="xong(j)"
          :aria-label="'Hiệp ' + (j + 1) + ', ' + h"
          :title="h"
          @click="bam(j)"
        >
          <Icon v-if="xong(j)" ten="check" /><template v-else>{{ j + 1 }}</template>
        </button>
        <button
          class="them"
          aria-label="Thêm hiệp"
          title="Thêm hiệp"
          @click="sua(l.id, (x) => themHiep(x, so))"
        >
          <Icon ten="plus" />
        </button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.bai {
  padding: 10px 12px;
  border-radius: 20px;
  margin: 0 -4px 2px;
}
.nay {
  background: var(--field);
}
.dau {
  display: flex;
  align-items: baseline;
  gap: 8px;
}
b {
  flex: 1;
  min-width: 0;
  font-weight: 800;
  overflow-wrap: anywhere;
}
.sua {
  color: var(--soft);
  font-size: 13px;
  font-weight: 700;
  padding: 1px 6px;
  border-radius: 8px;
}
.sua:hover {
  color: var(--ink);
  text-decoration: underline;
}
small {
  display: block;
  color: var(--soft);
  font-size: 13px;
}
.hiep {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 8px;
}
.hiep button {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-weight: 800;
  background: color-mix(in srgb, var(--c) 17%, var(--base));
  transition:
    scale 0.14s var(--ease),
    background 0.18s;
}
.hiep button:active {
  scale: 0.95;
}
.hiep .d {
  background: var(--c);
  color: var(--base);
}
.hiep .them {
  background: none;
  color: var(--soft);
}
.hiep .them:hover {
  background: var(--field);
}
</style>
