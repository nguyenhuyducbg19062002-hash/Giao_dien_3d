<script setup>
import { ref } from 'vue'
import Icon from '@/chung/Icon.vue'
import { tuOChon } from './chon-tep.js'

defineProps({ dangThem: { type: Boolean, default: false } })
const emit = defineEmits(['chon'])
const oTep = ref(null)
const oThuMuc = ref(null)

function nhan(o) {
  const ds = tuOChon(o.files)
  o.value = ''
  if (ds.length) emit('chon', ds)
}
</script>

<template>
  <section>
    <h2>Tải giao diện lên</h2>
    <p>Kéo ảnh, video, ảnh động hoặc gói hình nền web (.zip, thư mục) thả vào đây</p>
    <div>
      <button class="sec" :disabled="dangThem" @click="oTep.click()">
        <Icon ten="image-plus" />Chọn tệp
      </button>
      <button class="sec" :disabled="dangThem" @click="oThuMuc.click()">
        <Icon ten="folder" />Chọn thư mục
      </button>
    </div>
    <input
      ref="oTep"
      type="file"
      accept="image/*,video/mp4,video/webm,.zip,.html"
      multiple
      hidden
      @change="nhan($event.target)"
    />
    <input ref="oThuMuc" type="file" webkitdirectory hidden @change="nhan($event.target)" />
  </section>
</template>

<style scoped>
section {
  flex: 1;
  min-height: 200px;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 8px;
  padding: 20px;
  border-radius: 20px;
  text-align: center;
  color: #2b2a4c;
  background: linear-gradient(#c9c4ee, #ffd9cc);
}
h2 {
  font-size: 21px;
  font-weight: 800;
}
div {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
  margin-top: 10px;
}
.sec {
  background: #fff;
}
.sec:disabled {
  opacity: 0.5;
  cursor: default;
}
</style>
