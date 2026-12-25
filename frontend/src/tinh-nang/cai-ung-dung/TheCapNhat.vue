<script setup>
import { computed, onMounted, ref } from 'vue'
import DongGoi from './DongGoi.vue'
import HopHoi from './HopHoi.vue'
import { TEN_NGUON, viecCua } from './loc.js'
import { hoiCai, khiXongViec, taoViec, thu, viec } from './viec.js'

const kq = ref(null)
const dangTai = ref(false)
const hoi = ref('')
const hoiHet = ref(false)
const conLai = computed(() => (kq.value?.goi ?? []).filter((g) => !viecCua(viec.value, g.id)))

let hoiLai = false

/* Việc xong giữa lúc đang kiểm tra thì kết quả đã cũ, phải kiểm tra lại lần nữa. */
async function tai(dongY = false) {
  hoiLai = dangTai.value
  if (hoiLai) return
  dangTai.value = true
  do {
    hoiLai = false
    kq.value = (await thu(() => hoiCai('ban-moi', { dongY }))) ?? kq.value
  } while (hoiLai)
  dangTai.value = false
}
onMounted(() => tai())
khiXongViec(() => tai())

function capNhatHet() {
  hoiHet.value = false
  taoViec('cap-nhat', { id: conLai.value.map((g) => g.id), dongY: true })
}
</script>

<template>
  <section class="khung">
    <header class="dau">
      <h1>Cập nhật</h1>
      <button class="sec" :disabled="dangTai" @click="tai()">
        {{ dangTai ? 'Đang kiểm tra' : 'Kiểm tra lại' }}
      </button>
      <button v-if="conLai.length > 1 && !hoiHet" class="pri het" @click="hoiHet = true">
        Cập nhật tất cả
      </button>
      <div v-if="hoiHet" class="bf hop">
        <HopHoi :dong-y="'Cập nhật ' + conLai.length + ' ứng dụng'" @chon="capNhatHet" @bo="hoiHet = false">
          <b>Cập nhật cả {{ conLai.length }} ứng dụng?</b>
          <span>
            Nhịp Ngày làm lần lượt từng cái. Ứng dụng đang mở có thể bị đóng, và Windows có thể hỏi quyền
            nhiều lần.
          </span>
          <span class="mo">Bấm cập nhật là bạn đồng ý với điều khoản của kho và của từng ứng dụng.</span>
        </HopHoi>
      </div>
      <div v-if="kq?.canDongY.length" class="bf hop">
        <span>
          {{ kq.canDongY.map((n) => TEN_NGUON[n]).join(', ') }} cần bạn đồng ý điều khoản trước khi kiểm tra ở
          đó. Windows sẽ gửi vùng của máy (ví dụ VN) cho Microsoft.
        </span>
        <button class="sec dong-y" @click="tai(true)">Đồng ý và kiểm tra lại</button>
      </div>
      <p v-if="kq?.loi.length" class="mo">
        Chưa kiểm tra được ở {{ kq.loi.map((n) => TEN_NGUON[n]).join(', ') }}. Kiểm tra mạng rồi thử lại.
      </p>
    </header>
    <ul class="ds">
      <DongGoi
        v-for="g in kq?.goi ?? []"
        :key="g.id"
        :goi="g"
        cap-nhat
        :hoi="hoi === g.id"
        @hoi="hoi = g.id"
        @thoi="hoi = ''"
      />
      <li v-if="!kq?.goi.length" class="trong">
        {{ dangTai || !kq ? 'Đang kiểm tra bản mới' : 'Mọi ứng dụng winget biết đều đang là bản mới nhất' }}
      </li>
    </ul>
  </section>
</template>

<style scoped src="./the.css"></style>
<style scoped>
.het {
  padding: 9px 20px;
}
.hop {
  flex: 1 1 100%;
}
.dong-y {
  align-self: flex-start;
}
</style>
