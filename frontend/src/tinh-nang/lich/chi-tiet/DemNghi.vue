<script setup>
import Icon from '@/chung/Icon.vue'
import { nghiCon, thoiNghi } from '../dem-nghi.js'
</script>

<template>
  <div class="nghi" role="timer" aria-label="Giờ nghỉ">
    <Icon ten="timer" /><span>Nghỉ</span><b>{{ nghiCon }}</b>
    <button @click="thoiNghi">Bỏ qua</button>
  </div>
</template>

<style scoped>
.nghi {
  position: sticky;
  bottom: 0;
  margin-top: 10px;
  background: #2b2a4c;
  color: #fff;
  border-radius: 99px;
  padding: 9px 20px;
  display: flex;
  align-items: center;
  gap: 9px;
  font-weight: 700;
  box-shadow: 0 8px 24px #2b2a4c55;
}
b {
  font-size: 23px;
  line-height: 1.2;
  flex: 1;
  color: #ffc24a;
}
button {
  padding: 4px;
}
</style>
