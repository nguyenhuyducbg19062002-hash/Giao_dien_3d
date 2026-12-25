<script setup>
import Icon from '@/chung/Icon.vue'
import { loaiCua } from './lien-ket.js'

defineProps({
  ds: { type: Array, required: true },
  dangChon: { type: String, default: null },
})
defineEmits(['chon', 'mo-ung-dung', 'xoa'])
</script>

<template>
  <ul>
    <li v-for="x in ds" :key="x.ma" :class="{ dang: x.ma === dangChon }">
      <button class="bs" :aria-pressed="x.ma === dangChon" @click="$emit('chon', x.ma)">
        <span class="bi"><Icon ten="headphones" /></span>
        <span class="chu"
          ><b>{{ x.ten }}</b
          ><small>{{ loaiCua(x.ma) }}</small></span
        >
      </button>
      <button
        class="wb"
        :aria-label="'Nghe ' + x.ten + ' trong Spotify'"
        title="Nghe trong Spotify"
        @click="$emit('mo-ung-dung', x.ma)"
      >
        <Icon ten="external-link" />
      </button>
      <button class="wb" :aria-label="'Xóa ' + x.ten" title="Xóa khỏi danh sách" @click="$emit('xoa', x.ma)">
        <Icon ten="trash-2" />
      </button>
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
  gap: 8px;
  padding: 3px 2px;
}
.bs {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 14px;
  text-align: left;
  border-radius: 16px;
  padding: 7px 10px;
}
.bs:hover,
.dang .bs {
  background: var(--field);
}
.chu {
  min-width: 0;
}
.chu > * {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
small {
  color: var(--soft);
  font-size: 13px;
}
.wb {
  flex: none;
}
</style>
