<script setup>
import { computed } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { bayGio, gioPhut, thuNgay } from '@/chung/dong-ho.js'
import Icon from '@/chung/Icon.vue'
import { LOAI_LICH, gio, lichTrongNgay, maNgay, phutHienTai } from '@/tinh-nang/lich/du-lieu.js'

const HIEN = 2
const emit = defineEmits(['mo'])
const conLai = computed(() =>
  lichTrongNgay(cauHinh.lich, maNgay(bayGio.value)).filter((l) => l.kt > phutHienTai(bayGio.value)),
)
const loai = (l) => LOAI_LICH[l.loai] ?? LOAI_LICH.me
</script>

<template>
  <div class="hom-nay">
    <div class="dau">
      <span class="ck">{{ gioPhut }}</span>
      <span class="ngay">{{ thuNgay }}</span>
    </div>
    <button v-for="l in conLai.slice(0, HIEN)" :key="l.id" @click="emit('mo')">
      <span class="bi"><Icon :ten="loai(l).hinh" /></span>
      <span class="chu"
        ><b>{{ l.ten || loai(l).ten }}</b
        ><small>{{ gio(l.bd) }} đến {{ gio(l.kt) }}</small></span
      >
    </button>
    <button v-if="conLai.length > HIEN" class="them" @click="emit('mo')">
      Còn {{ conLai.length - HIEN }} lịch nữa hôm nay
    </button>
    <button v-if="!conLai.length" class="them" @click="emit('mo')">
      Hôm nay không còn lịch nào. Mở Lịch
    </button>
  </div>
</template>

<style scoped>
.hom-nay {
  display: grid;
  gap: 7px;
}
.dau {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.ck {
  font-size: 44px;
  font-weight: 300;
  line-height: 1;
  letter-spacing: -0.03em;
}
.ngay,
.them,
small {
  color: var(--soft);
}
button {
  display: flex;
  gap: 11px;
  align-items: center;
  text-align: left;
  border-radius: 12px;
  min-width: 0;
}
.them {
  font-size: 13px;
}
.them:hover,
button:hover b {
  text-decoration: underline;
}
.chu {
  min-width: 0;
}
b {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
small {
  display: block;
  font-size: 12.5px;
}
</style>
