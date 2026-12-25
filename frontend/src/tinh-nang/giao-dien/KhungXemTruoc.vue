<script setup>
import { computed } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { gioPhut, thuNgay } from '@/chung/dong-ho.js'
import OUngDung from '@/chung/OUngDung.vue'
import { tatCaUngDung, timUngDung } from '@/chung/ung-dung.js'
import HinhNen from '@/tinh-nang/hinh-nen/HinhNen.vue'
import { canChuToi } from './tra-cuu.js'

defineProps({
  giaoDien: { type: Object, required: true },
  xem: { type: String, required: true },
})

/* Dock có ít ứng dụng thì mượn thêm để thấy đủ năm màu biểu tượng. */
const dock = computed(() => {
  const co = cauHinh.dock.map(timUngDung).filter(Boolean)
  const them = tatCaUngDung.value.filter((a) => !co.includes(a))
  return [...co, ...them].slice(0, Math.max(6, Math.min(8, co.length)))
})
</script>

<template>
  <div class="khung" :class="{ 'chu-toi': canChuToi(giaoDien) }">
    <HinhNen :key="giaoDien.id" class="hinh" :giao-dien="giaoDien" />
    <div v-if="xem === 'chinh'" class="dock">
      <OUngDung v-for="a in dock" :key="a.id" :ung-dung="a" :giao-dien="giaoDien" />
    </div>
    <div v-else class="gio" :class="cauHinh.manHinhCho.goc">
      <div>{{ thuNgay }}</div>
      <div class="ck">{{ gioPhut }}</div>
    </div>
  </div>
</template>

<style scoped>
.khung {
  position: relative;
  flex: 1;
  min-height: 200px;
  border-radius: 20px;
  overflow: hidden;
  isolation: isolate;
  color: #fff;
  text-shadow: 0 1px 8px #120e2e90;
}
.chu-toi {
  color: #34305a;
  text-shadow: 0 0 8px #fff;
}
/* khung web không được giữ chuột, để kéo tệp thả vào đâu cũng nhận */
.hinh {
  pointer-events: none;
}
.dock {
  position: absolute;
  left: 50%;
  bottom: 12px;
  translate: -50%;
  display: flex;
  gap: 7px;
  padding: 7px 9px;
  border-radius: 17px;
  background: #ffffff4d;
  backdrop-filter: blur(14px);
}
.dock :deep(.ai) {
  --z: 34px;
}
.gio {
  position: absolute;
}
.ck {
  font-size: 52px;
  font-weight: 300;
  line-height: 1;
}
.tren-trai,
.tren-phai {
  top: 6%;
}
.duoi-trai,
.duoi-phai {
  bottom: 6%;
}
.tren-trai,
.duoi-trai {
  left: 4.5%;
}
.tren-phai,
.duoi-phai {
  right: 4.5%;
  text-align: right;
}
.giua {
  top: 9%;
  left: 0;
  right: 0;
  text-align: center;
}
</style>
