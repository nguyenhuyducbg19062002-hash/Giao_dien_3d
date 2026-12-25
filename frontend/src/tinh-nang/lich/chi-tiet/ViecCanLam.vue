<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import { go, sua } from '../kho-lich.js'
import OChu from '../phu/OChu.vue'
import { batViec, suaViec, themViec, xoaViec, xongCua } from '../viec-va-bai.js'

const props = defineProps({ l: { type: Object, required: true }, ngay: { type: String, required: true } })
const xong = computed(() => xongCua(props.l, props.ngay).viec)
function them(v) {
  const ten = v.target.value.trim()
  if (!ten) return
  sua(props.l.id, (x) => themViec(x, ten))
  v.target.value = ''
}
const goTen = (i, v) => v.trim() && go(props.l.id, 'viec' + i, (x) => suaViec(x, i, v.trim()))
</script>

<template>
  <h3>Việc cần làm</h3>
  <div v-for="(ten, i) in l.viec ?? []" :key="i" class="viec" :class="{ xong: xong.includes(i) }">
    <input
      type="checkbox"
      :checked="xong.includes(i)"
      :aria-label="'Xong ' + ten"
      @change="sua(l.id, (x) => batViec(x, ngay, i))"
    />
    <OChu class="ten" aria-label="Tên việc" :gia-tri="ten" @go="goTen(i, $event)" />
    <button class="wb" :aria-label="'Xóa ' + ten" title="Xóa" @click="sua(l.id, (x) => xoaViec(x, i))">
      <Icon ten="x" />
    </button>
  </div>
  <input class="o-nhap" aria-label="Thêm việc" placeholder="Thêm việc, bấm Enter" @keydown.enter="them" />
</template>

<style scoped>
h3 {
  font-size: 16px;
  font-weight: 800;
  margin: 20px 0 6px;
}
.viec {
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 3px 4px;
}
[type='checkbox'] {
  width: 19px;
  height: 19px;
  flex: none;
  accent-color: var(--m-me);
}
.ten {
  flex: 1;
  min-width: 0;
  border: 0;
  border-radius: 8px;
  padding: 2px 4px;
  background: none;
  font-weight: 600;
  text-overflow: ellipsis;
}
.xong .ten {
  color: var(--soft);
  text-decoration: line-through;
}
.wb {
  width: 24px;
  height: 24px;
  flex: none;
  background: none;
  color: var(--soft);
  opacity: 0;
}
.wb .i {
  width: 13px;
  height: 13px;
}
.viec:hover .wb,
.wb:focus-visible {
  opacity: 1;
}
</style>
