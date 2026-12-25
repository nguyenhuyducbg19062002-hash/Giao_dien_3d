<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { LOAI } from './danh-sach.js'

const props = defineProps({ giaoDien: { type: Object, required: true } })
const emit = defineEmits(['sua', 'xoa'])

const DANG = { muot: 'Bo góc', tron: 'Tròn', bong: 'Bong bóng', lucgiac: 'Lục giác', la: 'Chiếc lá' }
const loai = ['Của bạn', ...LOAI.filter((l) => l !== 'Của bạn')]
const chac = ref(false)
let hen = 0

function datTen(o) {
  const ten = o.value.trim()
  if (ten && ten !== props.giaoDien.ten) emit('sua', { ten })
  else o.value = props.giaoDien.ten
}

function xoa() {
  if (chac.value) return emit('xoa')
  chac.value = true
  hen = setTimeout(() => (chac.value = false), 5000)
}
onBeforeUnmount(() => clearTimeout(hen))
</script>

<template>
  <div class="opt">
    <label>
      Tên
      <input
        class="ten"
        type="text"
        maxlength="40"
        :value="giaoDien.ten"
        @change="datTen($event.target)"
        @keydown.enter="$event.target.blur()"
      />
    </label>
    <label>
      Thể loại
      <select :value="giaoDien.loai" @change="emit('sua', { loai: $event.target.value })">
        <option v-for="l in loai" :key="l">{{ l }}</option>
      </select>
    </label>
    <label>
      Biểu tượng
      <select :value="giaoDien.dang" @change="emit('sua', { dang: $event.target.value })">
        <option v-for="(ten, d) in DANG" :key="d" :value="d">{{ ten }}</option>
      </select>
    </label>
    <button class="sec r" @click="xoa">{{ chac ? 'Bấm lần nữa để xóa' : 'Xóa' }}</button>
  </div>
</template>

<style scoped>
.opt .ten {
  width: 190px;
  height: auto;
  border: 0;
  border-radius: 12px;
  background: var(--field);
  padding: 7px 12px;
}
</style>
