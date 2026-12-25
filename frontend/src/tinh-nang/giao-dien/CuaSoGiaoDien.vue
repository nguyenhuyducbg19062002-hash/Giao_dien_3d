<script setup>
import { computed, reactive, ref } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { nhanThamSo } from '@/chung/tham-so.js'
import Icon from '@/chung/Icon.vue'
import { tuKeoTha } from './chon-tep.js'
import DanhSachGiaoDien from './DanhSachGiaoDien.vue'
import { GIAO_DIEN, LOAI } from './danh-sach.js'
import { dungGiaoDien } from './doi.js'
import KhungXemTruoc from './KhungXemTruoc.vue'
import PhanVaTuDoi from './PhanVaTuDoi.vue'
import SuaGiaoDien from './SuaGiaoDien.vue'
import { dangThem, suaGiaoDien, themTep, themTuMay, xoaGiaoDien } from './tai-len.js'
import ThemGiaoDien from './ThemGiaoDien.vue'
import { moTa } from './thu-nho.js'
import { bienTheCua, timGiaoDien } from './tra-cuu.js'

const TAT_CA = 'Tất cả'
const CUA_BAN = 'Của bạn'
const GOC = {
  'tren-trai': 'Trên trái',
  'tren-phai': 'Trên phải',
  'duoi-trai': 'Dưới trái',
  'duoi-phai': 'Dưới phải',
  giua: 'Ở giữa',
}

const loai = ref(TAT_CA)
const chon = ref(cauHinh.giaoDien.nen)
const xem = ref('chinh')
const phan = reactive({ nen: true, cho: true, ui: true, term: true })
const moThem = ref(false)
const dangKeo = ref(false)
const bao = ref('')
let henBao = 0
let henKeo = 0

const danhSach = computed(() => {
  if (loai.value === CUA_BAN) return cauHinh.giaoDienTaiLen
  const tatCa = [...GIAO_DIEN, ...cauHinh.giaoDienTaiLen]
  return loai.value === TAT_CA ? tatCa : tatCa.filter((g) => g.loai === loai.value)
})
const g = computed(() => timGiaoDien(chon.value))
const them = computed(() => moThem.value || !danhSach.value.length)

function noi(chu) {
  bao.value = chu
  clearTimeout(henBao)
  henBao = setTimeout(() => (bao.value = ''), 5000)
}

async function lam(viec) {
  try {
    await viec()
  } catch (e) {
    noi(e.message)
  }
}

function chonLoai(l) {
  loai.value = l
  moThem.value = false
  if (danhSach.value.length && !danhSach.value.some((x) => x.id === chon.value))
    chon.value = danhSach.value[0].id
}

function chonMot(id) {
  chon.value = id
  moThem.value = false
}

const dung = () =>
  lam(async () => {
    const p = Object.keys(phan).filter((k) => phan[k])
    if (!p.length) return noi('Chọn ít nhất một phần để đổi')
    await dungGiaoDien(chon.value, p)
    noi('Đã đổi sang ' + g.value.ten)
  })

const doiBienThe = (v) =>
  lam(() => dat('giaoDien', { bienThe: { ...cauHinh.giaoDien.bienThe, [g.value.id]: v } }))

const nhan = (viec) =>
  lam(async () => {
    const { moi, chu } = await viec()
    noi(chu)
    if (!moi.length) return
    loai.value = CUA_BAN
    chonMot(moi[0].id)
  })

/** Trình duyệt báo dragover liên tục khi còn kéo; im một lúc là đã kéo ra ngoài, dragleave không báo đủ. */
function keoQua() {
  dangKeo.value = true
  clearTimeout(henKeo)
  henKeo = setTimeout(() => (dangKeo.value = false), 600)
}

function tha(e) {
  clearTimeout(henKeo)
  dangKeo.value = false
  if (e.dataTransfer.types.includes('Files')) nhan(async () => themTep(await tuKeoTha(e.dataTransfer)))
}

const xoa = () =>
  lam(async () => {
    const { id, ten } = g.value
    await xoaGiaoDien(id)
    chon.value = danhSach.value[0]?.id ?? cauHinh.giaoDien.nen
    noi('Đã xóa ' + ten)
  })

nhanThamSo('giao-dien', (t) => {
  if (t.chon) chonMot(t.chon)
  if (t.taiLen) nhan(() => themTuMay(t.taiLen))
})
</script>

<template>
  <main @dragover.prevent="keoQua" @drop.prevent="tha" @contextmenu.prevent>
    <div class="trai">
      <header>
        <div class="chips">
          <button v-for="l in [TAT_CA, ...LOAI]" :key="l" :class="{ on: l === loai }" @click="chonLoai(l)">
            {{ l }}
          </button>
        </div>
        <button class="sec" @click="moThem = true"><Icon ten="image-plus" />Tải lên</button>
      </header>

      <ThemGiaoDien v-if="them" :dang-them="dangThem" @chon="(ds) => nhan(() => themTep(ds))" />
      <template v-else>
        <KhungXemTruoc :giao-dien="g" :xem="xem" />
        <div class="ten">
          <div>
            <h2>{{ g.ten }}</h2>
            <p>{{ moTa(g) }}</p>
          </div>
          <div class="chips">
            <button :class="{ on: xem === 'chinh' }" @click="xem = 'chinh'">Màn hình chính</button>
            <button :class="{ on: xem === 'cho' }" @click="xem = 'cho'">Màn hình chờ</button>
          </div>
          <button class="pri" @click="dung">Dùng giao diện này</button>
        </div>
        <div v-if="g.bienThe" class="chips">
          <button
            v-for="[v, ten] in g.bienThe"
            :key="v"
            :class="{ on: v === bienTheCua(g) }"
            @click="doiBienThe(v)"
          >
            {{ ten }}
          </button>
        </div>
        <SuaGiaoDien
          v-if="g.kieuTep"
          :key="g.id"
          :giao-dien="g"
          @sua="(d) => lam(() => suaGiaoDien(g.id, d))"
          @xoa="xoa"
        />
        <div v-if="xem === 'cho'" class="chips goc">
          <span>Vị trí giờ</span>
          <button
            v-for="(ten, v) in GOC"
            :key="v"
            :class="{ on: v === cauHinh.manHinhCho.goc }"
            @click="lam(() => dat('manHinhCho', { goc: v }))"
          >
            {{ ten }}
          </button>
        </div>
      </template>
      <PhanVaTuDoi
        v-model="phan"
        @tu-doi="(giay) => lam(() => dat('giaoDien', { tuDoi: giay, lanDoi: Date.now() }))"
      />
    </div>

    <DanhSachGiaoDien v-if="danhSach.length" :ds="danhSach" :chon="them ? null : g.id" @chon="chonMot" />
    <div v-if="dangKeo" class="tha">Thả vào đây để thêm giao diện</div>
    <p v-if="dangThem || bao" class="bao" role="status">{{ dangThem ? 'Đang thêm giao diện…' : bao }}</p>
  </main>
</template>

<style scoped src="./cua-so-giao-dien.css"></style>
