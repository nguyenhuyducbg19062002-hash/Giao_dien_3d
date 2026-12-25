<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { doc, dongCuaSo, gui, moCuaSo, nghe } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import OUngDung from '@/chung/OUngDung.vue'
import { locUngDung, moUngDung, taiUngDung, tatCaUngDung, timUngDung } from '@/chung/ung-dung.js'
import { dungLam } from '@/chung/lam.js'
import { dungChonPhim } from '@/tinh-nang/kho-ung-dung/chon-phim.js'
import { moGo } from '@/tinh-nang/kho-ung-dung/cai-go.js'
import MenuChuot from '@/tinh-nang/kho-ung-dung/MenuChuot.vue'
import { dungUngDungMoi } from '@/tinh-nang/kho-ung-dung/moi.js'
import LichHomNay from './LichHomNay.vue'
import MenuNguon from './MenuNguon.vue'
import TepGanDay from './TepGanDay.vue'

const SO_O = 10
const chu = ref('')
const oTim = ref(null)
const khung = ref(null)
const tep = ref([])
const nguonMo = ref(false)
const menuChuot = ref(null)
const { loi, lam } = dungLam()
const { laMoi, daMo } = dungUngDungMoi()

const dangTim = computed(() => !!chu.value.trim())
const ds = computed(() => {
  if (dangTim.value) return locUngDung(tatCaUngDung.value, chu.value).slice(0, SO_O * 2)
  const ghim = cauHinh.dock.map(timUngDung).filter(Boolean)
  const them = tatCaUngDung.value.filter((a) => a.trang && !cauHinh.dock.includes(a.id))
  return [...ghim, ...them].slice(0, SO_O)
})

const dong = () => dongCuaSo('menu')
async function roiDong(viec) {
  menuChuot.value = null
  if (!(await lam(viec))) return false
  dong()
  return true
}
async function mo(a) {
  if (await roiDong(() => moUngDung(a))) daMo(a.id)
}
function dongMenuCon() {
  nguonMo.value = false
  menuChuot.value = null
}
const { chon, phim } = dungChonPhim({ khung, ds, mo })
watch(chu, () => (chon.value = dangTim.value ? 0 : -1))

function moLai() {
  chu.value = ''
  chon.value = -1
  loi.value = ''
  dongMenuCon()
  lam(taiUngDung)
  doc('tep/gan-day').then(
    (d) => (tep.value = (d ?? []).slice(0, 4)),
    () => (tep.value = []),
  )
  nextTick(() => oTim.value.focus())
}
function bamPhim(e) {
  if (e.key === 'Escape' && !e.isComposing) {
    if (!nguonMo.value && !menuChuot.value) return dong()
    dongMenuCon()
    return oTim.value.focus()
  }
  if (e.target === oTim.value && phim(e)) e.preventDefault()
}
nghe('hien', moLai)
/* Nghe ở window: nút đang có tiêu điểm mà biến mất thì phím không còn đi qua khung này. */
onMounted(() => {
  addEventListener('keydown', bamPhim)
  moLai()
})
onBeforeUnmount(() => removeEventListener('keydown', bamPhim))
</script>

<template>
  <main role="dialog" aria-label="Menu chính" @click="dongMenuCon">
    <input
      ref="oTim"
      :value="chu"
      type="text"
      class="tim"
      placeholder="Tìm ứng dụng"
      aria-label="Tìm ứng dụng"
      autocomplete="off"
      spellcheck="false"
      @input="chu = $event.target.value"
    />
    <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
    <div class="giua">
      <div class="sh">
        <b>{{ dangTim ? 'Kết quả' : 'Đã ghim' }}</b>
        <button class="sec" @click="roiDong(() => moCuaSo('kho'))">Tất cả ứng dụng</button>
      </div>
      <div ref="khung" class="luoi">
        <button
          v-for="(a, i) in ds"
          :key="a.id"
          data-o
          :class="{ chon: i === chon }"
          :title="a.ten"
          @click="mo(a)"
          @contextmenu.prevent="menuChuot = { ungDung: a, x: $event.clientX, y: $event.clientY }"
        >
          <OUngDung :ung-dung="a" /><span class="ten">{{ a.ten }}</span>
          <em v-if="laMoi(a.id)">Mới</em>
        </button>
        <p v-if="!ds.length" class="none">Không có ứng dụng nào tên như vậy.</p>
      </div>
      <template v-if="!dangTim">
        <div class="sh"><b>Tệp gần đây</b></div>
        <TepGanDay :ds="tep" @mo="(t) => roiDong(() => gui('tep/mo', { duong: t.duong }))" />
      </template>
    </div>
    <div class="duoi">
      <LichHomNay @mo="roiDong(() => moCuaSo('lich'))" />
      <div class="gat">
        <label class="cg">
          <b>Không làm phiền</b>
          <input
            type="checkbox"
            class="sw"
            :checked="cauHinh.thongBao.imLang"
            @change="dat('thongBao', { imLang: $event.target.checked })"
          />
        </label>
        <label class="cg">
          <b>Hình động</b>
          <input
            type="checkbox"
            class="sw"
            :checked="cauHinh.giaoDien.chay"
            @change="dat('giaoDien', { chay: $event.target.checked })"
          />
        </label>
      </div>
      <div class="nut">
        <button @click="roiDong(() => moCuaSo('cai-dat'))"><Icon ten="settings" />Cài đặt</button>
        <button @click="roiDong(() => moCuaSo('tep'))"><Icon ten="folder" />Tệp</button>
        <button @click="roiDong(() => gui('man-hinh-cho'))"><Icon ten="lock" />Màn hình chờ</button>
        <button :aria-expanded="nguonMo" @click.stop="nguonMo = !nguonMo"><Icon ten="power" />Nguồn</button>
        <MenuNguon v-model:mo="nguonMo" @click.stop @lam="(v) => roiDong(v.lam)" />
      </div>
    </div>
    <MenuChuot
      v-if="menuChuot"
      :key="menuChuot.ungDung.id"
      v-bind="menuChuot"
      @mo="mo"
      @go="(a) => roiDong(() => moGo(a))"
      @dong="dongMenuCon"
    />
  </main>
</template>

<style scoped src="./menu.css"></style>
