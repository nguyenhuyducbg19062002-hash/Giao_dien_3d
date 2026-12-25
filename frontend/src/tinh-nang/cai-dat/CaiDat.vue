<script setup>
import { computed, ref, watch } from 'vue'
import { nhanThamSo } from '@/chung/tham-so.js'
import Icon from '@/chung/Icon.vue'
import { MUC } from './muc.js'
import './cai-dat.css'

const dang = ref(MUC[0].id)
const noiDung = ref(null)
const muc = computed(() => MUC.find((m) => m.id === dang.value))
const veWindows = MUC.find((m) => m.noi)

nhanThamSo('cai-dat', (t) => {
  if (MUC.some((m) => m.id === t.muc)) dang.value = t.muc
})
watch(dang, () => (noiDung.value.scrollTop = 0))
</script>

<template>
  <main class="cai-dat">
    <nav aria-label="Mục cài đặt">
      <button
        v-for="m in MUC"
        :key="m.id"
        :class="{ on: m.id === dang, noi: m.noi }"
        :aria-current="m.id === dang ? 'page' : undefined"
        :aria-label="m.ten"
        :title="m.ten"
        @click="dang = m.id"
      >
        <Icon :ten="m.hinh" /><span>{{ m.ten }}</span>
      </button>
    </nav>
    <div ref="noiDung" class="noi-dung">
      <h2>{{ muc.ten }}</h2>
      <component :is="muc.trang" />
      <!-- cửa sổ hẹp: thanh bên chỉ còn hình, nên giữ lối về Windows bằng chữ -->
      <button v-if="dang !== veWindows.id" class="sec loi-ve" @click="dang = veWindows.id">
        <Icon :ten="veWindows.hinh" />{{ veWindows.ten }}
      </button>
    </div>
  </main>
</template>
