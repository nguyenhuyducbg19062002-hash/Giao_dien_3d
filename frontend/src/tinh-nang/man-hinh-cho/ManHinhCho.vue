<script setup>
import { computed } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { bayGio, gioPhut, thuNgay } from '@/chung/dong-ho.js'
import { cauLichKeTiep } from './lich-ke-tiep.js'
import NenCho from './NenCho.vue'

const keTiep = computed(() => cauLichKeTiep(cauHinh.lich, bayGio.value))
</script>

<template>
  <NenCho>
    <div class="gio" :class="cauHinh.manHinhCho.goc">
      <div class="ngay">{{ thuNgay }}</div>
      <div class="ck">{{ gioPhut }}</div>
      <div class="lich">{{ keTiep }}</div>
    </div>
    <p>Bấm chuột hoặc phím bất kỳ để quay lại</p>
  </NenCho>
</template>

<style scoped>
.gio {
  position: absolute;
  isolation: isolate;
  max-width: 60vw;
  color: var(--wt);
  text-shadow: var(--ws);
}
/* quầng tối sau chữ để đọc được trên mọi hình nền */
.gio::before {
  content: '';
  position: absolute;
  inset: -70px -110px;
  z-index: -1;
  background: radial-gradient(closest-side, #120e2e73, #120e2e40 55%, #0000);
}
[data-ink='1'] .gio::before {
  background: radial-gradient(closest-side, #ffffff8c, #0000);
}
.ngay {
  font-size: 22px;
  font-weight: 700;
}
.ck {
  font-size: 112px;
  font-weight: 300;
  line-height: 1;
  letter-spacing: -0.04em;
}
[data-ink='1'] .ck {
  font-weight: 500;
}
.lich {
  margin-top: 8px;
  font-size: 18px;
  overflow-wrap: anywhere;
}
.tren-trai,
.tren-phai {
  top: 6vh;
}
.duoi-trai,
.duoi-phai {
  bottom: 6vh;
}
.tren-trai,
.duoi-trai {
  left: 4.5vw;
}
.tren-phai,
.duoi-phai {
  right: 4.5vw;
  text-align: right;
}
.giua {
  top: 9vh;
  left: 50%;
  translate: -50%;
  text-align: center;
}
.giua .ck {
  font-size: 148px;
}
p {
  position: absolute;
  bottom: 5vh;
  left: 50%;
  translate: -50%;
  white-space: nowrap;
  padding: 8px 20px;
  border-radius: 99px;
  background: #1b153a80;
  color: #fff;
}
</style>
