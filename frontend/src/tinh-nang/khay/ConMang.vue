<script setup>
import Icon from '@/chung/Icon.vue'
import { may, mo } from './trang-thai.js'
import TrangCon from './TrangCon.vue'

defineEmits(['ve'])
const MANG = {
  day: ['ethernet-port', 'Đang kết nối bằng dây'],
  wifi: ['wifi', 'Đang kết nối Wi-Fi'],
  khong: ['globe', 'Chưa nối mạng nào'],
}
</script>

<template>
  <TrangCon ten="Mạng" trang="network-status" @ve="$emit('ve')">
    <div v-if="may" class="kr">
      <span class="bi"><Icon :ten="MANG[may.mang][0]" /></span>
      <div>
        <b>{{ may.tenMang ?? 'Không có mạng' }}</b><small>{{ MANG[may.mang][1] }}</small>
      </div>
    </div>
    <button class="kr nut" @click="mo('ms-availablenetworks:')">
      <span class="bi"><Icon ten="wifi" /></span>
      <div><b>Chọn mạng Wi-Fi</b><small>Mở danh sách Wi-Fi của Windows</small></div>
    </button>
  </TrangCon>
</template>

<style scoped src="./khay.css"></style>
<style scoped src="./dong-bam.css"></style>
