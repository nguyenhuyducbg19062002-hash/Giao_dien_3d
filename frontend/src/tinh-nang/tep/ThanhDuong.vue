<script setup>
import { ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { KHAY, RAC } from './duong-dan.js'

defineProps({
  manh: { type: Array, required: true },
  noi: { type: String, required: true },
  luiDuoc: { type: Boolean, required: true },
  luoi: { type: Boolean, required: true },
  coKhay: { type: Boolean, required: true },
  nhan: { type: String, default: '' },
})
defineEmits(['lui', 'di', 'doi-kieu', 'don-khay', 'mo-rac', 'xuong', 'keo-qua', 'keo-ra', 'tha'])
const chu = defineModel('chu', { type: String, required: true })
const sap = defineModel('sap', { type: String, required: true })
const o = ref(null)
defineExpose({ tim: () => o.value.select() })
</script>

<template>
  <div class="thanh">
    <button class="wb" aria-label="Quay lại" :disabled="!luiDuoc" @click="$emit('lui')">
      <Icon ten="arrow-left" />
    </button>
    <div class="duong">
      <template v-for="(m, i) in manh" :key="m.duong">
        <span v-if="i">/</span>
        <button
          :class="{ nhan: nhan === m.duong && i < manh.length - 1 }"
          :aria-current="i === manh.length - 1 ? 'page' : null"
          :title="m.duong"
          @click="$emit('di', m.duong)"
          @dragover="$emit('keo-qua', m.duong, $event)"
          @dragleave="$emit('keo-ra')"
          @drop.prevent.stop="$emit('tha', m.duong, $event)"
        >
          {{ m.ten }}
        </button>
      </template>
    </div>
    <button v-if="noi === KHAY && coKhay" class="sec" @click="$emit('don-khay')">Dọn khay</button>
    <button v-if="noi === RAC" class="sec" @click="$emit('mo-rac')">Mở Thùng rác của Windows</button>
    <input
      ref="o"
      v-model="chu"
      type="text"
      placeholder="Tìm trong thư mục"
      aria-label="Tìm trong thư mục"
      autocomplete="off"
      spellcheck="false"
      @keydown.esc.stop="chu ? (chu = '') : $emit('xuong')"
      @keydown.enter="$emit('xuong')"
      @keydown.down.prevent="$emit('xuong')"
    />
    <select v-model="sap" aria-label="Sắp xếp">
      <option value="moi">Mới nhất</option>
      <option value="ten">Theo tên</option>
      <option value="co">Lớn nhất</option>
    </select>
    <button class="wb" :aria-label="luoi ? 'Xem dạng danh sách' : 'Xem dạng lưới'" @click="$emit('doi-kieu')">
      <Icon :ten="luoi ? 'list' : 'layout-grid'" />
    </button>
  </div>
</template>

<style scoped>
.thanh {
  display: flex;
  align-items: center;
  gap: 8px;
}
.wb,
.sec {
  flex: none;
}
.wb:disabled {
  opacity: 0.4;
  pointer-events: none;
}
.duong {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  overflow: hidden;
  font-size: 16px;
}
.duong button {
  padding: 3px 7px;
  border-radius: 9px;
  white-space: nowrap;
  color: var(--soft);
  overflow: hidden;
  text-overflow: ellipsis;
  min-width: 28px;
}
.duong button:hover {
  background: var(--field);
}
.duong [aria-current] {
  color: var(--ink);
  font-weight: 800;
  flex-shrink: 0.02;
}
.nhan {
  box-shadow: inset 0 0 0 2px var(--acc);
}
input,
select {
  border: 0;
  border-radius: 13px;
  background: var(--field);
  padding: 8px 12px;
}
input {
  width: 180px;
}
option {
  background: var(--field);
}
@container tep (max-width: 1100px) {
  input {
    width: 130px;
  }
}
@container tep (max-width: 760px) {
  .thanh {
    flex-wrap: wrap;
  }
  .duong {
    flex-basis: calc(100% - 60px);
  }
  input {
    flex: 1;
    width: auto;
    min-width: 0;
  }
}
</style>
