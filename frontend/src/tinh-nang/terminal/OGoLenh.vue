<script setup>
import { nextTick, ref, useTemplateRef } from 'vue'
import NoiDangO from './NoiDangO.vue'
import { taoLichSu } from './lich-su.js'

const props = defineProps({
  noi: { type: Object, required: true },
  dangChay: { type: Boolean, required: true },
})
const phat = defineEmits(['chay', 'tra-loi', 'dung'])
const chu = ref('')
const o = useTemplateRef('o')
const lichSu = taoLichSu()

function gui() {
  const c = chu.value
  if (props.dangChay) phat('tra-loi', c)
  else if (c.trim()) {
    lichSu.them(c.trim())
    phat('chay', c)
  } else return
  chu.value = ''
}

async function lat(huong) {
  chu.value = lichSu[huong](chu.value)
  await nextTick()
  o.value.setSelectionRange(chu.value.length, chu.value.length)
}

function phim(v) {
  // Enter lúc bộ gõ tiếng Việt đang ghép chữ là để chốt chữ, chưa phải chạy
  if (v.isComposing) return
  if (v.key === 'Enter' && !v.shiftKey) {
    v.preventDefault()
    gui()
  } else if ((v.key === 'ArrowUp' || v.key === 'ArrowDown') && !props.dangChay) {
    const len = v.key === 'ArrowUp'
    const { selectionStart: dau, value } = v.target
    if (len ? value.lastIndexOf('\n', dau - 1) >= 0 && dau > 0 : value.indexOf('\n', dau) >= 0) return
    v.preventDefault()
    lat(len ? 'len' : 'xuong')
  }
}

defineExpose({
  vao: () => o.value.focus(),
  nho: (lenh) => lichSu.them(lenh),
})
</script>

<template>
  <div class="go" @click="o.focus()">
    <NoiDangO :noi="noi" />
    <textarea
      ref="o"
      v-model="chu"
      rows="1"
      spellcheck="false"
      autocomplete="off"
      :aria-label="dangChay ? 'Trả lời chương trình' : 'Nhập lệnh'"
      :placeholder="dangChay ? 'Chương trình có hỏi thì gõ trả lời ở đây' : 'Gõ lệnh, hoặc bấm nút ở trên'"
      @keydown="phim"
    ></textarea>
    <button v-if="dangChay" class="dung" title="Ctrl + C" @click.stop="phat('dung')">Dừng</button>
  </div>
</template>

<style scoped>
.go {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 22px 18px;
  cursor: text;
}
textarea {
  flex: 1;
  min-width: 0;
  max-height: 140px;
  field-sizing: content;
  resize: none;
  border: 0;
  padding: 0;
  background: none;
  outline: none;
  caret-color: var(--ta);
  font: inherit;
  scrollbar-width: thin;
}
textarea::placeholder {
  color: #b9b2d6;
  white-space: nowrap;
}
.dung {
  flex: none;
  padding: 4px 16px;
  border-radius: 99px;
  background: #ff9d9d;
  color: #3a0d12;
  font:
    800 14px Nunito,
    sans-serif;
}
.dung:hover {
  background: #ffbcbc;
}
</style>
