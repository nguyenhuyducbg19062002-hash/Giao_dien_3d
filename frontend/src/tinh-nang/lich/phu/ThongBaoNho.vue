<script setup>
import { tatBao, thongBao } from '../hanh-dong.js'

function bam() {
  const { lam } = thongBao.value
  tatBao()
  lam()
}
</script>

<template>
  <div class="cho" role="status">
    <div v-if="thongBao" class="bao">
      <span>{{ thongBao.chu }}</span>
      <button v-if="thongBao.nut" @click="bam">{{ thongBao.nut }}</button>
    </div>
  </div>
</template>

<style scoped>
.cho {
  position: absolute;
  z-index: 45;
  inset: auto 12px 24px;
  display: flex;
  justify-content: center;
  pointer-events: none;
}
.bao {
  display: flex;
  gap: 18px;
  max-width: 100%;
  padding: 11px 22px;
  border-radius: 99px;
  background: #2b2a4c;
  color: #fff;
  font-weight: 600;
  pointer-events: auto;
}
span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
button {
  color: #ffc24a;
  font-weight: 800;
  flex: none;
}
</style>
