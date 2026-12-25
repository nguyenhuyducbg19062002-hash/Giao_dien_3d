<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { dongCuaSo, nghe } from '@/api.js'
import { MAC_DINH, dat } from '@/chung/cau-hinh.js'
import { nhanThamSo } from '@/chung/tham-so.js'
import { locUngDung, moUngDung, taiUngDung, tatCaUngDung } from '@/chung/ung-dung.js'
import { dungLam } from '@/chung/lam.js'
import { moGo, moTimVaCai } from './cai-go.js'
import { dungChonPhim } from './chon-phim.js'
import MenuChuot from './MenuChuot.vue'
import { dungUngDungMoi } from './moi.js'
import Icon from '@/chung/Icon.vue'
import NhomUngDung from './NhomUngDung.vue'
import { chiaNhom } from './nhom.js'

const TAT_CA = 'Tất cả'
const chu = ref('')
const nhom = ref(TAT_CA)
const sapXep = ref(false)
const oTim = ref(null)
const khung = ref(null)
const menu = ref(null)
const { loi, lam } = dungLam()
const { laMoi, daMo } = dungUngDungMoi()

const dangTim = computed(() => !!chu.value.trim())
const nhomCo = computed(() => [TAT_CA, ...chiaNhom(tatCaUngDung.value).map((n) => n.ten)])
const cacNhom = computed(() => {
  if (dangTim.value) return [{ ten: '', ds: locUngDung(tatCaUngDung.value, chu.value) }]
  if (nhom.value !== TAT_CA) return [{ ten: '', ds: tatCaUngDung.value.filter((a) => a.nhom === nhom.value) }]
  return chiaNhom(tatCaUngDung.value)
})
const phang = computed(() => cacNhom.value.flatMap((n) => n.ds))

const dong = () => dongCuaSo('kho')
async function roiDong(viec) {
  menu.value = null
  if (!(await lam(viec))) return false
  dong()
  return true
}
async function mo(a) {
  if (await roiDong(() => moUngDung(a))) daMo(a.id)
}
const { chon, phim } = dungChonPhim({ khung, ds: phang, mo })
const dangChon = computed(() => phang.value[chon.value]?.id ?? null)
watch([chu, nhom], () => (chon.value = dangTim.value ? 0 : -1))

function moLai() {
  chu.value = ''
  nhom.value = TAT_CA
  sapXep.value = false
  chon.value = -1
  menu.value = null
  loi.value = ''
  lam(taiUngDung)
  khung.value.scrollTop = 0
  nextTick(() => oTim.value.focus())
}
function dongMenu() {
  menu.value = null
  oTim.value.focus()
}
function bamPhim(e) {
  if (e.key === 'Escape' && !e.isComposing) return menu.value ? dongMenu() : dong()
  if (menu.value) return
  if (e.target.tagName === 'SELECT') return
  if (e.target !== oTim.value && e.target.tagName === 'BUTTON' && e.key === 'Enter') return
  if (phim(e)) return e.preventDefault()
  if (e.key.length === 1 && e.key !== ' ' && !e.ctrlKey && !e.altKey && !e.metaKey) oTim.value.focus()
}
/* Đang sắp xếp thì bấm trượt trong một nhóm không làm mất bảng. */
function bamNen(e) {
  if (menu.value) return dongMenu()
  if (!e.target.closest(sapXep.value ? 'button, select, input, section, .nhom' : 'button, select, input'))
    dong()
}
function chonNhom(n) {
  nhom.value = n
  chu.value = ''
}

const thoiNghe = nghe('hien', moLai)
onMounted(() => {
  moLai()
  nhanThamSo('kho', (t) => (sapXep.value = !!t.sapXep))
  addEventListener('keydown', bamPhim)
})
onBeforeUnmount(() => {
  thoiNghe()
  removeEventListener('keydown', bamPhim)
})
</script>

<template>
  <main ref="khung" role="dialog" aria-label="Tất cả ứng dụng" @click="bamNen">
    <input
      ref="oTim"
      :value="chu"
      type="text"
      class="tim"
      placeholder="Gõ tên ứng dụng"
      aria-label="Tìm ứng dụng"
      autocomplete="off"
      spellcheck="false"
      @input="chu = $event.target.value"
    />
    <div class="nhom">
      <button
        v-for="n in nhomCo"
        :key="n"
        :class="{ on: n === nhom && !dangTim }"
        :aria-pressed="n === nhom && !dangTim"
        @click="chonNhom(n)"
      >
        {{ n }}
      </button>
      <button class="xep" :class="{ on: sapXep }" @click="sapXep = !sapXep">
        {{ sapXep ? 'Xong' : 'Sắp xếp' }}
      </button>
      <button class="cai" @click="roiDong(moTimVaCai)"><Icon ten="download" />Cài ứng dụng</button>
      <button v-if="sapXep" @click="dat('dock', [...MAC_DINH.dock])">Thanh ứng dụng về mặc định</button>
      <p v-if="sapXep">
        Bấm Ghim để đưa ứng dụng xuống thanh ứng dụng. Kéo biểu tượng trên thanh để đổi chỗ, kéo ra ngoài để
        bỏ.
      </p>
    </div>
    <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
    <div v-if="phang.length" class="cac-nhom">
      <NhomUngDung
        v-for="n in cacNhom"
        :key="n.ten"
        :ten="n.ten"
        :ds="n.ds"
        :sap-xep="sapXep"
        :dang-chon="dangChon"
        :la-moi="laMoi"
        @mo="mo"
        @menu="(m) => (menu = m)"
      />
    </div>
    <p v-else class="none">Không có ứng dụng nào tên như vậy. Thử gõ ngắn hơn.</p>
    <MenuChuot
      v-if="menu"
      :key="menu.ungDung.id"
      v-bind="menu"
      @mo="mo"
      @go="(a) => roiDong(() => moGo(a))"
      @dong="dongMenu"
    />
  </main>
</template>

<style scoped src="./kho.css"></style>
