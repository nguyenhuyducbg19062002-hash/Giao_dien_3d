<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { nhanThamSo } from '@/chung/tham-so.js'
import BangViec from './BangViec.vue'
import TheCapNhat from './TheCapNhat.vue'
import TheDaCai from './TheDaCai.vue'
import TheTim from './TheTim.vue'
import TheTuTep from './TheTuTep.vue'
import { docCai, hoiCai, loi, theoDoiViec, thu } from './viec.js'

const THE = [
  { id: 'da-cai', ten: 'Đã cài', hinh: 'layout-grid', trang: TheDaCai },
  { id: 'tim', ten: 'Tìm và cài', hinh: 'search', trang: TheTim, canWinget: true },
  { id: 'cap-nhat', ten: 'Cập nhật', hinh: 'rotate-ccw', trang: TheCapNhat, canWinget: true },
  { id: 'tep', ten: 'Cài từ tệp', hinh: 'folder-open', trang: TheTuTep },
]
const dang = ref('da-cai')
const winget = ref(null)
const the = computed(() => THE.filter((t) => !t.canWinget || winget.value?.co !== false))
const trang = computed(() => the.value.find((t) => t.id === dang.value) ?? the.value[0])

async function hoiWinget() {
  winget.value = await docCai('winget').catch(() => ({ co: false, lyDo: 'Không kiểm tra được winget.' }))
}
onMounted(() => {
  theoDoiViec()
  nhanThamSo('cai-ung-dung', (v) => v.the && (dang.value = v.the))
  hoiWinget()
})
/* Vừa cài winget trong Microsoft Store rồi quay lại thì hai thẻ hiện ra ngay. */
const quayLai = () => winget.value?.co === false && hoiWinget()
window.addEventListener('focus', quayLai)
onUnmounted(() => window.removeEventListener('focus', quayLai))
</script>

<template>
  <div class="cua">
    <nav aria-label="Mục">
      <button v-for="t in the" :key="t.id" :class="{ on: t === trang }" @click="dang = t.id">
        <Icon :ten="t.hinh" />{{ t.ten }}
      </button>
      <div v-if="winget && !winget.co" class="khong">
        <p>Chưa tìm và cập nhật ứng dụng được. {{ winget.lyDo }}</p>
        <button class="sec" @click="thu(() => hoiCai('mo-store'))">
          <Icon ten="external-link" />Mở Microsoft Store
        </button>
      </div>
    </nav>
    <main>
      <p v-if="loi" class="loi" role="alert">
        <span>{{ loi }}</span>
        <button class="wb" aria-label="Đóng lời báo" @click="loi = ''"><Icon ten="x" /></button>
      </p>
      <KeepAlive><component :is="trang.trang" class="the" /></KeepAlive>
      <BangViec />
    </main>
  </div>
</template>

<style scoped>
.cua {
  height: 100%;
  background: var(--dac);
  display: grid;
  grid-template-columns: 196px minmax(0, 1fr);
}
nav {
  padding: 18px 0 18px 18px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
nav > button {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 14px;
  border-radius: 14px;
  text-align: left;
}
nav > button:hover {
  background: var(--field);
}
nav > .on {
  background: var(--acc) !important;
  color: var(--at);
  font-weight: 800;
}
.khong {
  margin-top: auto;
  font-size: 13px;
  color: var(--soft);
  display: grid;
  gap: 10px;
  justify-items: start;
}
.khong button {
  color: var(--ink);
}
main {
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.the {
  flex: 1;
  min-height: 0;
}
.loi {
  margin: 14px 22px 0;
  padding: 8px 8px 8px 16px;
  border-radius: 16px;
  background: var(--field);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  user-select: text;
}
.loi .wb {
  background: var(--dac);
  flex: none;
}
@media (max-width: 700px) {
  .cua {
    grid-template-columns: minmax(0, 1fr);
    grid-template-rows: auto minmax(0, 1fr);
  }
  nav {
    padding: 12px 12px 0;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 4px;
  }
  nav > button {
    padding: 7px 12px;
    gap: 7px;
  }
  .khong {
    margin: 6px 0 0;
  }
}
@media (max-width: 480px) {
  nav > button .i {
    display: none;
  }
}
</style>
