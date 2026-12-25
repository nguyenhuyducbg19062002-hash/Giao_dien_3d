<script setup>
import { nghiCon } from '../dem-nghi.js'
import DauLoai from '../phu/DauLoai.vue'
import { dangChon } from '../trang-thai.js'
import DemNghi from './DemNghi.vue'
import NoiDung from './NoiDung.vue'
</script>

<template>
  <aside class="chi-tiet" aria-label="Chi tiết lịch">
    <NoiDung v-if="dangChon" :key="dangChon.l.id + dangChon.ngay" :l="dangChon.l" :ngay="dangChon.ngay" />
    <div v-else class="trong">
      <DauLoai loai="me" />
      <h3>Chưa chọn lịch nào</h3>
      <p>Bấm vào một lịch để xem chi tiết, hoặc bấm vào giờ trống để thêm lịch mới.</p>
    </div>
    <DemNghi v-if="dangChon && nghiCon" />
  </aside>
</template>

<style scoped>
.chi-tiet {
  position: relative;
  min-height: 0;
  overflow: auto;
  background: var(--panel);
  border-radius: 28px;
  padding: 18px;
  scrollbar-width: none;
}
.trong {
  text-align: center;
  padding: 60px 12px;
}
.trong .dau {
  margin: auto;
  width: 56px;
  height: 56px;
}
h3 {
  font-size: 16px;
  font-weight: 800;
  margin: 20px 0 6px;
}
</style>
