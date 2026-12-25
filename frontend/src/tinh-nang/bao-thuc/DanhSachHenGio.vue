<script setup>
import { computed } from 'vue'
import { bayGio } from '@/chung/dong-ho.js'
import Icon from '@/chung/Icon.vue'
import { CHUONG } from './am-thanh.js'
import { gioMuc, moTaLap, xepTheoGio } from './du-lieu.js'
import { nhacCuaBan } from './nhac.js'

const props = defineProps({
  ds: { type: Array, required: true },
  k: { type: String, required: true },
  dangSua: { type: String, default: null },
})
defineEmits(['sua', 'bat', 'xoa'])

const tenAm = (id) => CHUONG[id]?.ten ?? nhacCuaBan.value.find((n) => n.id === id)?.ten ?? CHUONG.nhe.ten
const muc = computed(() =>
  xepTheoGio(props.ds, props.k).map((x) => ({
    x,
    gio: gioMuc(x),
    ten: x.ten || 'Báo thức',
    moTa: moTaLap(x, bayGio.value.getTime()) + (props.k === 'bt' ? ', ' + tenAm(x.am) : ''),
  })),
)
</script>

<template>
  <ul>
    <li v-for="m in muc" :key="m.x.id" :class="{ off: !m.x.bat, dang: m.x.id === dangSua }">
      <button class="bs" :aria-label="'Sửa ' + m.ten" @click="$emit('sua', m.x)">
        <strong>{{ m.gio }}</strong>
        <span>
          <b>{{ m.ten }}</b>
          <small>{{ m.moTa }}</small>
        </span>
      </button>
      <input
        type="checkbox"
        class="sw"
        :aria-label="'Bật ' + m.ten"
        :checked="m.x.bat"
        @change="$emit('bat', m.x, $event.target.checked)"
      />
      <button class="wb" :aria-label="'Xóa ' + m.ten" title="Xóa" @click="$emit('xoa', m.x)">
        <Icon ten="trash-2" />
      </button>
    </li>
    <li v-if="!muc.length" class="tr">
      {{
        k === 'bt'
          ? 'Chưa có báo thức. Chọn giờ rồi bấm Thêm báo thức.'
          : 'Chưa có nhắc nhở. Ghi việc cần nhắc rồi bấm Thêm nhắc nhở.'
      }}
    </li>
  </ul>
</template>

<style scoped>
ul {
  list-style: none;
  padding: 0;
}
li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 2px;
}
.bs {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 16px;
  text-align: left;
  border-radius: 16px;
  padding: 7px 10px;
}
.bs:hover,
.dang .bs {
  background: var(--field);
}
strong {
  font-size: 27px;
  font-weight: 400;
  flex: none;
  width: 80px;
}
.bs span {
  min-width: 0;
}
.bs b {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
small {
  font-size: 13px;
  color: var(--soft);
}
.off .bs {
  opacity: 0.62;
}
</style>
