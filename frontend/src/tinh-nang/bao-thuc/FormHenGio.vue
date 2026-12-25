<script setup>
import { computed, nextTick, ref, useTemplateRef, watch } from 'vue'
import { bayGio } from '@/chung/dong-ho.js'
import ChonAmThanh from './ChonAmThanh.vue'
import ChonThu from './ChonThu.vue'
import { CHUONG } from './am-thanh.js'
import { formMoi, formTu, taoMuc, thuNgayDai } from './du-lieu.js'
import { nhacCuaBan } from './nhac.js'

const props = defineProps({
  k: { type: String, required: true },
  dangSua: { type: Object, default: null },
  /** id bản nhạc vừa gửi sang từ cửa sổ Tệp */
  nhac: { type: String, default: '' },
})
const emit = defineEmits(['luu', 'huy', 'nhan-tin'])

const NHAC_SAU = [
  { phut: 5, ten: '5 phút' },
  { phut: 15, ten: '15 phút' },
  { phut: 30, ten: '30 phút' },
  { phut: 60, ten: '1 giờ' },
]
const hai = (n) => String(n).padStart(2, '0')
const oTen = useTemplateRef('oTen')
const f = ref(formMoi(Date.now()))
const laBaoThuc = computed(() => props.k === 'bt')

const phan = (i) =>
  computed({
    get: () => f.value.time.split(':')[i],
    set: (v) => (f.value.time = f.value.time.split(':').with(i, v).join(':')),
  })
const gio = phan(0)
const phut = phan(1)

function lamMoi() {
  const x = props.dangSua
  f.value = x ? formTu(x, Date.now()) : formMoi(Date.now())
  if (!CHUONG[f.value.am] && !nhacCuaBan.value.some((n) => n.id === f.value.am)) f.value.am = 'nhe'
}
watch(() => [props.k, props.dangSua?.id], lamMoi, { immediate: true })

watch(
  () => props.nhac && nhacCuaBan.value.some((n) => n.id === props.nhac),
  (co) => co && (f.value.am = props.nhac),
  { immediate: true },
)

function luu() {
  const { muc, loi } = taoMuc(f.value, props.k, props.dangSua?.id ?? crypto.randomUUID(), Date.now())
  if (loi) {
    emit('nhan-tin', loi)
    if (!f.value.ten.trim()) oTen.value.focus()
    return
  }
  emit('luu', muc)
  if (!props.dangSua) lamMoi()
}

function nhacSau(soPhut) {
  const ten = f.value.ten.trim() || 'Nhắc nhở'
  emit('luu', { id: crypto.randomUUID(), k: 'nn', ten, bat: true, luc: Date.now() + soPhut * 60000 })
  nextTick(lamMoi)
}
</script>

<template>
  <form class="bf" @submit.prevent="luu">
    <div class="r1">
      <span class="gio">
        <select v-model="gio" aria-label="Giờ">
          <option v-for="n in 24" :key="n">{{ hai(n - 1) }}</option></select
        >:<select v-model="phut" aria-label="Phút">
          <option v-for="n in 60" :key="n">{{ hai(n - 1) }}</option>
        </select>
      </span>
      <input
        ref="oTen"
        v-model="f.ten"
        class="ten"
        maxlength="60"
        autocomplete="off"
        aria-label="Tên"
        :placeholder="laBaoThuc ? 'Tên báo thức' : 'Cần nhắc việc gì?'"
      />
    </div>
    <ChonThu v-model="f.ngay" />
    <template v-if="laBaoThuc">
      <ChonAmThanh v-model="f.am" @nhan-tin="emit('nhan-tin', $event)" />
      <label class="r2">
        <span>Báo lại</span>
        <select v-model="f.lai">
          <option v-for="n in [5, 10, 15, 30]" :key="n" :value="n">Sau {{ n }} phút</option>
        </select>
        <small>Tự reo lại tối đa 3 lần nếu chưa tắt</small>
      </label>
    </template>
    <template v-else>
      <label v-if="!f.ngay.length" class="r2">
        <span>Ngày</span>
        <input v-model="f.ngayMotLan" type="date" :min="formMoi(bayGio.getTime() - 3600000).ngayMotLan" />
        <small v-if="f.ngayMotLan">{{ thuNgayDai(f.ngayMotLan) }}</small>
      </label>
      <div v-if="!dangSua" class="r2">
        <span>Nhắc sau</span>
        <div class="chips">
          <button v-for="n in NHAC_SAU" :key="n.phut" type="button" @click="nhacSau(n.phut)">
            {{ n.ten }}
          </button>
        </div>
      </div>
    </template>
    <div class="r2 cu">
      <button v-if="dangSua" type="button" class="sec" @click="emit('huy')">Hủy sửa</button>
      <button class="pri">
        {{ dangSua ? 'Lưu thay đổi' : laBaoThuc ? 'Thêm báo thức' : 'Thêm nhắc nhở' }}
      </button>
    </div>
  </form>
</template>

<style scoped>
.gio {
  display: flex;
  align-items: center;
  font-size: 28px;
  font-weight: 700;
  border-radius: 14px;
  background: var(--panel);
  padding: 0 8px;
}
.gio select {
  appearance: none;
  border: 0;
  background: none;
  padding: 5px 7px;
  text-align: center;
  border-radius: 10px;
  cursor: pointer;
}
.gio select:hover {
  background: var(--field);
}
.gio option {
  font-size: 16px;
}
.ten {
  flex: 1;
  min-width: 0;
  font-size: 16px;
}
small {
  color: var(--soft);
  font-size: 13px;
}
@media (max-width: 560px) {
  .bf :deep(.r2) {
    flex-wrap: wrap;
  }
  .bf :deep(.r2 > span) {
    flex-basis: 100%;
    padding: 0;
  }
}
</style>
