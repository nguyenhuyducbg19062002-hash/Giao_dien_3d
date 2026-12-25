<script setup>
import { computed } from 'vue'
import { dieuKhienCuaSo, boGhim, ghim, moUngDung } from '@/chung/ung-dung.js'

/* Menu chuột phải. ngang: nằm thành hàng, vì cửa sổ thanh ở dưới chỉ chừa khoảng 64 điểm ảnh phía trên. */
const props = defineProps({
  ungDung: { type: Object, required: true },
  cuaSo: { type: Array, required: true },
  daGhim: { type: Boolean, required: true },
  ngang: { type: Boolean, required: true },
})
const emit = defineEmits(['xong'])
const moDuoc = computed(() => props.daGhim || props.ungDung.ghimDuoc)

function lam(viec) {
  viec()
  emit('xong')
}
const dongHet = () => props.cuaSo.forEach((c) => dieuKhienCuaSo(c.tay, 'dong'))
</script>

<template>
  <div class="menu" :class="{ ngang }" role="menu" :aria-label="ungDung.ten">
    <div v-if="cuaSo.length > 1" class="cua-so">
      <button
        v-for="c in cuaSo"
        :key="c.tay"
        role="menuitem"
        :title="c.ten"
        @click="lam(() => dieuKhienCuaSo(c.tay, 'hien'))"
      >
        {{ c.ten }}
      </button>
    </div>
    <div class="viec">
      <button v-if="moDuoc" role="menuitem" @click="lam(() => moUngDung(ungDung))">
        {{ cuaSo.length ? 'Mở cửa sổ mới' : 'Mở' }}
      </button>
      <button v-if="daGhim" role="menuitem" @click="lam(() => boGhim(ungDung.id))">Bỏ ghim</button>
      <button v-else-if="ungDung.ghimDuoc" role="menuitem" @click="lam(() => ghim(ungDung.id))">Ghim</button>
      <button v-if="cuaSo.length" role="menuitem" @click="lam(dongHet)">
        {{ cuaSo.length > 1 ? `Đóng cả ${cuaSo.length} cửa sổ` : 'Đóng cửa sổ' }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.menu {
  pointer-events: auto;
  position: absolute;
  z-index: 6;
  display: grid;
  gap: 2px;
  padding: 4px;
  border-radius: 14px;
  background: var(--dac);
  color: var(--ink);
  box-shadow: 0 0 0 1px #0d082a30;
}
/* cầu nối gần như trong suốt giữa thanh và menu, để đưa chuột sang mà menu không tắt */
.menu::before {
  content: '';
  position: absolute;
  inset: -10px;
  z-index: -1;
  background: #00000003;
}
.cua-so,
.viec {
  display: grid;
  gap: 2px;
}
.cua-so {
  max-height: 40vh;
  overflow: auto;
  scrollbar-width: thin;
}
button {
  min-height: 27px;
  padding: 2px 11px;
  border-radius: 10px;
  text-align: left;
}
button:hover {
  background: var(--field);
}
.ngang {
  width: max-content;
  max-width: min(620px, 100vw - 16px);
}
.ngang > div {
  display: flex;
  scrollbar-width: none;
}
.ngang button {
  flex: 0 1 auto;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.ngang .cua-so button {
  flex: 0 1 200px;
  min-width: 90px;
}
</style>
