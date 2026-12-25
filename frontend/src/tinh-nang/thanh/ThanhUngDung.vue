<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import OUngDung from '@/chung/OUngDung.vue'
import { dangMo, dieuKhienCuaSo, moUngDung, timUngDung } from '@/chung/ung-dung.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { coVua } from './co-dock.js'
import { cuaSoCua, gopDangChay } from './dang-chay.js'
import { dungKeoDock, ghepThuTu } from './keo-dock.js'
import MenuUngDung from './MenuUngDung.vue'

/* Sát mép dưới: hai đầu là tên app và đồng hồ của thanh trên. */
const CHO_HAI_DAU = 2 * 440
const thanh = ref(null)
const menu = ref(null)
const khung = ref({ rong: innerWidth, cao: innerHeight })
const doc = computed(() => ['trai', 'phai'].includes(cauHinh.boCuc.dock))
const dang = computed(() => timGiaoDien(cauHinh.giaoDien.ui).dang)
const daGhim = computed(() => cauHinh.dock.map(timUngDung).filter(Boolean))
const cua = (id) => cuaSoCua(dangMo.value, id)

const dangChay = ref([])
watch(
  [dangMo, daGhim],
  () => (dangChay.value = gopDangChay(dangMo.value, cauHinh.dock, dangChay.value, timUngDung)),
  { immediate: true },
)

const kichThuoc = computed(() => {
  const { rong, cao } = khung.value
  const c = coVua({
    muon: cauHinh.boCuc.co,
    dai: doc.value ? cao : rong - (cauHinh.boCuc.dock === 'thanh' ? CHO_HAI_DAU : 0),
    soO: daGhim.value.length + dangChay.value.length + 1,
    soVach: dangChay.value.length ? 2 : 1,
  })
  return { '--dz': c.co + 'px', gap: c.khe + 'px' }
})
const doKhung = () => (khung.value = { rong: innerWidth, cao: innerHeight })
onMounted(() => addEventListener('resize', doKhung))
onBeforeUnmount(() => removeEventListener('resize', doKhung))

const { keo, batDau, kieu, vuaKeo } = dungKeoDock({
  layDs: () => daGhim.value.map((a) => a.id),
  chieu: () => ({ doc: doc.value, huong: cauHinh.boCuc.dock === 'trai' ? 1 : -1 }),
  xong: (ds, id) => dat('dock', ghepThuTu(cauHinh.dock, ds, id)),
})

const cacO = () => thanh.value.querySelectorAll('.di')
function phongTo(e) {
  if (menu.value || keo.id) return
  for (const n of cacO()) {
    const r = n.getBoundingClientRect()
    const xa = doc.value
      ? Math.abs(e.clientY - r.top - r.height / 2)
      : Math.abs(e.clientX - r.left - r.width / 2)
    n.style.setProperty('--s', (1 + 0.42 * Math.max(0, 1 - xa / 120)).toFixed(3))
  }
}
const thuVe = () => cacO().forEach((n) => n.style.setProperty('--s', 1))

/* Như thanh tác vụ: chưa mở thì mở, đang dùng thì thu nhỏ, nhiều cửa sổ thì chuyển vòng. */
function bam(a) {
  if (vuaKeo()) return
  menu.value = null
  const ds = cua(a.id)
  if (!ds.length) return moUngDung(a)
  const i = ds.findIndex((c) => c.dangDung)
  if (i < 0) return dieuKhienCuaSo(ds[0].tay, 'hien')
  if (ds.length === 1) return dieuKhienCuaSo(ds[0].tay, 'thu')
  return dieuKhienCuaSo(ds[(i + 1) % ds.length].tay, 'hien')
}

function moMenu(e, ungDung, ghimRoi) {
  thuVe()
  const o = e.currentTarget.getBoundingClientRect()
  const t = thanh.value.getBoundingClientRect()
  const kieuMenu = {}
  if (doc.value) {
    kieuMenu.width = '150px'
    if (cauHinh.boCuc.dock === 'trai') kieuMenu.left = t.right + 5 + 'px'
    else kieuMenu.right = innerWidth - t.left + 5 + 'px'
    if (o.top < innerHeight / 2) kieuMenu.top = Math.max(8, o.top) + 'px'
    else kieuMenu.bottom = Math.max(8, innerHeight - o.bottom) + 'px'
  } else {
    kieuMenu.bottom = innerHeight - t.top + 2 + 'px'
    kieuMenu.left = Math.max(8, Math.min(innerWidth - 628, o.left - 60)) + 'px'
  }
  menu.value = { ungDung, ghimRoi, kieu: kieuMenu }
}
</script>

<template>
  <div class="vung" :class="{ an: cauHinh.boCuc.anDock, giu: menu || keo.id }" @pointerleave="menu = null">
    <nav
      ref="thanh"
      class="dock"
      aria-label="Thanh ứng dụng"
      :style="kichThuoc"
      @pointermove="phongTo"
      @pointerleave="thuVe"
    >
      <button
        v-for="a in daGhim"
        :key="a.id"
        class="di"
        :class="{ keo: keo.id === a.id, ra: keo.id === a.id && keo.ra, mo: cua(a.id).length }"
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
    <MenuUngDung
      v-if="menu"
      :ung-dung="menu.ungDung"
      :cua-so="cua(menu.ungDung.id)"
      :da-ghim="menu.ghimRoi"
      :ngang="!doc"
      :style="menu.kieu"
      @xong="menu = null"
    />
  </div>
</template>

<style scoped src="./thanh-ung-dung.css"></style>
