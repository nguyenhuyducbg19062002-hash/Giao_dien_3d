<script setup>
import { computed } from 'vue'
import HinhTep from './HinhTep.vue'
import { KHAY, RAC, dacBiet } from './duong-dan.js'
import { LOAI, coChu, lamGiaoDienDuoc, laNhacChuong, loaiTep, ngayChu } from './loai-tep.js'

const props = defineProps({
  chon: { type: Array, required: true },
  noi: { type: String, required: true },
  ten: { type: String, required: true },
  so: { type: Number, required: true },
})
defineEmits(['viec'])
const mot = computed(() => (props.chon.length === 1 ? props.chon[0] : null))
const tong = computed(() => props.chon.reduce((t, m) => t + m.co, 0))
const laRac = computed(() => props.noi === RAC)
const khay = computed(() =>
  props.noi === KHAY ? ['bo-khay', 'Bỏ khỏi khay'] : ['vao-khay', 'Cho vào khay tạm'],
)
</script>

<template>
  <aside aria-label="Chi tiết tệp">
    <template v-if="mot">
      <HinhTep :key="mot.duong" :muc="mot" lon />
      <b>{{ mot.ten }}</b>
      <p>
        {{ mot.thuMuc ? 'Thư mục' : LOAI[loaiTep(mot.ten)][0] + ', ' + coChu(mot.co) }}
        <br />{{ laRac ? 'Xóa: ' : '' }}{{ ngayChu(mot.sua) }}
        <template v-if="mot.goc"><br />Từng ở: {{ mot.goc }}</template>
      </p>
    </template>
    <template v-else-if="!chon.length">
      <b>{{ ten }}</b>
      <p>{{ so }} mục</p>
    </template>
    <template v-else>
      <b>{{ chon.length }} mục đã chọn</b>
      <p v-if="tong">Tổng cộng {{ coChu(tong) }}</p>
    </template>
    <template v-if="!chon.length">
      <button v-if="!dacBiet(noi)" class="sec day" @click="$emit('viec', 'thu-muc-moi')">Thư mục mới</button>
    </template>
    <button v-else-if="laRac" class="pri" @click="$emit('viec', 'khoi-phuc')">Khôi phục</button>
    <template v-else>
      <button v-if="mot" class="pri" @click="$emit('viec', 'mo')">Mở</button>
      <button v-if="mot && lamGiaoDienDuoc(mot)" class="sec" @click="$emit('viec', 'giao-dien')">
        Đặt làm giao diện
      </button>
      <button v-if="mot && laNhacChuong(mot)" class="sec" @click="$emit('viec', 'bao-thuc')">
        Dùng làm báo thức
      </button>
      <button class="sec" :class="{ day: !mot }" @click="$emit('viec', khay[0])">{{ khay[1] }}</button>
      <button v-if="noi !== KHAY" class="sec" @click="$emit('viec', 'xoa')">Xóa vào Thùng rác</button>
    </template>
  </aside>
</template>

<!-- Bảng luôn chiếm chỗ: nếu chỉ hiện khi chọn thì lưới dịch đi giữa hai lần bấm, bấm đúp trúng tệp khác. -->
<style scoped>
aside {
  width: 210px;
  flex: none;
  background: var(--field);
  --nen-to: var(--dac);
  border-radius: 22px;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 9px;
  overflow: auto;
  scrollbar-width: thin;
}
aside > :deep(.hinh) {
  flex: none;
}
b {
  overflow-wrap: anywhere;
  font-size: 15.5px;
}
p {
  color: var(--soft);
  font-size: 13.5px;
  overflow-wrap: anywhere;
}
.sec {
  background: var(--panel);
  justify-content: center;
  padding: 9px 10px;
}
.pri {
  padding: 10px;
}
.pri,
.day {
  margin-top: auto;
}
@container tep (max-width: 900px) {
  aside {
    display: none;
  }
}
</style>
