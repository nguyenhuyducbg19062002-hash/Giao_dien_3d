<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import HopHoi from './HopHoi.vue'
import { chuKyChu, coChu, ngayChu } from './loc.js'
import { taoViec } from './viec.js'

const props = defineProps({
  tep: { type: Object, required: true },
  chuKy: { type: Object, default: null },
  hoi: { type: Boolean, default: false },
})
const emit = defineEmits(['hoi', 'thoi'])

const tin = computed(() => props.chuKy?.trangThai === 'hop-le')
const phu = computed(() => [coChu(props.tep.kb), ngayChu(props.tep.ngay)].filter(Boolean).join(', '))
function mo() {
  emit('thoi')
  taoViec('mo-tep', { duong: props.tep.duong })
}
</script>

<template>
  <li class="dong" :class="{ 'mo-hoi': hoi }">
    <span class="bi" :class="{ la: chuKy && !tin }">
      <Icon :ten="chuKy ? (tin ? 'shield-check' : 'shield-alert') : 'file'" />
    </span>
    <span class="ten">
      <b>{{ tep.ten }}</b>
      <span class="mo">{{ chuKyChu(chuKy) }}</span>
      <span v-if="phu" class="mo">{{ phu }}</span>
    </span>
    <button v-if="!hoi" class="sec" :aria-label="'Mở ' + tep.ten" @click="emit('hoi')">Mở</button>
    <HopHoi v-else dong-y="Mở để cài" @chon="mo" @bo="emit('thoi')">
      <b>Mở {{ tep.ten }}?</b>
      <span>{{ chuKyChu(chuKy) }}.</span>
      <span v-if="chuKy && !tin">Chỉ mở khi bạn tự tải tệp này từ trang chính thức của hãng.</span>
      <span class="mo">Nếu Windows hiện cảnh báo, hãy đọc kỹ trước khi cho chạy.</span>
    </HopHoi>
  </li>
</template>

<style scoped src="./the.css"></style>
<style scoped>
.la {
  background: #f3b04d;
  color: #34305a;
}
</style>
