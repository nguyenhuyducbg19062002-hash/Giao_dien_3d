<script setup>
import { moCuaSo } from '@/api.js'
import { moDaCai, moTimVaCai } from '@/tinh-nang/kho-ung-dung/cai-go.js'
import { dungLam } from '@/chung/lam.js'

const { loi, lam } = dungLam()
</script>

<template>
  <p>Cài, gỡ và cập nhật ứng dụng ngay trong Nhịp Ngày, không cần về giao diện Windows.</p>
  <div class="bf hang">
    <span><b>Ứng dụng đã cài</b><small>Xem, gỡ hoặc cập nhật</small></span>
    <button class="pri" @click="lam(moDaCai)">Mở</button>
  </div>
  <div class="bf hang">
    <span><b>Cài ứng dụng mới</b><small>Tìm theo tên, hoặc cài từ tệp đã tải</small></span>
    <button class="pri" @click="lam(moTimVaCai)">Tìm và cài</button>
  </div>
  <div class="bf hang">
    <span><b>Sắp xếp ứng dụng</b><small>Đổi nhóm, chọn ứng dụng nằm trên thanh ứng dụng</small></span>
    <button class="sec" @click="lam(() => moCuaSo('kho', { sapXep: true }))">Sắp xếp</button>
  </div>
  <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
</template>

<style scoped>
.hang {
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
}
small {
  display: block;
  color: var(--soft);
}
button {
  flex: none;
}
.pri {
  padding: 9px 20px;
}
</style>
