<script setup>
import { VE_THOAT, VE_WINDOWS, dungGiaoDienWindows, thoatNhipNgay } from '@/tinh-nang/menu/nguon.js'
import { dungLam } from '@/chung/lam.js'

const { loi, dangLam, lam } = dungLam()
</script>

<template>
  <div class="bf">
    <p>{{ VE_WINDOWS }}</p>
    <p>Báo thức và nhắc lịch vẫn chạy. Lịch và cài đặt không mất gì.</p>
    <button class="pri" :disabled="dangLam" @click="lam(dungGiaoDienWindows)">Dùng giao diện Windows</button>
  </div>
  <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
  <h3>Thoát hẳn</h3>
  <div class="bf">
    <p>{{ VE_THOAT }}</p>
    <button class="sec" :disabled="dangLam" @click="lam(thoatNhipNgay)">Thoát Nhịp Ngày</button>
  </div>
</template>

<style scoped>
.bf {
  align-items: flex-start;
  padding: 18px;
}
.bf p {
  max-width: 62ch;
}
h3 {
  font-size: 16px;
  font-weight: 800;
  margin-top: 6px;
}
</style>
