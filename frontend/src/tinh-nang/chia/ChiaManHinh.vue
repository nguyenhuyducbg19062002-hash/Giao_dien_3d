<script setup>
import { computed, onMounted, ref } from 'vue'
import { dongCuaSo, gui, nghe } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import OUngDung from '@/chung/OUngDung.vue'
import { dangMo, taiUngDung, tatCaUngDung, theoDoiDangMo, timUngDung } from '@/chung/ung-dung.js'
import { dungLam } from '@/chung/lam.js'
import BoUngDung from './BoUngDung.vue'
import ChonUngDung from './ChonUngDung.vue'
import HinhChia from './HinhChia.vue'
import { KIEU, datO, dienO, taoBo, thanhLenh } from './kieu-chia.js'

const soKieu = ref(0)
const daChon = ref([])
const oDangChon = ref(null)
const ten = ref('')
const daLuu = ref('')
const { loi, dangLam, lam } = dungLam()

const kieu = computed(() => KIEU[soKieu.value])
const cuaSo = computed(() =>
  dangMo.value.map((c) => ({
    ...c,
    id: 'cua:' + c.tay,
    nhom: '',
    anh: timUngDung(c.ungDung)?.anh ?? '/api/anh/cua-so?tay=' + c.tay,
  })),
)
const ungDung = computed(() =>
  tatCaUngDung.value.filter((a) => !a.trang).map((a) => ({ ...a, ungDung: a.id })),
)
const o = computed(() => dienO(daChon.value, kieu.value.o.length, cuaSo.value))

function chonKieu(i) {
  soKieu.value = i
  daLuu.value = ''
}
function datVaoO(muc) {
  daChon.value = datO(o.value, oDangChon.value, muc)
  oDangChon.value = null
  daLuu.value = ''
}
async function xep(cacO) {
  if (await lam(() => gui('chia/xep', { o: cacO }))) dongCuaSo('chia')
}
function luuBo() {
  const { bo, loi: vuong } = taoBo(ten.value, kieu.value, o.value)
  daLuu.value = ''
  loi.value = vuong ?? ''
  if (!bo) return
  dat('boUngDung', [...cauHinh.boUngDung.filter((b) => b.ten !== bo.ten), bo])
  daLuu.value = 'Đã lưu bộ ' + bo.ten + '.'
  ten.value = ''
}
function bamEscape() {
  if (oDangChon.value === null) return dongCuaSo('chia')
  oDangChon.value = null
}

function moLai() {
  daChon.value = []
  oDangChon.value = null
  daLuu.value = ''
  lam(taiUngDung)
}
nghe('hien', moLai)
onMounted(() => {
  addEventListener('keydown', (e) => e.key === 'Escape' && !e.isComposing && bamEscape())
  moLai()
  lam(theoDoiDangMo)
})
</script>

<template>
  <main role="dialog" aria-label="Chia màn hình">
    <ChonUngDung
      v-if="oDangChon !== null"
      :so="oDangChon + 1"
      :cua-so="cuaSo"
      :ung-dung="ungDung"
      @chon="datVaoO"
      @thoi="oDangChon = null"
    />
    <template v-else>
      <BoUngDung :ban="dangLam" @mo="(b) => xep(b.o)" />
      <b class="ct">Tạo cách chia mới</b>
      <div class="kieu">
        <button
          v-for="(k, i) in KIEU"
          :key="k.ten"
          :class="{ on: i === soKieu }"
          :aria-pressed="i === soKieu"
          :aria-label="k.ten"
          :title="k.ten"
          @click="chonKieu(i)"
        >
          <HinhChia :o="k.o" />
        </button>
      </div>
      <HinhChia v-slot="{ i }" class="lon" :o="kieu.o">
        <button
          class="o"
          :title="o[i]?.ten"
          :aria-label="'Ô ' + (i + 1) + ': ' + (o[i]?.ten ?? 'trống')"
          @click="oDangChon = i"
        >
          <template v-if="o[i]">
            <OUngDung :ung-dung="o[i]" /><span>{{ o[i].ten }}</span>
          </template>
          <span v-else class="trong">Bấm để chọn</span>
        </button>
      </HinhChia>
      <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
      <p v-else-if="daLuu" role="status">{{ daLuu }}</p>
      <div class="cr">
        <input v-model="ten" type="text" maxlength="30" placeholder="Tên bộ" aria-label="Tên bộ" />
        <button class="sec" @click="luuBo">Lưu bộ</button>
        <button class="pri" :disabled="dangLam || !o.some(Boolean)" @click="xep(thanhLenh(kieu, o))">
          {{ dangLam ? 'Đang xếp' : 'Xếp' }}
        </button>
      </div>
      <p class="nhac">Windows + Z và Windows + mũi tên của Windows vẫn dùng được.</p>
    </template>
  </main>
</template>

<style scoped>
main {
  position: fixed;
  inset: 0;
  display: flex;
  flex-direction: column;
  gap: 11px;
  padding: 16px 18px;
  overflow: auto;
  scrollbar-width: thin;
  border-radius: 26px;
  background: var(--dac);
}
main > * {
  flex-shrink: 0;
}
main > .chon-ung-dung {
  flex-shrink: 1;
}
.ct {
  font-size: 16px;
  font-weight: 800;
}
.kieu {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 7px;
}
.kieu button {
  padding: 6px;
  border-radius: 13px;
  background: var(--field);
}
.kieu button:hover,
.kieu .on {
  box-shadow: inset 0 0 0 2.5px var(--acc);
}
.kieu .on :deep(i) {
  background: var(--acc);
}
.lon {
  aspect-ratio: 16/9;
}
.o {
  width: 100%;
  height: 100%;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 6px;
  padding: 4px;
  border-radius: 15px;
  background: var(--field);
  font-size: 13px;
  line-height: 1.2;
}
.o:hover {
  box-shadow: inset 0 0 0 2px var(--acc);
}
.o .ai {
  --z: 40px;
}
.o > span:last-child {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  overflow-wrap: anywhere;
}
.trong,
p {
  color: var(--soft);
}
.loi {
  color: #c22f2c;
}
[data-dark='1'] .loi {
  color: #ff9d96;
}
.cr {
  display: flex;
  gap: 8px;
}
.cr input {
  flex: 1;
  min-width: 0;
  border: 0;
  border-radius: 13px;
  background: var(--field);
  padding: 9px 13px;
}
.nhac {
  font-size: 13px;
}
</style>
