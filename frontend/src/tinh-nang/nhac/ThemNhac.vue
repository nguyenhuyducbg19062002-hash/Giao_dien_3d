<script setup>
import { ref, useTemplateRef } from 'vue'
import { docLienKet } from './lien-ket.js'

const phat = defineEmits(['them'])
const lienKet = ref('')
const ten = ref('')
const loi = ref('')
const oLienKet = useTemplateRef('oLienKet')

function them() {
  const ma = docLienKet(lienKet.value)
  loi.value = ma ? '' : 'Hãy dán liên kết Spotify, ví dụ https://open.spotify.com/playlist/…'
  if (!ma) return oLienKet.value.focus()
  phat('them', ma, ten.value)
  lienKet.value = ten.value = ''
}
</script>

<template>
  <form class="bf" @submit.prevent="them">
    <div class="r1">
      <input
        ref="oLienKet"
        v-model="lienKet"
        placeholder="Dán liên kết bài hát, album hoặc danh sách phát"
        aria-label="Liên kết Spotify"
        autocomplete="off"
        spellcheck="false"
      />
    </div>
    <div class="r1">
      <input
        v-model="ten"
        maxlength="40"
        placeholder="Đặt tên (không bắt buộc)"
        aria-label="Tên"
        autocomplete="off"
      />
      <button class="pri">Thêm</button>
    </div>
    <p v-if="loi" role="alert">{{ loi }}</p>
  </form>
</template>

<style scoped>
input {
  flex: 1;
  min-width: 0;
}
p {
  font-size: 13.5px;
}
</style>
