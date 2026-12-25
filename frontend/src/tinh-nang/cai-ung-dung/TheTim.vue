<script setup>
import { ref } from 'vue'
import DongGoi from './DongGoi.vue'
import { TEN_NGUON } from './loc.js'
import { hoiCai, thu } from './viec.js'

const chu = ref('')
const daTim = ref('')
const kq = ref(null)
const dangTim = ref(false)
const hoi = ref('')
let luot = 0

async function tim(dongY = false) {
  const q = chu.value.trim()
  if (!q) return
  const nay = ++luot
  dangTim.value = true
  hoi.value = ''
  const r = await thu(() => hoiCai('tim', { chu: q, dongY }))
  if (nay !== luot) return
  dangTim.value = false
  kq.value = r ?? null
  daTim.value = q
}
</script>

<template>
  <section class="khung">
    <header class="dau">
      <h1>Tìm và cài</h1>
      <form class="o-tim" @submit.prevent="tim()">
        <input v-model="chu" type="search" maxlength="100" placeholder="Tên ứng dụng, ví dụ Zalo" autofocus />
        <button class="pri" :disabled="!chu.trim() || dangTim">{{ dangTim ? 'Đang tìm' : 'Tìm' }}</button>
      </form>
      <div v-if="kq?.canDongY.length" class="bf dieu-khoan">
        <span>
          {{ kq.canDongY.map((n) => TEN_NGUON[n]).join(', ') }} cần bạn đồng ý điều khoản trước khi tìm ở đó.
          Windows sẽ gửi vùng của máy (ví dụ VN) cho Microsoft.
        </span>
        <button class="sec" @click="tim(true)">Đồng ý và tìm lại</button>
      </div>
      <p v-if="kq?.loi.length" class="mo">
        Chưa tìm được ở {{ kq.loi.map((n) => TEN_NGUON[n]).join(', ') }}. Kiểm tra mạng rồi tìm lại.
      </p>
    </header>
    <ul class="ds" :class="{ cu: dangTim }">
      <DongGoi
        v-for="g in kq?.goi ?? []"
        :key="g.id"
        :goi="g"
        :hoi="hoi === g.id"
        @hoi="hoi = g.id"
        @thoi="hoi = ''"
      />
      <li v-if="!kq?.goi.length" class="trong">
        <template v-if="dangTim">Đang tìm trong kho winget và Microsoft Store</template>
        <template v-else-if="kq"
          >Không thấy ứng dụng nào tên “{{ daTim }}”. Thử tên tiếng Anh của nó.</template
        >
        <template v-else
          >Gõ tên ứng dụng rồi bấm Tìm. Nhịp Ngày tìm trong kho winget và Microsoft Store.</template
        >
      </li>
    </ul>
  </section>
</template>

<style scoped src="./the.css"></style>
<style scoped>
.cu {
  opacity: 0.5;
}
.dieu-khoan {
  flex: 1 1 100%;
  align-items: flex-start;
}
</style>
