<script setup>
import { ref } from 'vue'
import Icon from '@/chung/Icon.vue'

const props = defineProps({ id: { type: String, required: true } })
const hong = ref(false)
const anh = '/api/cai-dat-ung-dung/anh?id=' + encodeURIComponent(props.id)
</script>

<template>
  <span class="bt" :class="{ hong }">
    <Icon v-if="hong" ten="layout-grid" />
    <img v-else :src="anh" alt="" loading="lazy" draggable="false" @error="hong = true" />
  </span>
</template>

<style scoped>
.bt {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  flex: none;
}
.bt img {
  width: 34px;
  height: 34px;
  object-fit: contain;
}
.hong {
  border-radius: 12px;
  background: var(--field);
  color: var(--soft);
}
</style>
