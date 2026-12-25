<script setup>
import { ref } from 'vue'
import { nghe } from '@/api.js'
import { lam, mo, taiMay, tin } from './trang-thai.js'
import ChayNgam from './ChayNgam.vue'
import ConAmThanh from './ConAmThanh.vue'
import ConMang from './ConMang.vue'
import ConTroNang from './ConTroNang.vue'
import NutNhanh from './NutNhanh.vue'

const THE = [
  ['nhanh', 'Nút nhanh'],
  ['ngam', 'Chạy ngầm'],
]
const CON = { mang: ConMang, am: ConAmThanh, 'tro-nang': ConTroNang }
const the = ref('nhanh')
const con = ref(null)

function doiThe(t) {
  the.value = t
  con.value = null
}
lam(taiMay)
nghe('hien', () => {
  con.value = null
  tin.value = null
  lam(taiMay)
})
</script>

<template>
  <main aria-label="Khay hệ thống">
    <nav class="chips">
      <button
        v-for="[id, ten] in THE"
        :key="id"
        :class="{ on: the === id }"
        :aria-pressed="the === id"
        @click="doiThe(id)"
      >
        {{ ten }}
      </button>
    </nav>
    <div class="than" :class="{ cuon: the === 'nhanh' }">
      <ChayNgam v-if="the === 'ngam'" />
      <component :is="CON[con]" v-else-if="con" @ve="con = null" />
      <NutNhanh v-else @con="con = $event" />
    </div>
    <p v-if="tin" class="tin" role="status">
      {{ tin.chu }}
      <button v-if="tin.lienKet" @click="mo(tin.lienKet)">Mở</button>
    </p>
  </main>
</template>

<style scoped>
main {
  position: fixed;
  inset: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  border-radius: 26px;
  background: var(--dac);
}
.chips {
  flex: none;
}
.than {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.cuon {
  overflow: auto;
  scrollbar-width: thin;
}
.cuon > :deep(*) {
  flex-shrink: 0;
}
.tin {
  position: absolute;
  left: 50%;
  bottom: 70px;
  translate: -50%;
  width: max-content;
  max-width: calc(100% - 32px);
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 18px;
  border-radius: 20px;
  background: var(--ink);
  color: var(--dac);
}
.tin button {
  flex: none;
  font-weight: 800;
  text-decoration: underline;
}
</style>
