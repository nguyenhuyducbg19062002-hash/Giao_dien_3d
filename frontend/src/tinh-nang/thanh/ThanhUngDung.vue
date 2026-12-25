<script setup>
import { computed, ref } from 'vue'
import { moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import OUngDung from '@/chung/OUngDung.vue'
import { boGhim, dangMo, dieuKhienCuaSo, ghim, moUngDung, timUngDung } from '@/chung/ung-dung.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { dungKeoDock } from './keo-dock.js'

const thanh = ref(null)
const menu = ref(null)
const doc = computed(() => ['trai', 'phai'].includes(cauHinh.boCuc.dock))
const dang = computed(() => timGiaoDien(cauHinh.giaoDien.ui).dang)
const daGhim = computed(() => cauHinh.dock.map(timUngDung).filter(Boolean))

/* Ứng dụng đang mở mà chưa ghim, gộp các cửa sổ của cùng một ứng dụng. */
const dangChay = computed(() => {
  const ra = new Map()
  for (const c of dangMo.value) {
    if (cauHinh.dock.includes(c.ungDung)) continue
    const khoa = c.ungDung ?? c.nhom
    if (!ra.has(khoa)) {
      const a = timUngDung(c.ungDung)
      ra.set(khoa, {
        id: khoa,
        ten: a?.ten ?? c.ten,
        anh: a?.anh ?? '/api/anh/cua-so?tay=' + c.tay,
        ghimDuoc: !!a,
      })
    }
  }
  return [...ra.values()]
})
const cuaSoCua = (id) => dangMo.value.filter((c) => (c.ungDung ?? c.nhom) === id)

const { keo, batDau, kieu, vuaKeo } = dungKeoDock({
  layDs: () => cauHinh.dock,
  chieu: () => ({ doc: doc.value, huong: cauHinh.boCuc.dock === 'trai' ? 1 : -1 }),
  xong: (ds) => dat('dock', ds),
})

function phongTo(e) {
  for (const n of thanh.value.querySelectorAll('.di')) {
    const r = n.getBoundingClientRect()
    const xa = doc.value
      ? Math.abs(e.clientY - r.top - r.height / 2)
      : Math.abs(e.clientX - r.left - r.width / 2)
    n.style.setProperty('--s', (1 + 0.42 * Math.max(0, 1 - xa / 120)).toFixed(3))
  }
}
const thuVe = () => thanh.value.querySelectorAll('.di').forEach((n) => n.style.setProperty('--s', 1))

/* Như thanh tác vụ: chưa mở thì mở, đang dùng thì thu nhỏ, nhiều cửa sổ thì chuyển vòng. */
function bam(a) {
  menu.value = null
  if (vuaKeo()) return
  const ds = cuaSoCua(a.id)
  if (!ds.length) return moUngDung(a)
  const i = ds.findIndex((c) => c.dangDung)
  if (i < 0) return dieuKhienCuaSo(ds[0].tay, 'hien')
  if (ds.length === 1) return dieuKhienCuaSo(ds[0].tay, 'thu')
  return dieuKhienCuaSo(ds[(i + 1) % ds.length].tay, 'hien')
}

function moMenu(e, a, daGhimRoi) {
  const r = e.currentTarget.getBoundingClientRect()
  const cho = { duoi: 'bottom', thanh: 'bottom', trai: 'left', phai: 'right' }[cauHinh.boCuc.dock]
  const sat = { bottom: innerHeight - r.top + 8, left: r.right + 10, right: innerWidth - r.left + 10 }[cho]
  menu.value = {
    a,
    daGhimRoi,
    ds: cuaSoCua(a.id),
    kieu: {
      [cho]: sat + 'px',
      [doc.value ? 'top' : 'left']: (doc.value ? r.top : Math.max(8, r.left - 60)) + 'px',
    },
  }
}
function chon(viec) {
  const { a, ds } = menu.value
  menu.value = null
  if (viec === 'mo') moUngDung(a)
  if (viec === 'ghim') ghim(a.id)
  if (viec === 'bo') boGhim(a.id)
  if (viec === 'dong') ds.forEach((c) => dieuKhienCuaSo(c.tay, 'dong'))
}
</script>

<template>
  <div class="vung" :class="{ an: cauHinh.boCuc.anDock }" @pointerleave="menu = null">
    <nav ref="thanh" class="dock" aria-label="Thanh ứng dụng" @pointermove="phongTo" @pointerleave="thuVe">
      <button
        v-for="a in daGhim"
        :key="a.id"
        class="di"
        :class="{ keo: keo.id === a.id, ra: keo.id === a.id && keo.ra, mo: cuaSoCua(a.id).length }"
        :style="kieu(a.id, doc)"
        :data-ghim="a.id"
        :aria-label="a.ten"
        @pointerdown="batDau($event, a.id, thanh)"
        @click="bam(a)"
        @contextmenu.prevent="moMenu($event, a, true)"
      >
        <OUngDung :ung-dung="a" /><em>{{ a.ten }}</em>
      </button>
      <i v-if="dangChay.length" class="sep" />
      <button
        v-for="a in dangChay"
        :key="a.id"
        class="di mo"
        :aria-label="a.ten"
        @click="bam(a)"
        @contextmenu.prevent="moMenu($event, a, false)"
      >
        <OUngDung :ung-dung="a" /><em>{{ a.ten }}</em>
      </button>
      <i class="sep" />
      <button class="di" aria-label="Tất cả ứng dụng" @click="moCuaSo('kho')">
        <span class="ai start" :class="dang"><Icon ten="layout-grid" /></span><em>Tất cả ứng dụng</em>
      </button>
      <button class="di them" aria-label="Tùy chỉnh thanh ứng dụng" @click="moCuaSo('kho', { sapXep: true })">
        <span><Icon ten="plus" /></span><em>Tùy chỉnh thanh ứng dụng</em>
      </button>
    </nav>
    <div v-if="menu" class="menu" role="menu" :style="menu.kieu">
      <button
        v-for="c in menu.ds"
        :key="c.tay"
        role="menuitem"
        @click="(dieuKhienCuaSo(c.tay, 'hien'), (menu = null))"
      >
        {{ c.ten }}
      </button>
      <button v-if="menu.a.trang || timUngDung(menu.a.id)" role="menuitem" @click="chon('mo')">
        Mở cửa sổ mới
      </button>
      <button v-if="menu.daGhimRoi" role="menuitem" @click="chon('bo')">Bỏ khỏi thanh ứng dụng</button>
      <button v-else-if="menu.a.ghimDuoc" role="menuitem" @click="chon('ghim')">
        Ghim vào thanh ứng dụng
      </button>
      <button v-if="menu.ds.length" role="menuitem" @click="chon('dong')">Đóng cửa sổ</button>
    </div>
  </div>
</template>

<style scoped src="./thanh-ung-dung.css"></style>
