<script setup>
import { moLienKet } from '@/api.js'
import Icon from '@/chung/Icon.vue'

const TRANG = [
  ['Màn hình', 'display', 'monitor'],
  ['Âm thanh', 'sound', 'volume-2'],
  ['Wi-Fi và mạng', 'network-status', 'globe'],
  ['Bluetooth và thiết bị', 'bluetooth', 'bluetooth'],
  ['Nguồn và pin', 'powersleep', 'zap'],
  ['Ứng dụng đã cài', 'appsfeatures', 'layout-grid'],
  ['Dung lượng ổ đĩa', 'storagesense', 'hard-drive'],
  ['Màn hình khóa', 'lockscreen', 'lock'],
  ['Thông báo Windows', 'notifications', 'bell'],
  ['Chuột', 'mousetouchpad', 'mouse'],
  ['Ngôn ngữ và vùng', 'regionlanguage', 'message-square-text'],
  ['Cập nhật Windows', 'windowsupdate', 'download'],
]
</script>

<template>
  <p>Bấm một mục để mở đúng trang trong Cài đặt gốc của Windows.</p>
  <div class="ws">
    <button v-for="[ten, ma, hinh] in TRANG" :key="ma" @click="moLienKet('ms-settings:' + ma)">
      <span class="bi"><Icon :ten="hinh" /></span>{{ ten }}
    </button>
  </div>
</template>

<style scoped>
.ws {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 9px;
}
button {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 12px;
  border-radius: 18px;
  text-align: left;
  background: var(--field);
}
button:hover {
  box-shadow: inset 0 0 0 2px var(--acc);
}
</style>
