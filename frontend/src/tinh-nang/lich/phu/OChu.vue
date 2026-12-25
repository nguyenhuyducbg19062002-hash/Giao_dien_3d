<script setup>
import { onMounted, ref } from 'vue'

/* Ô gõ chữ. Đang gõ thì giữ nguyên chữ của người gõ, rời ô mới hiện lại giá trị đã lưu. */
const props = defineProps({
  giaTri: { type: [String, Number], default: '' },
  nhieuDong: { type: Boolean, default: false },
  vaoSan: { type: Boolean, default: false },
})
const emit = defineEmits(['go'])
const dangGo = ref(null)
const o = ref(null)
function nhap(v) {
  dangGo.value = v.target.value
  emit('go', v.target.value)
}
onMounted(() => {
  if (!props.vaoSan) return
  o.value.focus({ preventScroll: true })
  o.value.select()
})
</script>

<template>
  <component
    :is="nhieuDong ? 'textarea' : 'input'"
    ref="o"
    :value="dangGo ?? giaTri"
    @input="nhap"
    @blur="dangGo = null"
  />
</template>
