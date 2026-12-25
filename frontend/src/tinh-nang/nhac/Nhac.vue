<script setup>
import { computed, ref } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import DangPhat from './DangPhat.vue'
import DanhSachNhac from './DanhSachNhac.vue'
import ThemNhac from './ThemNhac.vue'
import TrinhPhat from './TrinhPhat.vue'
import { lienKetUngDung, MAU, nhacDaLuu, themNhac } from './lien-ket.js'
import { dungSpotify } from './spotify-may.js'

const { spotify, loi, lam, moLienKet } = dungSpotify()
const ds = computed(() => nhacDaLuu(cauHinh.nhac))
const chon = ref(null)
const dangChon = computed(() => ds.value.find((x) => x.ma === chon.value))

async function luu(moi) {
  try {
    await dat('nhac', moi)
  } catch (e) {
    loi.value = 'Chưa lưu được danh sách nhạc: ' + e.message
  }
}
function them(ma, ten) {
  luu(themNhac(ds.value, ma, ten))
  chon.value = ma
}
const xoa = (ma) => luu(ds.value.filter((x) => x.ma !== ma))
const moUngDung = (ma) => moLienKet(lienKetUngDung(ma))
</script>

<template>
  <main>
    <div class="cot">
      <p v-if="loi" class="bf" role="alert">{{ loi }}</p>
      <DangPhat :spotify="spotify" @lam="lam" />
      <TrinhPhat v-if="dangChon" :nhac="dangChon" @mo-ung-dung="moUngDung(chon)" @tat="chon = null" />
    </div>
    <div class="cot">
      <h2>Nhạc của bạn</h2>
      <ThemNhac @them="them" />
      <DanhSachNhac
        v-if="ds.length"
        :ds="ds"
        :dang-chon="chon"
        @chon="chon = $event"
        @mo-ung-dung="moUngDung"
        @xoa="xoa"
      />
      <template v-else>
        <p class="mo">Trong Spotify, bấm Chia sẻ, chọn Sao chép liên kết, rồi dán vào ô trên.</p>
        <button class="sec" @click="them(MAU.ma, MAU.ten)">
          <Icon ten="list-music" />Xem thử với danh sách mẫu
        </button>
      </template>
    </div>
  </main>
</template>

<style scoped>
main {
  height: 100%;
  overflow: auto;
  background: var(--dac);
  padding: 20px 22px;
  display: grid;
  grid-template-columns: minmax(0, 620px);
  justify-content: center;
  align-content: start;
  gap: 20px;
  scrollbar-width: thin;
}
.cot {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
h2 {
  font-size: 17px;
}
.mo {
  color: var(--soft);
}
.cot > .sec {
  align-self: flex-start;
}
@media (min-width: 880px) {
  main {
    grid-template-columns: repeat(2, minmax(0, 520px));
    gap: 32px;
    padding: 32px;
  }
}
</style>
