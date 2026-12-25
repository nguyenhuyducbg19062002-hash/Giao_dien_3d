<script setup>
import { ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { dungLuong, hinhCua } from './chay-ngam.js'

const props = defineProps({
  ungDung: { type: Object, required: true },
  giu: { type: Boolean, default: false },
  dangTat: { type: Boolean, default: false },
})
const emit = defineEmits(['giu', 'tat'])
const dangHoi = ref(false)

function bamTat() {
  if (props.ungDung.canhBao) dangHoi.value = !dangHoi.value
  else emit('tat')
}
function vanTat() {
  dangHoi.value = false
  emit('tat')
}
</script>

<template>
  <div class="kr">
    <span class="bi"><Icon :ten="hinhCua(ungDung)" /></span>
    <div>
      <b>{{ ungDung.ten }}</b><small>{{ ungDung.moTa }}</small>
    </div>
    <i>{{ dungLuong(ungDung.mb) }}</i>
    <template v-if="!ungDung.heThong">
      <button
        class="kg"
        :class="{ on: giu }"
        :aria-pressed="giu"
        :title="giu ? 'Đang giữ lại' : 'Giữ lại khi dọn'"
        :aria-label="'Giữ lại ' + ungDung.ten"
        @click="emit('giu')"
      >
        <Icon ten="pin" />
      </button>
      <button class="kt" :disabled="dangTat" :aria-label="'Tắt ' + ungDung.ten" @click="bamTat">
        {{ dangTat ? 'Đang tắt' : 'Tắt' }}
      </button>
    </template>
    <p v-if="dangHoi">
      {{ ungDung.canhBao }}
      <span><button @click="vanTat">Vẫn tắt</button><button @click="dangHoi = false">Để chạy</button></span>
    </p>
  </div>
</template>

<style scoped src="./khay.css"></style>
<style scoped>
.kg {
  width: 30px;
  height: 30px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  color: var(--soft);
}
.kg .i {
  width: 16px;
  height: 16px;
}
.kg:hover {
  background: var(--field);
}
.kg.on {
  color: var(--acc);
}
.kg.on .i {
  fill: currentColor;
}
.kt {
  padding: 5px 12px;
  border-radius: 11px;
  background: var(--field);
  font-size: 13.5px;
  font-weight: 700;
}
.kt:hover:enabled {
  background: var(--acc);
  color: var(--at);
}
.kt:disabled {
  opacity: 0.6;
  cursor: default;
}
p {
  flex-basis: 100%;
  background: var(--field);
  border-radius: 14px;
  padding: 10px 12px;
  color: var(--ink);
}
p span {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
p button {
  padding: 5px 12px;
  border-radius: 11px;
  background: var(--panel);
  font-weight: 700;
}
p button:hover {
  background: var(--acc);
  color: var(--at);
}
</style>
