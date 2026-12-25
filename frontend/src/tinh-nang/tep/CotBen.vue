<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'
import { KHAY_TAM, RAC, dacBiet, gocChua } from './duong-dan.js'
import { coChu } from './loai-tep.js'

const props = defineProps({
  goc: { type: Array, required: true },
  noi: { type: String, required: true },
  soKhay: { type: Number, required: true },
  nhan: { type: String, default: '' },
})
defineEmits(['mo', 'explorer', 'keo-qua', 'keo-ra', 'tha'])

const nhom = computed(() => {
  const laO = (g) => g.id.startsWith('o-')
  return [
    props.goc.filter((g) => !laO(g) && g.duong !== RAC),
    [KHAY_TAM],
    props.goc.filter((g) => laO(g) || g.duong === RAC),
  ]
})
const dang = computed(() => gocChua(props.noi, [...props.goc, KHAY_TAM])?.id)
const chuThich = (g) =>
  g.tong > 0
    ? g.ten + ' còn trống ' + coChu(g.trong) + ' trong ' + coChu(g.tong)
    : dacBiet(g.duong)
      ? g.ten
      : g.duong
</script>

<template>
  <nav aria-label="Thư mục">
    <div v-for="(ds, i) in nhom" :key="i" class="nhom">
      <button
        v-for="g in ds"
        :key="g.id"
        :class="{ on: g.id === dang, nhan: nhan === g.duong }"
        :title="chuThich(g)"
        :aria-label="g.ten"
        :aria-current="g.id === dang ? 'page' : null"
        @click="$emit('mo', g.duong)"
        @dragover="$emit('keo-qua', g.duong, $event)"
        @dragleave="$emit('keo-ra')"
        @drop.prevent.stop="$emit('tha', g.duong, $event)"
      >
        <Icon :ten="g.hinh" />
        <span>{{ g.ten }}</span>
        <small v-if="g === KHAY_TAM && soKhay">{{ soKhay }}</small>
      </button>
    </div>
    <button
      class="ngoai"
      title="Mở chỗ này bằng Windows"
      aria-label="Mở bằng Windows"
      @click="$emit('explorer')"
    >
      <Icon ten="folder-open" /><span>Mở bằng Windows</span>
    </button>
  </nav>
</template>

<style scoped>
nav {
  width: 190px;
  flex: none;
  overflow: auto;
  scrollbar-width: thin;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.nhom {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
button {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border-radius: 13px;
  text-align: left;
  flex: none;
}
button span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
button:hover {
  background: var(--field);
}
.on {
  background: var(--acc) !important;
  color: var(--at);
}
.nhan {
  outline: 2.5px dashed var(--acc);
  outline-offset: -2px;
}
small {
  margin-left: auto;
  font-weight: 800;
}
.ngoai {
  margin-top: auto;
  background: var(--field);
}
@container tep (max-width: 760px) {
  nav {
    width: 46px;
  }
  button {
    padding: 11px 13px;
  }
  button span,
  small {
    display: none;
  }
}
</style>
