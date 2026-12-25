<script setup>
import { computed, onMounted, ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import OUngDung from '@/chung/OUngDung.vue'
import { locUngDung } from '@/chung/ung-dung.js'

const props = defineProps({
  so: { type: Number, required: true },
  cuaSo: { type: Array, required: true },
  ungDung: { type: Array, required: true },
})
const emit = defineEmits(['chon', 'thoi'])
const chu = ref('')
const oTim = ref(null)
const nhom = computed(() =>
  [
    { ten: 'Đang mở', ds: locUngDung(props.cuaSo, chu.value) },
    { ten: 'Tất cả ứng dụng', ds: locUngDung(props.ungDung, chu.value) },
  ].filter((n) => n.ds.length),
)
function bamEnter(e) {
  if (!e.isComposing && chu.value.trim() && nhom.value[0]) emit('chon', nhom.value[0].ds[0])
}
onMounted(() => oTim.value.focus())
</script>

<template>
  <div class="chon-ung-dung">
    <div class="dau">
      <button class="wb" aria-label="Quay lại" @click="emit('thoi')"><Icon ten="arrow-left" /></button>
      <b>Chọn ứng dụng cho ô {{ so }}</b>
      <button class="sec" @click="emit('chon', null)">Để trống</button>
    </div>
    <input
      ref="oTim"
      :value="chu"
      type="text"
      placeholder="Gõ tên ứng dụng"
      aria-label="Tìm ứng dụng"
      autocomplete="off"
      spellcheck="false"
      @input="chu = $event.target.value"
      @keydown.enter="bamEnter"
    />
    <div class="ds">
      <section v-for="n in nhom" :key="n.ten">
        <h3>{{ n.ten }}</h3>
        <button v-for="a in n.ds" :key="a.id" :title="a.ten" @click="emit('chon', a)">
          <OUngDung :ung-dung="a" /><span>{{ a.ten }}</span>
        </button>
      </section>
      <p v-if="!nhom.length" class="none">Không có ứng dụng nào tên như vậy.</p>
    </div>
  </div>
</template>

<style scoped>
.chon-ung-dung {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.dau {
  display: flex;
  align-items: center;
  gap: 10px;
}
.dau b {
  flex: 1;
  font-size: 16px;
  font-weight: 800;
}
.dau .sec {
  padding: 6px 14px;
}
input {
  border: 0;
  border-radius: 14px;
  background: var(--field);
  padding: 10px 15px;
}
.ds {
  flex: 1;
  min-height: 0;
  overflow: auto;
  scrollbar-width: thin;
}
section {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 4px;
  margin-bottom: 12px;
}
h3 {
  grid-column: 1/-1;
  font-size: 13.5px;
  color: var(--soft);
}
section button {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 4px;
  border-radius: 16px;
  font-size: 13px;
  line-height: 1.2;
}
section button:hover {
  background: var(--field);
}
section .ai {
  --z: 44px;
  margin: 0 auto 6px;
}
section span:last-child {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  overflow-wrap: anywhere;
}
</style>
