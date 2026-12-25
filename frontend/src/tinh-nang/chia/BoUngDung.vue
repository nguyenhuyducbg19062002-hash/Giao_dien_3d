<script setup>
import { ref } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import OUngDung from '@/chung/OUngDung.vue'
import { timUngDung } from '@/chung/ung-dung.js'
import HinhChia from './HinhChia.vue'

defineProps({ ban: { type: Boolean, default: false } })
const emit = defineEmits(['mo'])
const sua = ref(false)
const choXoa = ref(null)

function doiTen(b, ten) {
  if (!ten.trim()) return
  dat(
    'boUngDung',
    cauHinh.boUngDung.map((x) => (x.id === b.id ? { ...x, ten: ten.trim() } : x)),
  )
}
function xoa(b) {
  if (choXoa.value !== b.id) return (choXoa.value = b.id)
  choXoa.value = null
  dat(
    'boUngDung',
    cauHinh.boUngDung.filter((x) => x.id !== b.id),
  )
}
function batSua() {
  sua.value = !sua.value
  choXoa.value = null
}
</script>

<template>
  <section>
    <div class="dau">
      <b>Bộ ứng dụng</b>
      <button v-if="cauHinh.boUngDung.length" class="sec" @click="batSua">
        {{ sua ? 'Xong' : 'Sửa tên, xóa' }}
      </button>
    </div>
    <p v-if="!cauHinh.boUngDung.length">Chưa có bộ nào. Chọn cách chia ở dưới, đặt tên rồi bấm Lưu bộ.</p>
    <div v-else class="cb">
      <div v-for="b in cauHinh.boUngDung" :key="b.id" class="the">
        <button
          class="mo"
          :disabled="ban || sua"
          :aria-label="'Mở bộ ' + b.ten"
          :title="b.ten"
          @click="emit('mo', b)"
        >
          <HinhChia v-slot="{ o }" :o="b.o">
            <span class="o">
              <OUngDung v-if="timUngDung(o.ungDung)" :ung-dung="timUngDung(o.ungDung)" />
            </span>
          </HinhChia>
          <b v-if="!sua">{{ b.ten }}</b>
        </button>
        <template v-if="sua">
          <input
            type="text"
            maxlength="30"
            :value="b.ten"
            :aria-label="'Tên mới của ' + b.ten"
            @change="doiTen(b, $event.target.value)"
          />
          <button class="xoa" @click="xoa(b)">{{ choXoa === b.id ? 'Bấm lần nữa để xóa' : 'Xóa' }}</button>
        </template>
      </div>
    </div>
  </section>
</template>

<style scoped>
section {
  display: grid;
  gap: 10px;
}
.dau {
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 30px;
}
.dau b {
  font-size: 16px;
  font-weight: 800;
}
.dau .sec {
  padding: 4px 13px;
  font-size: 13px;
}
p {
  color: var(--soft);
}
.cb {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}
.the {
  padding: 8px 8px 9px;
  border-radius: 18px;
  background: var(--field);
}
.the:has(.mo:enabled:hover) {
  box-shadow: inset 0 0 0 2px var(--acc);
}
.mo {
  display: block;
  width: 100%;
}
.mo:disabled {
  cursor: default;
}
.mo b {
  display: block;
  margin-top: 6px;
  font-size: 13.5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.o {
  display: grid;
  place-items: center;
  height: 100%;
  border-radius: 8px;
  background: var(--acc);
}
.o .ai {
  --z: 24px;
}
input {
  width: 100%;
  margin-top: 7px;
  border: 0;
  border-radius: 9px;
  background: var(--dac);
  padding: 4px 8px;
  font-size: 13px;
}
.xoa {
  width: 100%;
  margin-top: 5px;
  font-size: 12.5px;
  color: var(--soft);
}
.xoa:hover {
  text-decoration: underline;
}
</style>
