<script setup>
import { computed } from 'vue'

/* Ổ đĩa, thư mục, nhánh git đang đứng */
const props = defineProps({ noi: { type: Object, required: true } })
const phan = computed(() => props.noi.thuMuc.split('\\').filter(Boolean))
</script>

<template>
  <span class="noi" :title="noi.thuMuc">
    <span class="o">{{ phan[0] }}</span>
    <span v-if="phan.length > 1" class="thu-muc">{{ phan.at(-1) }}</span>
    <span v-if="noi.nhanh" class="nhanh">{{ noi.nhanh }}</span>
  </span>
</template>

<style scoped>
.noi {
  display: flex;
  gap: 4px;
  flex: none;
  max-width: 60%;
}
.noi span {
  padding: 1px 11px;
  border-radius: 99px;
  font-size: 13px;
  color: #1c1836;
  background: var(--ta);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 220px;
}
.noi .o {
  flex: none;
}
.noi .thu-muc {
  background: color-mix(in srgb, var(--ta) 62%, #fff);
}
.noi .nhanh {
  background: #ffffff30;
  color: #fff;
}
</style>
