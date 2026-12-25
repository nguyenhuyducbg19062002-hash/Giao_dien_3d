<script setup>
import { computed } from 'vue'
import HinhTep from './HinhTep.vue'
import { coChu, ngayChu, tenHien } from './loai-tep.js'
import { tenCua } from './duong-dan.js'

const props = defineProps({
  muc: { type: Object, required: true },
  luoi: { type: Boolean, required: true },
  chon: { type: Boolean, required: true },
  dung: { type: Boolean, required: true },
  mo: { type: Boolean, required: true },
  nhan: { type: Boolean, required: true },
})
const phu = computed(() =>
  props.muc.noi
    ? 'trong ' + tenCua(props.muc.noi)
    : props.muc.thuMuc
      ? props.luoi
        ? ''
        : 'Thư mục'
      : coChu(props.muc.co),
)
</script>

<template>
  <div
    class="o"
    :class="{ luoi, on: chon, dung, mo, nhan }"
    role="option"
    :aria-selected="chon"
    :title="muc.noi ? muc.duong : muc.ten"
  >
    <HinhTep :muc="muc" />
    <b>{{ tenHien(muc) }}</b>
    <i>{{ phu }}</i>
    <i v-if="!luoi" class="ngay">{{ ngayChu(muc.sua) }}</i>
  </div>
</template>

<style scoped>
.o {
  border-radius: 13px;
  min-width: 0;
  height: 46px;
  padding: 4px 10px;
  display: grid;
  grid-template-columns: 44px 1fr 110px 130px;
  align-items: center;
  gap: 12px;
  cursor: default;
}
.o:hover {
  background: var(--field);
}
.o:hover,
.on {
  --nen-to: var(--panel);
}
.on {
  background: color-mix(in srgb, var(--acc) 20%, var(--field)) !important;
  box-shadow: inset 0 0 0 2px var(--acc);
}
.dung:not(.on) {
  box-shadow: inset 0 0 0 2px var(--soft);
}
.mo {
  opacity: 0.5;
}
.nhan {
  outline: 2.5px dashed var(--acc);
  outline-offset: -2px;
}
b,
i {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
i {
  font-style: normal;
  color: var(--soft);
  font-size: 12.5px;
}
.o:not(.luoi) :deep(.hinh) {
  height: 38px;
}
.o:not(.luoi) :deep(img) {
  width: 44px;
  height: 32px;
  border-radius: 7px;
}
.o:not(.luoi) :deep(img.app) {
  width: 32px;
  border-radius: 0;
}
.o:not(.luoi) :deep(.cap .i) {
  width: 36px;
  height: 36px;
}
.o:not(.luoi) :deep(.to-tep) {
  width: 32px;
  height: 36px;
  border-radius: 7px 12px 7px 7px;
}
.o:not(.luoi) :deep(.to-tep small) {
  display: none;
}
.luoi {
  height: 158px;
  padding: 8px;
  border-radius: 18px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0;
  text-align: center;
}
.luoi b {
  margin-top: 6px;
  flex: none;
  max-width: 100%;
  font-size: 13.5px;
  line-height: 1.25;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  white-space: normal;
  overflow-wrap: anywhere;
}
.luoi i {
  max-width: 100%;
}
@container tep (max-width: 760px) {
  .o:not(.luoi) {
    grid-template-columns: 44px 1fr 84px;
  }
  .ngay {
    display: none;
  }
}
</style>
