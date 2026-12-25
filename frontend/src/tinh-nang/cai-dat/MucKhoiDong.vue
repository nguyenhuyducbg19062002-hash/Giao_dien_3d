<script setup>
import { onMounted, ref } from 'vue'
import { doc, gui, moLienKet } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import CongTac from './CongTac.vue'
import { dungLam } from '@/chung/lam.js'

const cheDo = ref(null)
const { loi, lam } = dungLam()
const tai = () => lam(async () => (cheDo.value = await doc('che-do')))

async function doiTuChay(bat) {
  if (await lam(() => gui('tu-chay', { bat }))) await tai()
}
onMounted(tai)
</script>

<template>
  <CongTac
    v-if="cheDo"
    ten="Mở cùng Windows"
    mo-ta="Bật máy là có ngay, để báo thức và nhắc lịch luôn chạy"
    :model-value="cheDo.tuChay"
    @update:model-value="doiTuChay"
  />
  <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
  <p v-if="cheDo?.tuChay && !cheDo.dangKyTuChay">
    Windows chưa ghi nhận mục này. Hãy tắt rồi bật lại công tắc ở trên.
    <button class="lien-ket" @click="moLienKet('ms-settings:startupapps')">Xem trong Cài đặt Windows</button>
  </p>
  <CongTac
    ten="Dừng hình động khi chơi game"
    mo-ta="Áp dụng cho mọi ứng dụng toàn màn hình"
    :model-value="cauHinh.boCuc.game"
    @update:model-value="(v) => dat('boCuc', { game: v })"
  />
  <CongTac
    ten="Giảm hình động khi dùng pin"
    mo-ta="Chạy 15 hình mỗi giây khi máy không cắm sạc"
    :model-value="cauHinh.boCuc.pin"
    @update:model-value="(v) => dat('boCuc', { pin: v })"
  />
</template>
