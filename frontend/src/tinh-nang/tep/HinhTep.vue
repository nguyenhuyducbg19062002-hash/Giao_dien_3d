<script setup>
import { computed, ref, watch } from 'vue'
import Icon from '@/chung/Icon.vue'
import { LOAI, duoi, loaiTep, nguonAnh } from './loai-tep.js'

const props = defineProps({
  muc: { type: Object, required: true },
  lon: { type: Boolean, default: false },
})
const loai = computed(() => loaiTep(props.muc.ten))
const cacNguon = computed(() => nguonAnh(props.muc, props.lon))
const lan = ref(0)
const daHien = ref(false)
/* so bằng chữ: đọc lại thư mục tạo danh sách mới nhưng ảnh cũ vẫn đúng, xóa đi thì không có tin load lần nữa */
watch(
  () => cacNguon.value.join(),
  () => {
    lan.value = 0
    daHien.value = false
  },
)
const nguon = computed(() => cacNguon.value[lan.value])
</script>

<template>
  <span class="hinh" :class="{ lon }">
    <span v-if="muc.thuMuc" class="cap"><Icon ten="folder" /></span>
    <template v-else>
      <img
        v-if="nguon"
        v-show="daHien"
        :key="nguon"
        :class="loai"
        :src="nguon"
        alt=""
        draggable="false"
        @load="daHien = true"
        @error="lan++"
      />
      <span v-if="!nguon || !daHien" class="to-tep" :class="loai">
        <Icon :ten="LOAI[loai][1]" />
        <small>{{ duoi(muc.ten).slice(0, 5) }}</small>
      </span>
    </template>
  </span>
</template>

<style scoped>
.hinh {
  display: grid;
  place-items: center;
  width: 100%;
  height: 84px;
}
img {
  width: 112px;
  height: 76px;
  border-radius: 11px;
  object-fit: cover;
  box-shadow: 0 2px 8px #0d082a30;
}
img.app {
  width: 60px;
  height: 60px;
  border-radius: 0;
  object-fit: contain;
  box-shadow: none;
}
.cap .i {
  width: 74px;
  height: 74px;
  stroke-width: 1.1;
  fill: color-mix(in srgb, var(--acc) 72%, #fff);
  stroke: var(--acc);
}
.to-tep {
  width: 58px;
  height: 74px;
  border-radius: 10px 20px 10px 10px;
  background: var(--nen-to, var(--field));
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 4px;
  color: var(--soft);
}
.to-tep small {
  font-size: 11px;
  font-weight: 800;
}
.to-tep.vid {
  color: #b4508f;
}
.to-tep.aud {
  color: #2f8a6d;
}
.to-tep.doc {
  color: #3f78c2;
}
.to-tep.zip {
  color: #b3761a;
}
:global([data-dark='1'] .to-tep) {
  filter: brightness(1.5);
}
.lon {
  height: auto;
  min-height: 120px;
}
.lon img:not(.app) {
  width: 100%;
  height: auto;
  max-height: 170px;
}
</style>
