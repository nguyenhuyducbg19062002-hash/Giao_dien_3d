<script setup>
import { computed, ref } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { nhanThamSo } from '@/chung/tham-so.js'
import DanhSachHenGio from './DanhSachHenGio.vue'
import FormHenGio from './FormHenGio.vue'
import { batTat, conLai, keTiep } from './du-lieu.js'
import { taiNhac } from './nhac.js'

const TRUOC = [
  { phut: -1, ten: 'Không nhắc' },
  { phut: 0, ten: 'Đúng giờ' },
  { phut: 5, ten: '5 phút' },
  { phut: 10, ten: '10 phút' },
  { phut: 15, ten: '15 phút' },
  { phut: 30, ten: '30 phút' },
  { phut: 60, ten: '1 giờ' },
]
const k = ref('bt')
const idSua = ref(null)
const dangSua = computed(() => cauHinh.baoThuc.find((x) => x.id === idSua.value) ?? null)

const tin = ref('')
let hen
function nhanTin(s) {
  tin.value = s
  clearTimeout(hen)
  hen = setTimeout(() => (tin.value = ''), Math.max(2600, s.length * 60))
}

const nhacGui = ref('')
const layNhac = () => taiNhac().catch((e) => nhanTin(e.message))
layNhac()
nhanThamSo('bao-thuc', async ({ tab, nhac }) => {
  if (['bt', 'nn'].includes(tab)) doiTab(tab)
  if (!nhac) return
  doiTab('bt')
  await layNhac()
  nhacGui.value = nhac
  nhanTin('Đã thêm nhạc. Chọn giờ rồi bấm lưu.')
})

function doiTab(v) {
  k.value = v
  idSua.value = null
}

async function ghi(khoa, giaTri, loiNhan) {
  try {
    await dat(khoa, giaTri)
    if (loiNhan) nhanTin(loiNhan)
  } catch (e) {
    nhanTin('Không lưu được: ' + e.message)
  }
}

const khiNao = (x) =>
  (x.k === 'nn' ? 'Sẽ nhắc sau ' : 'Sẽ reo sau ') + conLai(keTiep(x, Date.now()), Date.now())

function luu(muc) {
  const coRoi = cauHinh.baoThuc.some((x) => x.id === muc.id)
  const moi = coRoi ? cauHinh.baoThuc.map((x) => (x.id === muc.id ? muc : x)) : [...cauHinh.baoThuc, muc]
  idSua.value = null
  ghi('baoThuc', moi, khiNao(muc))
}

function bat(x, v) {
  const moi = batTat(x, v, Date.now())
  ghi(
    'baoThuc',
    cauHinh.baoThuc.map((y) => (y.id === x.id ? moi : y)),
    v && khiNao(moi),
  )
}

function xoa(x) {
  if (idSua.value === x.id) idSua.value = null
  ghi(
    'baoThuc',
    cauHinh.baoThuc.filter((y) => y.id !== x.id),
  )
}
</script>

<template>
  <main>
    <div class="khung">
      <section>
        <div class="chips">
          <button :class="{ on: k === 'bt' }" @click="doiTab('bt')">Báo thức</button>
          <button :class="{ on: k === 'nn' }" @click="doiTab('nn')">Nhắc nhở</button>
        </div>
        <FormHenGio
          :k="k"
          :dang-sua="dangSua"
          :nhac="nhacGui"
          @luu="luu"
          @huy="idSua = null"
          @nhan-tin="nhanTin"
        />
        <label v-if="k === 'nn'" class="r2">
          <span>Nhắc trước mỗi lịch</span>
          <select :value="cauHinh.thongBao.truoc" @change="ghi('thongBao', { truoc: +$event.target.value })">
            <option v-for="t in TRUOC" :key="t.phut" :value="t.phut">{{ t.ten }}</option>
          </select>
        </label>
      </section>
      <DanhSachHenGio
        :ds="cauHinh.baoThuc"
        :k="k"
        :dang-sua="idSua"
        @sua="idSua = $event.id"
        @bat="bat"
        @xoa="xoa"
      />
    </div>
    <p v-if="tin" class="tin" role="status">{{ tin }}</p>
  </main>
</template>

<style scoped>
main {
  height: 100%;
  overflow: auto;
  background: var(--dac);
  scrollbar-width: thin;
}
:global([data-dark='1'] main) {
  color-scheme: dark;
}
.khung {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 14px;
  max-width: 720px;
  margin: 0 auto;
  padding: 18px 22px 80px;
}
section {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 12px;
  align-content: start;
}
main :deep(option),
main :deep(optgroup) {
  background: var(--field);
  color: var(--ink);
}
section > .r2 select {
  background: var(--field);
}
.tin {
  position: fixed;
  left: 50%;
  bottom: 22px;
  translate: -50%;
  width: max-content;
  max-width: calc(100vw - 32px);
  background: #2b2a4c;
  color: #fff;
  border-radius: 22px;
  padding: 10px 22px;
}
@media (max-width: 560px) {
  .khung {
    padding: 12px 10px 80px;
  }
  .khung :deep(.chips button) {
    padding: 6px 11px;
  }
}
@media (min-width: 1080px) {
  .khung {
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
    gap: 32px;
    max-width: 1240px;
  }
  .khung > ul {
    margin-top: 44px;
  }
}
</style>
