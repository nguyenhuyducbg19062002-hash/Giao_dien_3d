<script setup>
import { gui } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import ChonMot from './ChonMot.vue'
</script>

<template>
  <div class="bf">
    <ChonMot
      ten="Vị trí giờ"
      :model-value="cauHinh.manHinhCho.goc"
      :chon="[
        ['tren-trai', 'Trên trái'],
        ['tren-phai', 'Trên phải'],
        ['duoi-trai', 'Dưới trái'],
        ['duoi-phai', 'Dưới phải'],
        ['giua', 'Ở giữa'],
      ]"
      @update:model-value="(v) => dat('manHinhCho', { goc: v })"
    />
    <ChonMot
      ten="Tự hiện"
      :model-value="cauHinh.manHinhCho.sauPhut"
      :chon="[
        [0, 'Không'],
        [5, 'Sau 5 phút'],
        [10, 'Sau 10 phút'],
        [15, 'Sau 15 phút'],
        [30, 'Sau 30 phút'],
      ]"
      @update:model-value="(v) => dat('manHinhCho', { sauPhut: v })"
    />
  </div>
  <p>Tự hiện khi bạn không dùng chuột và bàn phím trong khoảng thời gian đã chọn.</p>
  <button class="pri" @click="gui('man-hinh-cho')">Xem thử màn hình chờ</button>
  <p>Đây không phải màn hình khóa có mật khẩu. Muốn khóa máy, bấm Windows + L.</p>
</template>
