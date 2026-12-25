<script setup>
import { ref } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import { doiCho, donNut, NUT_MAC_DINH } from './nut.js'

const phat = defineEmits(['xong'])
let ma = 0
const banNhap = (ds) => ds.map((n) => ({ ...n, ma: ++ma }))
const ds = ref(banNhap(cauHinh.terminal.nut ?? NUT_MAC_DINH))
const thuMuc = ref(cauHinh.terminal.thuMuc ?? '')
const veGoc = ref(false)
const loi = ref('')
const maMoi = ref(0)
const vVaoNgay = { mounted: (el, { value }) => value && el.focus() }

function them() {
  maMoi.value = ++ma
  ds.value.push({ ten: '', lenh: '', ma })
}
function macDinh() {
  ds.value = banNhap(NUT_MAC_DINH)
  veGoc.value = true
}
async function luu() {
  const nut = donNut(ds.value)
  const nhuGoc = veGoc.value && JSON.stringify(nut) === JSON.stringify(NUT_MAC_DINH)
  try {
    await dat('terminal', { nut: nhuGoc ? null : nut, thuMuc: thuMuc.value.trim() || null })
    phat('xong')
  } catch (e) {
    loi.value = e.message
  }
}
</script>

<template>
  <section aria-label="Sửa nút" @keydown.esc="phat('xong')">
    <ul>
      <li v-for="(n, i) in ds" :key="n.ma">
        <input
          v-model="n.ten"
          v-vao-ngay="n.ma === maMoi"
          class="ten"
          maxlength="40"
          placeholder="Tên nút"
          aria-label="Tên nút"
        />
        <input v-model="n.lenh" class="lenh" placeholder="Lệnh" aria-label="Lệnh" spellcheck="false" />
        <button class="wb len" :disabled="!i" aria-label="Đưa lên" @click="ds = doiCho(ds, i, -1)">
          <Icon ten="chevron-right" />
        </button>
        <button
          class="wb xuong"
          :disabled="i === ds.length - 1"
          aria-label="Đưa xuống"
          @click="ds = doiCho(ds, i, 1)"
        >
          <Icon ten="chevron-right" />
        </button>
        <button class="wb" :aria-label="'Xóa nút ' + n.ten" @click="ds.splice(i, 1)">
          <Icon ten="trash-2" />
        </button>
      </li>
    </ul>
    <button class="sec" @click="them"><Icon ten="plus" />Thêm nút</button>
    <label>
      Thư mục khi mở terminal
      <input v-model="thuMuc" placeholder="Để trống là thư mục của bạn" spellcheck="false" />
    </label>
    <p v-if="loi" role="alert" class="loi">{{ loi }}</p>
    <footer>
      <button class="sec" @click="macDinh">Về nút ban đầu</button>
      <button class="sec phai" @click="phat('xong')">Hủy</button>
      <button class="pri" @click="luu">Lưu</button>
    </footer>
  </section>
</template>

<style scoped>
section {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 4px 22px 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  scrollbar-width: thin;
  scrollbar-color: #ffffff40 #0000;
}
ul {
  list-style: none;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
li {
  display: flex;
  gap: 8px;
  align-items: center;
}
input {
  border: 0;
  border-radius: 14px;
  background: var(--field);
  padding: 8px 12px;
  min-width: 0;
}
input::placeholder {
  color: #b9b2d6;
}
.ten {
  flex: 2;
}
.lenh {
  flex: 3;
  font-family: 'Cascadia Mono', Consolas, monospace;
  font-weight: 500;
}
.wb {
  flex: none;
}
.wb:disabled {
  opacity: 0.35;
  pointer-events: none;
}
.wb:hover,
.sec:hover {
  background: var(--ta);
  color: #1c1836;
}
.len :deep(.i) {
  rotate: -90deg;
}
.xuong :deep(.i) {
  rotate: 90deg;
}
.sec {
  align-self: flex-start;
}
label {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
footer {
  display: flex;
  gap: 8px;
  align-items: center;
}
.phai {
  margin-left: auto;
}
.pri {
  background: var(--ta);
  color: #1c1836;
}
.loi {
  color: #ff9d9d;
}
@media (max-width: 620px) {
  li {
    flex-wrap: wrap;
  }
  .lenh {
    order: 5;
    flex: 1 0 100%;
  }
}
</style>
