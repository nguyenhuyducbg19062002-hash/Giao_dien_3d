<script setup>
import { ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { diaChiNhung } from './lien-ket.js'

/* Chỉ kết nối open.spotify.com khi người dùng đã chọn nhạc */
defineProps({ nhac: { type: Object, required: true } })
defineEmits(['mo-ung-dung', 'tat'])
const to = ref(false)
</script>

<template>
  <section class="bf" aria-label="Trình phát Spotify">
    <header>
      <Icon ten="headphones" /><b :title="nhac.ten">{{ nhac.ten }}</b>
      <button class="wb" :aria-label="to ? 'Thu gọn' : 'Mở rộng'" @click="to = !to">
        <Icon :ten="to ? 'minimize-2' : 'maximize-2'" />
      </button>
      <button class="wb" aria-label="Tắt trình phát" @click="$emit('tat')"><Icon ten="x" /></button>
    </header>
    <iframe
      :key="nhac.ma"
      :class="{ to }"
      :src="diaChiNhung(nhac.ma)"
      title="Trình phát Spotify"
      allow="autoplay; clipboard-write; encrypted-media; fullscreen; picture-in-picture"
      referrerpolicy="no-referrer"
    ></iframe>
    <p>Ở đây chỉ nghe thử 30 giây mỗi bài nếu chưa đăng nhập. Muốn nghe trọn bài, mở trong ứng dụng.</p>
    <button class="sec" @click="$emit('mo-ung-dung')"><Icon ten="external-link" />Nghe trong Spotify</button>
  </section>
</template>

<style scoped>
header {
  display: flex;
  align-items: center;
  gap: 8px;
}
header > .i {
  color: var(--acc);
}
b {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
iframe {
  width: 100%;
  height: 152px;
  border: 0;
  border-radius: 15px;
  background: #282828;
  display: block;
}
.to {
  height: 352px;
}
p {
  color: var(--soft);
  font-size: 13.5px;
}
.sec {
  align-self: flex-start;
}
</style>
