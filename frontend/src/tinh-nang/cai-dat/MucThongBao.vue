<script setup>
import { moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import CongTac from './CongTac.vue'

const TRUOC = [
  [-1, 'Không nhắc'],
  [0, 'Đúng giờ'],
  [5, '5 phút'],
  [10, '10 phút'],
  [15, '15 phút'],
  [30, '30 phút'],
  [60, '1 giờ'],
]
</script>

<template>
  <CongTac
    ten="Không làm phiền"
    mo-ta="Không hiện thông báo của Nhịp Ngày, báo thức vẫn reo"
    :model-value="cauHinh.thongBao.imLang"
    @update:model-value="(v) => dat('thongBao', { imLang: v })"
  />
  <div class="bf">
    <label class="r2">
      <span>Nhắc trước lịch</span>
      <select :value="cauHinh.thongBao.truoc" @change="dat('thongBao', { truoc: +$event.target.value })">
        <option v-for="[v, chu] in TRUOC" :key="v" :value="v">{{ chu }}</option>
      </select>
    </label>
  </div>
  <button class="pri" @click="moCuaSo('bao-thuc')">Đặt báo thức, nhắc nhở</button>
</template>
