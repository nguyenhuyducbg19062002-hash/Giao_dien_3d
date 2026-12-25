<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, useTemplateRef, watch } from 'vue'
import { cauHinh } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import HoiLai from './HoiLai.vue'
import MotLenh from './MotLenh.vue'
import OGoLenh from './OGoLenh.vue'
import SuaNut from './SuaNut.vue'
import { NUT_MAC_DINH } from './nut.js'
import { dungPhien } from './phien.js'

const { cacMuc, noi, hoiLai, loi, dangChay, chay, traLoi, dung, don } = dungPhien()
const nut = computed(() => cauHinh.terminal.nut ?? NUT_MAC_DINH)
const sua = ref(false)
const khung = useTemplateRef('khung')
const oGo = useTemplateRef('oGo')
/* đang kéo lên xem phần cũ thì không giật về cuối */
let oCuoi = true

const dangBoiDen = () => !getSelection().isCollapsed
const vao = () => nextTick(() => oGo.value?.vao())

function bamNut(n) {
  oGo.value.nho(n.lenh)
  chay(n.lenh, { ten: n.ten })
  vao()
}
function dongY() {
  const { lenh, ten } = hoiLai.value
  chay(lenh, { ten, dongY: true })
  vao()
}
function cuon() {
  const k = khung.value
  oCuoi = k.scrollHeight - k.scrollTop - k.clientHeight < 40
}
function phim(v) {
  if (!v.ctrlKey || v.altKey || v.shiftKey) return
  const k = v.key.toLowerCase()
  if (k === 'c' && dangChay.value && !dangBoiDen() && v.target.selectionStart === v.target.selectionEnd) {
    v.preventDefault()
    dung()
  } else if (k === 'l') {
    v.preventDefault()
    don()
  }
}

watch(cacMuc, () => oCuoi && khung.value && (khung.value.scrollTop = khung.value.scrollHeight), {
  deep: true,
  flush: 'post',
})
watch(
  () => cacMuc.value.length,
  () => (oCuoi = true),
  { flush: 'pre' },
)
onMounted(() => {
  addEventListener('keydown', phim)
  vao()
})
onUnmounted(() => removeEventListener('keydown', phim))
</script>

<template>
  <main>
    <nav aria-label="Lệnh nhanh">
      <button v-for="(n, i) in nut" :key="i" :title="n.lenh" :disabled="dangChay || sua" @click="bamNut(n)">
        {{ n.ten }}
      </button>
      <button
        class="sua"
        :class="{ on: sua }"
        :aria-pressed="sua"
        aria-label="Sửa nút"
        title="Sửa nút"
        @click="sua = !sua"
      >
        <Icon ten="wrench" />
      </button>
    </nav>
    <SuaNut v-if="sua" @xong="((sua = false), vao())" />
    <template v-else>
      <div ref="khung" class="ra" role="log" @scroll="cuon" @click="dangBoiDen() || oGo.vao()">
        <MotLenh v-for="m in cacMuc" :key="m.khoa" :muc="m" />
      </div>
      <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
      <HoiLai v-if="hoiLai" :hoi="hoiLai" @dong-y="dongY" @thoi="((hoiLai = null), vao())" />
      <OGoLenh ref="oGo" :noi="noi" :dang-chay="dangChay" @chay="chay" @tra-loi="traLoi" @dung="dung" />
    </template>
  </main>
</template>

<style scoped>
main {
  --field: #ffffff24;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--tb);
  color: #f4f1ff;
}
nav {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  padding: 16px 20px 12px;
}
nav button {
  padding: 7px 14px;
  border-radius: 99px;
  background: #ffffff1f;
}
nav button:hover,
.on {
  background: var(--ta);
  color: #1c1836;
}
nav button:disabled {
  opacity: 0.45;
  pointer-events: none;
}
nav .sua {
  margin-left: auto;
  padding: 0 9px;
  min-height: 34px;
}
.sua :deep(.i) {
  width: 17px;
  height: 17px;
}
.ra {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 4px 22px;
  user-select: text;
  scrollbar-width: thin;
  scrollbar-color: #ffffff40 #0000;
}
.ra,
:deep(.go) {
  font:
    500 15px/1.5 'Cascadia Mono',
    Consolas,
    monospace;
}
.loi {
  padding: 4px 22px;
  color: #ff9d9d;
}
</style>
