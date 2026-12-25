<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import { nhanThamSo } from '@/chung/tham-so.js'
import BaoDuoi from './BaoDuoi.vue'
import ChiTiet from './ChiTiet.vue'
import CotBen from './CotBen.vue'
import DanhSach from './DanhSach.vue'
import HopHoi from './HopHoi.vue'
import MenuChuot from './MenuChuot.vue'
import ThanhDuong from './ThanhDuong.vue'
import XemNhanh from './XemNhanh.vue'
import { KHAY, RAC, gonManh, manhDuong } from './duong-dan.js'
import { buocToi, chonHet, chonMuc, chuaChon, giuLai } from './chon.js'
import { dungBao } from './dung-bao.js'
import { dungDuyet } from './dung-duyet.js'
import { dungKeo } from './dung-keo.js'
import { dungThaoTac } from './dung-thao-tac.js'
import { dungViec } from './dung-viec.js'
import { dongMenu } from './menu.js'
import { trangThai } from './trang-thai.js'
import { viecCuaPhim } from './phim.js'

const bao = dungBao()
const duyet = dungDuyet(bao)
const viec = dungViec()
const { noi, ds, chu, kieuSap, dangTai, dangTim } = duyet
const tt = ref(chuaChon())
const luoi = ref(true)
const danhSach = ref(null)
const thanh = ref(null)
const menu = ref(null)
const dangXem = ref(null)

const chon = computed(() => ds.value.filter((m) => tt.value.chon.has(m.duong)))
const duongChon = computed(() => chon.value.map((m) => m.duong))
const viTriTieu = () => ds.value.findIndex((m) => m.duong === tt.value.tieu)
const manh = computed(() => (noi.value ? gonManh(manhDuong(noi.value, duyet.dsGoc.value)) : []))
const chan = computed(() => trangThai(duyet, chon.value.length))
const daCat = computed(() => new Set(thaoTac.giu.value.cat ? thaoTac.giu.value.duong : []))

function chonLai(duong) {
  const co = ds.value.filter((m) => duong.includes(m.duong)).map((m) => m.duong)
  if (!co.length) return
  tt.value = { chon: new Set(co), neo: co[0], tieu: co[0] }
  nextTick(() => danhSach.value.thay(viTriTieu()))
}
const thaoTac = dungThaoTac({ duyet, bao, viec, chonLai })
const keo = dungKeo((nguon, den, chuyen) => bao.thu(() => thaoTac.duaVao(nguon, den, chuyen)))

watch(ds, (d) => {
  tt.value = giuLai(tt.value, d)
})
watch(noi, () => {
  tt.value = chuaChon()
  nextTick(() => {
    danhSach.value.veDau()
    danhSach.value.layPhim()
  })
})

const VIEC = {
  mo: () => chon.value.length === 1 && thaoTac.mo(chon.value[0]),
  'quan-tri': () => thaoTac.mo(chon.value[0], true),
  xem: () => (dangXem.value = chon.value.find((m) => !m.thuMuc) ?? null),
  'giao-dien': () => thaoTac.lamGiaoDien(chon.value[0]),
  'bao-thuc': () => thaoTac.lamBaoThuc(chon.value[0]),
  cat: () => coTheLay() && thaoTac.giuLay(duongChon.value, true),
  chep: () => coTheLay() && thaoTac.giuLay(duongChon.value, false),
  dan: () => thaoTac.dan(),
  'dan-vao': () => thaoTac.dan(chon.value[0].duong),
  'vao-khay': () => thaoTac.vaoKhay(duongChon.value),
  'bo-khay': () => thaoTac.boKhay(duongChon.value),
  'doi-ten': () => coTheLay() && chon.value.length === 1 && thaoTac.doiTen(chon.value[0]),
  /* trong khay, phím Xóa chỉ bỏ khỏi khay, tệp gốc giữ nguyên */
  xoa: () => coTheLay() && (noi.value === KHAY ? thaoTac.boKhay : thaoTac.xoa)(duongChon.value),
  'khoi-phuc': () => thaoTac.khoiPhuc(duongChon.value),
  'thu-muc-moi': () => ![KHAY, RAC].includes(noi.value) && thaoTac.thuMucMoi(),
  explorer: () => thaoTac.trongExplorer(duongChon.value[0] ?? (noi.value === KHAY ? RAC : noi.value)),
  'mo-rac': () => thaoTac.trongExplorer(RAC),
  'chon-het': () => (tt.value = chonHet(tt.value, ds.value)),
  'bo-chon': () => (tt.value = { ...tt.value, chon: new Set() }),
  'tai-lai': duyet.taiLai,
  tim: () => thanh.value.tim(),
  lui: duyet.lui,
  tien: duyet.tien,
  len: duyet.len,
  menu: () => moMenu(viTriTieu(), danhSach.value.gocCua(viTriTieu())),
}
const coTheLay = () => noi.value !== RAC && chon.value.length > 0
const lam = (ten) => bao.thu(VIEC[ten])

function bam(i, v) {
  danhSach.value.layPhim()
  if (i < 0) return lam('bo-chon')
  tt.value = chonMuc(tt.value, ds.value, i, { ctrl: v.ctrlKey, shift: v.shiftKey })
}
function moMenu(i, { x, y }) {
  if (i < 0) tt.value = { ...tt.value, chon: new Set() }
  else if (!tt.value.chon.has(ds.value[i].duong)) tt.value = chonMuc(tt.value, ds.value, i)
  menu.value = { x, y, dong: dongMenu(noi.value, chon.value, thaoTac.giu.value.duong.length > 0) }
}
function chonMenu(ten) {
  dongBang()
  lam(ten)
}
function dongBang() {
  menu.value = null
  dangXem.value = null
  danhSach.value.layPhim()
}
function batKeo(i, v) {
  if (!tt.value.chon.has(ds.value[i].duong)) tt.value = chonMuc(tt.value, ds.value, i)
  keo.batDau(duongChon.value, v)
}
/* ô thư mục nhận tệp; chỗ trống chỉ nhận khi đang ở Khay tạm */
const noiTha = (i) => (ds.value[i]?.thuMuc ? ds.value[i].duong : noi.value === KHAY ? KHAY : '')
function xemBuoc(b) {
  const tep = ds.value.filter((m) => !m.thuMuc)
  const m = tep[tep.findIndex((x) => x.duong === dangXem.value.duong) + b]
  if (!m) return
  dangXem.value = m
  chonLai([m.duong])
}

function phim(v) {
  if (bao.hop.mo || menu.value || dangXem.value) return
  if (v.target.closest('input, select')) return
  const i = v.altKey
    ? -1
    : buocToi(v.key, viTriTieu(), ds.value.length, danhSach.value.cot, danhSach.value.hangMotTrang)
  const ten = viecCuaPhim(v)
  if (i < 0 && (!ten || (v.target.closest('button') && [' ', 'Enter'].includes(v.key)))) return
  v.preventDefault()
  if (i < 0) return lam(ten)
  tt.value = chonMuc(tt.value, ds.value, i, { shift: v.shiftKey })
  danhSach.value.thay(i)
}
const veLai = () => noi.value && !bao.hop.mo && duyet.taiLai()

onMounted(async () => {
  addEventListener('keydown', phim)
  addEventListener('focus', veLai)
  await bao.thu(duyet.taiGoc)
  nhanThamSo('tep', (v) => v.mo && duyet.mo(v.mo))
  if (!noi.value && !dangTai.value && duyet.goc.value[0]) duyet.mo(duyet.goc.value[0].duong)
})
onBeforeUnmount(() => {
  removeEventListener('keydown', phim)
  removeEventListener('focus', veLai)
})
</script>

<template>
  <main class="trang" @contextmenu.prevent @dragend="keo.xong" @dragover="keo.chan" @drop.prevent>
    <CotBen
      :goc="duyet.goc.value"
      :noi="noi"
      :so-khay="cauHinh.khayTep.length"
      :nhan="keo.nhan.value"
      @mo="duyet.mo"
      @explorer="(bam(-1), lam('explorer'))"
      @keo-qua="keo.qua"
      @keo-ra="keo.ra"
      @tha="keo.thaVao"
    />
    <section>
      <ThanhDuong
        ref="thanh"
        v-model:chu="chu"
        v-model:sap="kieuSap"
        :manh="manh"
        :noi="noi"
        :lui-duoc="duyet.daLui.value.length > 0"
        :luoi="luoi"
        :co-khay="cauHinh.khayTep.length > 0"
        :nhan="keo.nhan.value"
        @lui="duyet.lui"
        @di="duyet.mo"
        @doi-kieu="luoi = !luoi"
        @don-khay="bao.thu(thaoTac.donKhay)"
        @mo-rac="lam('mo-rac')"
        @xuong="danhSach.layPhim()"
        @keo-qua="keo.qua"
        @keo-ra="keo.ra"
        @tha="keo.thaVao"
      />
      <DanhSach
        ref="danhSach"
        :ds="ds"
        :luoi="luoi"
        :tt="tt"
        :da-cat="daCat"
        :nhan="keo.nhan.value"
        :keo-duoc="noi !== RAC"
        :loi-nhan="chan.trong"
        :aria-busy="dangTai || dangTim"
        @bam="bam"
        @mo="lam('mo')"
        @menu="moMenu"
        @keo="batKeo"
        @keo-qua="(i, v) => keo.qua(noiTha(i), v, noiTha(i) === KHAY ? 'khung' : noiTha(i))"
        @keo-ra="keo.ra"
        @tha="(i, v) => keo.thaVao(noiTha(i), v)"
      />
      <footer>
        <span>{{ chan.trai }}</span><span>{{ chan.phai }}</span>
      </footer>
    </section>
    <ChiTiet v-if="noi" :chon="chon" :noi="noi" :ten="manh.at(-1).ten" :so="ds.length" @viec="lam" />
    <MenuChuot v-if="menu" v-bind="menu" @chon="chonMenu" @thoi="dongBang" />
    <XemNhanh v-if="dangXem" :muc="dangXem" @dong="dongBang" @buoc="xemBuoc" @mo="lam('mo')" />
    <HopHoi v-if="bao.hop.mo" :key="bao.hop.mo.tieuDe" :hoi="bao.hop.mo" />
    <BaoDuoi
      :bao="bao.bao"
      :viec="viec.dangLam"
      @lam="bao.bao.lam()"
      @huy="(id) => bao.thu(() => viec.huy(id))"
    />
  </main>
</template>

<style scoped>
.trang {
  height: 100%;
  background: var(--dac);
  container: tep / inline-size;
  display: flex;
  gap: 14px;
  padding: 14px 18px;
}
section {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: var(--soft);
  font-size: 13px;
  padding: 0 4px;
}
</style>
