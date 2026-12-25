<script setup>
import { MAC_DINH, cauHinh, dat } from '@/chung/cau-hinh.js'
import { KIEU_SAN, dangDung, doiBoCuc } from './bo-cuc.js'
import ChonMot from './ChonMot.vue'
import CongTac from './CongTac.vue'
import HinhBoCuc from './HinhBoCuc.vue'

const doi = (d) => dat('boCuc', doiBoCuc(cauHinh.boCuc, d))
const { dock, wid, icon, co, anDock, anTren } = MAC_DINH.boCuc
const veMacDinh = () => dat('boCuc', { dock, wid, icon, co, anDock, anTren })
</script>

<template>
  <div class="kbs">
    <button
      v-for="k in KIEU_SAN"
      :key="k.ten"
      :class="{ on: dangDung(k, cauHinh.boCuc) }"
      :aria-pressed="dangDung(k, cauHinh.boCuc)"
      @click="doi(k.bo)"
    >
      <HinhBoCuc :bo="k.bo" /><b>{{ k.ten }}</b>
    </button>
  </div>
  <div class="bf">
    <ChonMot
      ten="Thanh ứng dụng"
      :model-value="cauHinh.boCuc.dock"
      :chon="[
        ['duoi', 'Dưới, bo tròn'],
        ['thanh', 'Dưới, sát mép'],
        ['trai', 'Bên trái'],
        ['phai', 'Bên phải'],
      ]"
      @update:model-value="(v) => doi({ dock: v })"
    />
    <ChonMot
      ten="Giờ và lịch"
      :model-value="cauHinh.boCuc.wid"
      :chon="[
        ['trai', 'Trái'],
        ['giua', 'Giữa'],
        ['phai', 'Phải'],
      ]"
      @update:model-value="(v) => doi({ wid: v })"
    />
    <ChonMot
      ten="Biểu tượng"
      :model-value="cauHinh.boCuc.icon"
      :chon="[
        ['trai', 'Trái'],
        ['phai', 'Phải'],
        ['an', 'Ẩn'],
      ]"
      @update:model-value="(v) => doi({ icon: v })"
    />
    <label class="r2">
      <span>Cỡ biểu tượng</span>
      <input
        type="range"
        min="38"
        max="68"
        step="2"
        :value="cauHinh.boCuc.co"
        @input="doi({ co: +$event.target.value })"
      />
    </label>
  </div>
  <CongTac
    ten="Tự ẩn thanh ứng dụng"
    mo-ta="Đưa chuột sát mép để hiện lại"
    :model-value="cauHinh.boCuc.anDock"
    @update:model-value="(v) => doi({ anDock: v })"
  />
  <CongTac
    v-if="cauHinh.boCuc.dock !== 'thanh'"
    ten="Tự ẩn thanh trên cùng"
    mo-ta="Đưa chuột lên mép trên để hiện lại"
    :model-value="cauHinh.boCuc.anTren"
    @update:model-value="(v) => doi({ anTren: v })"
  />
  <button class="sec" @click="veMacDinh">Về mặc định</button>
</template>

<style scoped>
.kbs {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}
.kbs button {
  padding: 8px 8px 10px;
  border-radius: 20px;
  background: var(--field);
}
.kbs button.on {
  box-shadow: 0 0 0 3px var(--acc);
}
.kbs b {
  display: block;
  margin-top: 8px;
}
input[type='range'] {
  flex: 1;
  max-width: 300px;
  padding: 0;
  accent-color: var(--acc);
}
@container (max-width: 760px) {
  .kbs {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
