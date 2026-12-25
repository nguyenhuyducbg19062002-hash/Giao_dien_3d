<script setup>
import { computed } from 'vue'
import { moLienKet } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { anhNho } from './anh-nho.js'
import HinhBoCuc from './HinhBoCuc.vue'

const anh = computed(() => anhNho(timGiaoDien(cauHinh.giaoDien.nen)))
</script>

<template>
  <div class="hai">
    <figure>
      <img alt="" :src="anh" />
      <figcaption>Màn hình phụ</figcaption>
    </figure>
    <figure>
      <img alt="" :src="anh" />
      <HinhBoCuc :bo="cauHinh.boCuc" trong-suot class="chong" />
      <figcaption>Màn hình chính</figcaption>
    </figure>
  </div>
  <p>
    Cả hai màn hình dùng chung một giao diện. Thanh ứng dụng, giờ và lịch nằm ở màn hình chính. Cắm thêm hoặc
    rút màn hình thì Nhịp Ngày tự sắp lại.
  </p>
  <button class="sec" @click="moLienKet('ms-settings:display')">Chọn màn hình chính trong Windows</button>
</template>

<style scoped>
.hai {
  display: flex;
  gap: 14px;
  max-width: 620px;
}
figure {
  flex: 1;
  position: relative;
  margin: 0;
}
img {
  width: 100%;
  aspect-ratio: 16/9;
  object-fit: cover;
  display: block;
  border-radius: 16px;
}
.chong {
  position: absolute;
  inset: 0 0 auto;
  aspect-ratio: 16/9;
  border-radius: 16px;
}
figcaption {
  text-align: center;
  margin-top: 8px;
}
</style>
