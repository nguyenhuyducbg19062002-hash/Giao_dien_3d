<script setup>
import { computed } from 'vue'
import { gui, moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import { nutNhanh } from './nut.js'
import { lam, may, mo } from './trang-thai.js'
import AmLuong from './AmLuong.vue'
import DoSang from './DoSang.vue'

const emit = defineEmits(['con'])
const nut = computed(() => nutNhanh(may.value, cauHinh))

const DOI = {
  dem: (bat) =>
    lam(async () => {
      await gui('anh-sang-dem', { bat })
      await dat('anhSangDem', bat)
    }, 'ms-settings:nightlight'),
  'im-lang': (imLang) => lam(() => dat('thongBao', { imLang })),
}
function bam(n) {
  if (n.con) emit('con', n.con)
  else if (n.lienKet) mo(n.lienKet)
  else DOI[n.id](!n.bat)
}
</script>

<template>
  <div class="kq">
    <button
      v-for="n in nut"
      :key="n.id"
      :class="{ on: n.bat || n.sang }"
      :aria-pressed="'bat' in n ? n.bat : undefined"
      :title="n.lienKet?.startsWith('ms-settings') ? 'Mở trong Cài đặt Windows' : n.ten"
      @click="bam(n)"
    >
      <Icon :ten="n.hinh" /><span>{{ n.ten }}</span>
      <Icon v-if="n.con" class="km" ten="chevron-right" />
    </button>
  </div>
  <DoSang />
  <AmLuong @tung-ung-dung="emit('con', 'am')" />
  <div class="kd kf">
    <span v-if="may && may.pin !== null">
      <Icon :ten="may.dangSac ? 'battery-charging' : 'battery'" />{{ may.pin }}%{{
        may.dangSac ? ', đang cắm sạc' : ''
      }}
    </span>
    <button class="kl cd" @click="lam(() => moCuaSo('cai-dat'))"><Icon ten="settings" />Cài đặt</button>
  </div>
</template>

<style scoped src="./khay.css"></style>
<style scoped>
.kq {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}
.kq button {
  position: relative;
  display: grid;
  justify-items: center;
  align-content: center;
  gap: 4px;
  height: 62px;
  min-width: 0;
  padding: 0 3px;
  border-radius: 17px;
  background: var(--field);
  font-size: 12px;
  line-height: 1.15;
  text-align: center;
}
.kq span {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  max-width: 100%;
  overflow: hidden;
  overflow-wrap: anywhere;
}
.kq button:hover {
  box-shadow: inset 0 0 0 2px var(--acc);
}
.kq .on {
  background: var(--acc);
  color: var(--at);
}
.kq .on:hover {
  box-shadow: inset 0 0 0 2px var(--at);
}
.km {
  position: absolute;
  right: 6px;
  top: 6px;
  width: 14px;
  height: 14px;
}
.kf {
  margin-top: auto;
}
.kf span {
  display: flex;
  gap: 8px;
  align-items: center;
  font-size: 13.5px;
}
.cd {
  margin-left: auto;
}
.cd:hover {
  background: var(--field);
}
</style>
