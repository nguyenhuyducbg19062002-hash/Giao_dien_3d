<script setup>
import { computed } from 'vue'
import { moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { anhNho } from './anh-nho.js'
import CongTac from './CongTac.vue'

const nen = computed(() => timGiaoDien(cauHinh.giaoDien.nen))
</script>

<template>
  <div class="now">
    <img alt="" :src="anhNho(nen)" />
    <div>
      <b>{{ nen.ten }}</b>
      <small>Đang dùng cho hình nền</small>
      <button class="pri" @click="moCuaSo('giao-dien')">Đổi giao diện</button>
    </div>
  </div>
  <CongTac
    ten="Hình nền chuyển động"
    mo-ta="Tắt để dùng ảnh đứng yên và đỡ tốn pin"
    :model-value="cauHinh.giaoDien.chay"
    @update:model-value="(v) => dat('giaoDien', { chay: v })"
  />
</template>

<style scoped>
.now {
  display: flex;
  gap: 18px;
  align-items: center;
}
img {
  width: 300px;
  aspect-ratio: 16/9;
  object-fit: cover;
  border-radius: 18px;
}
.now div {
  display: grid;
  gap: 4px;
  justify-items: start;
}
b {
  font-size: 18px;
}
small {
  color: var(--soft);
}
.pri {
  margin-top: 10px;
}
@container (max-width: 760px) {
  .now {
    flex-direction: column;
    align-items: flex-start;
  }
  img {
    width: 100%;
  }
}
</style>
