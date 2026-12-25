<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import { go, sua } from '../kho-lich.js'
import OChu from '../phu/OChu.vue'
import { DON_VI, ghepHiep, suaBai, suaHiep, tachHiep, themHiep, xoaBai, xoaHiep } from '../viec-va-bai.js'

const props = defineProps({ l: { type: Object, required: true }, so: { type: Number, required: true } })
const emit = defineEmits(['xong'])
const bai = computed(() => props.l.baiTap[props.so])
const hiep = computed(() => bai.value.hiep.map((chu) => ({ chu, tach: tachHiep(chu) })))

const goO = (o, ham) => go(props.l.id, 'bai' + props.so + o, ham)
const goTen = (v) => v.trim() && goO('ten', (x) => suaBai(x, props.so, { ten: v.trim() }))
const goNghi = (v) => /^\d{0,4}$/.test(v) && goO('nghi', (x) => suaBai(x, props.so, { nghi: Number(v) }))
const doiPhan = (j, phan) => (x) =>
  suaHiep(x, props.so, j, ghepHiep({ ...tachHiep(x.baiTap[props.so].hiep[j]), ...phan }))
const goSo = (j, v) => /^[1-9]\d{0,3}$/.test(v) && goO('so' + j, doiPhan(j, { so: Number(v) }))
const goKg = (j, v) =>
  /^(\d{1,4}([.,]\d{1,2})?)?$/.test(v) &&
  goO('kg' + j, doiPhan(j, { kg: Number(v.replace(',', '.')) || null }))
const goChu = (j, v) => v.trim() && goO('chu' + j, (x) => suaHiep(x, props.so, j, v.trim()))
const soKg = (kg) => (kg ? String(kg).replace('.', ',') : '')
function xoa() {
  emit('xong')
  sua(props.l.id, (x) => xoaBai(x, props.so))
}
function boHiep(j) {
  if (bai.value.hiep.length === 1) return xoa()
  sua(props.l.id, (x) => xoaHiep(x, props.so, j))
}
</script>

<template>
  <OChu class="o-nhap" aria-label="Tên bài tập" :gia-tri="bai.ten" @go="goTen" />
  <div v-for="(h, j) in hiep" :key="j" class="hang">
    <span>{{ j + 1 }}</span>
    <template v-if="h.tach">
      <OChu
        class="o-nhap so"
        inputmode="numeric"
        :aria-label="'Số của hiệp ' + (j + 1)"
        :gia-tri="h.tach.so"
        @go="goSo(j, $event)"
      />
      <select
        :aria-label="'Đơn vị của hiệp ' + (j + 1)"
        :value="h.tach.donVi"
        @change="sua(l.id, doiPhan(j, { donVi: $event.target.value }))"
      >
        <option v-for="d in DON_VI" :key="d">{{ d }}</option>
      </select>
      <OChu
        class="o-nhap so"
        inputmode="decimal"
        placeholder="–"
        :aria-label="'Cân nặng của hiệp ' + (j + 1)"
        :gia-tri="soKg(h.tach.kg)"
        @go="goKg(j, $event)"
      />kg
    </template>
    <OChu v-else class="o-nhap" :aria-label="'Hiệp ' + (j + 1)" :gia-tri="h.chu" @go="goChu(j, $event)" />
    <button class="wb" :aria-label="'Xóa hiệp ' + (j + 1)" title="Xóa hiệp" @click="boHiep(j)">
      <Icon ten="x" />
    </button>
  </div>
  <button class="them" @click="sua(l.id, (x) => themHiep(x, so))"><Icon ten="plus" />Thêm hiệp</button>
  <label class="hang nghi">
    Nghỉ giữa hiệp
    <OChu
      class="o-nhap so"
      inputmode="numeric"
      aria-label="Giây nghỉ"
      :gia-tri="bai.nghi ?? 0"
      @go="goNghi"
    />giây
  </label>
  <div class="cuoi">
    <button class="xoa" @click="xoa">Xóa bài</button>
    <button class="pri" @click="emit('xong')">Xong</button>
  </div>
</template>

<style scoped>
.o-nhap,
select {
  background: color-mix(in srgb, var(--ink) 8%, var(--base)) !important;
}
.hang {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 6px;
  font-weight: 600;
}
.hang > span {
  width: 14px;
  color: var(--soft);
}
.hang .so {
  width: 50px;
  flex: none;
  padding-inline: 6px;
  text-align: center;
}
.hang select {
  flex: 1;
  min-width: 0;
  padding-inline: 8px 0;
  border-right-width: 6px;
}
.wb {
  width: 24px;
  height: 24px;
  flex: none;
  margin-left: auto;
  background: none;
  color: var(--soft);
}
.wb .i {
  width: 13px;
  height: 13px;
}
.them {
  display: flex;
  gap: 6px;
  align-items: center;
  padding: 8px 0 2px;
  font-weight: 700;
  color: var(--soft);
}
.them:hover,
.xoa:hover {
  color: var(--ink);
}
.cuoi {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}
.xoa {
  color: var(--soft);
  font-weight: 700;
}
.pri {
  padding: 7px 18px;
}
</style>
