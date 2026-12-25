<script setup>
import { themMau } from '../hanh-dong.js'
import { dsLich } from '../kho-lich.js'
import { ngayXem } from '../trang-thai.js'
</script>

<template>
  <section v-if="!dsLich.length" class="moi">
    <div>
      <h2>Bắt đầu ngày của bạn</h2>
      <p>Kéo trên khung giờ bên dưới để tạo lịch, hoặc thêm một ngày mẫu để dùng thử.</p>
    </div>
    <button class="pri" @click="themMau(ngayXem)">Thêm lịch mẫu</button>
  </section>
</template>

<style scoped>
.moi {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 20px;
  margin-bottom: 12px;
  padding: 16px 20px;
  border-radius: 28px;
  background: var(--panel);
}
div {
  flex: 1 1 220px;
}
h2 {
  font-size: 18px;
  font-weight: 800;
}
.pri {
  flex: none;
}
</style>
