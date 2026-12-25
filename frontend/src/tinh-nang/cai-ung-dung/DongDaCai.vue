<script setup>
import { computed } from 'vue'
import BieuTuongApp from './BieuTuongApp.vue'
import HopHoi from './HopHoi.vue'
import { coChu, ngayChu, viecCua } from './loc.js'
import { taoViec, viec } from './viec.js'

const props = defineProps({ app: { type: Object, required: true }, hoi: { type: Boolean, default: false } })
const emit = defineEmits(['hoi', 'thoi'])

const dangGo = computed(() => viecCua(viec.value, props.app.id))
const phu = computed(() => [props.app.hang, props.app.phienBan].filter(Boolean).join(', '))
function go() {
  emit('thoi')
  taoViec('go', { id: props.app.id })
}
</script>

<template>
  <li class="dong" :class="{ 'mo-hoi': hoi }">
    <BieuTuongApp :id="app.id" />
    <span class="ten">
      <b>{{ app.ten }}</b>
      <span class="mo">{{ phu }}</span>
    </span>
    <span class="so mo">
      <span>{{ coChu(app.kb) }}</span>
      <span>{{ ngayChu(app.ngay) }}</span>
    </span>
    <button v-if="!hoi" class="sec" :disabled="!!dangGo" :aria-label="'Gỡ ' + app.ten" @click="emit('hoi')">
      {{ dangGo ? 'Đang gỡ' : 'Gỡ' }}
    </button>
    <HopHoi v-else :dong-y="app.khongGo ? '' : 'Gỡ khỏi máy'" @chon="go" @bo="emit('thoi')">
      <span v-if="app.khongGo">{{ app.khongGo }}</span>
      <template v-else>
        <b>Gỡ {{ app.ten }} khỏi máy?</b>
        <span v-if="app.canhBao" class="canh">{{ app.canhBao }}</span>
        <span class="mo">Dữ liệu riêng của ứng dụng có thể mất theo.</span>
      </template>
    </HopHoi>
  </li>
</template>

<style scoped src="./the.css"></style>
<style scoped>
.so {
  display: grid;
  text-align: right;
  white-space: nowrap;
}
.canh {
  padding: 8px 12px;
  border-radius: 12px;
  background: color-mix(in srgb, #f3b04d 26%, var(--dac));
}
@media (max-width: 520px) {
  .so {
    display: none;
  }
}
</style>
