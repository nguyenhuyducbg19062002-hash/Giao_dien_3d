<script setup>
import { onUnmounted } from 'vue'
import { dongCuaSo, moCuaSo, nghe } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { bayGio } from '@/chung/dong-ho.js'
import Icon from '@/chung/Icon.vue'
import { gioCua } from './du-lieu.js'

/* Đánh dấu đã xem lúc đóng, để khi đang mở còn thấy cái nào mới. */
function daXem() {
  const ds = cauHinh.thongBao.danhSach
  if (ds.some((t) => t.moi)) dat('thongBao', { danhSach: ds.map((t) => ({ ...t, moi: false })) })
}
const thoi = nghe('an', daXem)
onUnmounted(thoi)

function khiNao(t) {
  const d = new Date(t)
  return d.toDateString() === bayGio.value.toDateString() ? gioCua(t) : `${d.getDate()}/${d.getMonth() + 1}`
}

async function datBaoThuc() {
  await dongCuaSo('bang-thong-bao')
  moCuaSo('bao-thuc')
}

addEventListener('keydown', (v) => v.key === 'Escape' && dongCuaSo('bang-thong-bao'))
</script>

<template>
  <aside aria-label="Thông báo">
    <header>
      <b>Thông báo</b>
      <button v-if="cauHinh.thongBao.danhSach.length" class="sec" @click="dat('thongBao', { danhSach: [] })">
        Xóa hết
      </button>
    </header>
    <label class="cg">
      <span>Không làm phiền<small>Không hiện thông báo, báo thức vẫn reo</small></span>
      <input
        type="checkbox"
        class="sw"
        :checked="cauHinh.thongBao.imLang"
        @change="dat('thongBao', { imLang: $event.target.checked })"
      />
    </label>
    <ul>
      <li v-for="t in cauHinh.thongBao.danhSach" :key="t.id" :class="{ moi: t.moi }">
        <span class="bi"><Icon :ten="t.hinh || 'bell'" /></span>
        <div>
          <b>{{ t.ten }}</b>
          <p>{{ t.noiDung }}</p>
        </div>
        <time>{{ khiNao(t.t) }}</time>
      </li>
      <li v-if="!cauHinh.thongBao.danhSach.length" class="tr">Chưa có thông báo nào</li>
    </ul>
    <button class="pri" @click="datBaoThuc">Đặt báo thức, nhắc nhở</button>
  </aside>
</template>

<style scoped>
aside {
  position: fixed;
  inset: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 18px;
  border-radius: 26px;
  background: var(--dac);
}
header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 40px;
}
header b {
  font-size: 17px;
  font-weight: 800;
}
small {
  display: block;
  color: var(--soft);
  font-size: 13px;
}
ul {
  list-style: none;
  padding: 0;
  flex: 1;
  min-height: 0;
  overflow: auto;
  scrollbar-width: thin;
}
li {
  display: flex;
  gap: 11px;
  padding: 9px 6px;
  border-radius: 14px;
  margin-bottom: 3px;
}
.moi {
  background: var(--field);
}
li div {
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
}
li p,
time {
  color: var(--soft);
  font-size: 13px;
}
</style>
