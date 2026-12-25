<script setup>
import { onMounted, ref } from 'vue'

/* Hỏi lại ngay tại chỗ, đẩy phần dưới xuống chứ không che. */
defineProps({
  /** Chữ trên nút làm. Rỗng: chỉ báo cho biết, không có gì để đồng ý. */
  dongY: { type: String, default: '' },
})
const emit = defineEmits(['chon', 'bo'])
const hop = ref(null)
const nut = ref(null)
onMounted(() => {
  nut.value.focus({ preventScroll: true })
  hop.value.scrollIntoView({ block: 'nearest' })
})
</script>

<template>
  <div ref="hop" class="hoi" role="alertdialog" @keydown.esc.stop="emit('bo')">
    <div class="chu"><slot /></div>
    <div class="nut">
      <button ref="nut" class="sec" @click="emit('bo')">{{ dongY ? 'Thôi' : 'Đóng' }}</button>
      <button v-if="dongY" class="pri" @click="emit('chon')">{{ dongY }}</button>
    </div>
  </div>
</template>

<style scoped>
.hoi {
  flex: 1 1 100%;
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  justify-content: flex-end;
  gap: 10px 18px;
  padding: 8px 2px 4px;
  scroll-margin-bottom: 14px;
}
.chu {
  flex: 1 1 300px;
  display: grid;
  gap: 4px;
  user-select: text;
  overflow-wrap: anywhere;
}
.nut {
  display: flex;
  gap: 8px;
}
.nut .sec {
  background: var(--dac);
}
.nut .pri {
  padding: 8px 20px;
}
</style>
