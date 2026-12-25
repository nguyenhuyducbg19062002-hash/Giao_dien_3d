<script setup>
import { onMounted, ref } from 'vue'
import { doc, nghe } from '@/api.js'
import Icon from '@/chung/Icon.vue'

/* { mang: 'day' | 'wifi' | 'khong', amLuong: 0-100, tatTieng, pin: 0-100 | null, dangSac } */
const may = ref(null)
nghe('trang-thai-may', (v) => (may.value = v))
onMounted(async () => (may.value = await doc('trang-thai-may')))
const HINH_MANG = { day: 'globe', wifi: 'wifi', khong: 'globe' }
</script>

<template>
  <span v-if="may" class="may">
    <Icon :ten="HINH_MANG[may.mang]" :class="{ mat: may.mang === 'khong' }" />
    <Icon :ten="may.tatTieng || !may.amLuong ? 'volume-x' : 'volume-2'" />
    <template v-if="may.pin !== null"
      ><Icon :ten="may.dangSac ? 'battery-charging' : 'battery'" />{{ may.pin }}%</template
    >
  </span>
  <Icon v-else ten="settings" />
</template>

<style scoped>
.may {
  display: flex;
  align-items: center;
  gap: 8px;
}
.mat {
  opacity: 0.4;
}
</style>
