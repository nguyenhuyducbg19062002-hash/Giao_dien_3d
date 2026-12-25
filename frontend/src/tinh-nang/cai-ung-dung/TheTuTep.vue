<script setup>
import { onActivated, ref } from 'vue'
import DongTep from './DongTep.vue'
import { docCai, hoiCai, thu } from './viec.js'

const MOI_LAN = 8
const ds = ref(null)
const thuMuc = ref('')
const chuKy = ref({})
const duongDan = ref('')
const dan = ref(null)
const hoi = ref('')

const kyCua = (duong) => hoiCai('chu-ky', { duong })
const ghi = (ks) => (chuKy.value = { ...chuKy.value, ...Object.fromEntries(ks.map((k) => [k.duong, k])) })

/* Đọc chữ ký phải đọc hết tệp nên chậm: danh sách hiện trước, chữ ký điền dần. */
async function tai() {
  const r = await thu(() => docCai('tep'))
  ds.value = r?.tep ?? []
  thuMuc.value = r?.thuMuc ?? ''
  const chua = ds.value.map((t) => t.duong).filter((d) => !chuKy.value[d])
  for (let i = 0; i < chua.length; i += MOI_LAN) {
    const nhom = chua.slice(i, i + MOI_LAN)
    ghi(await kyCua(nhom).catch(() => nhom.map((duong) => ({ duong, trangThai: 'loi', hang: '' }))))
  }
}
onActivated(tai)

/* Đường dẫn dán vào cũng phải cho xem chữ ký trước khi mở. */
async function xem() {
  const duong = duongDan.value.trim()
  dan.value = null
  const ks = await thu(() => kyCua([duong]))
  if (!ks) return
  ghi(ks)
  dan.value = { duong, ten: duong.replace(/^"|"$/g, '').split(/[\\/]/).pop() }
  hoi.value = duong
}
</script>

<template>
  <section class="khung">
    <header class="dau">
      <h1>Cài từ tệp</h1>
      <form class="o-tim" @submit.prevent="xem">
        <input v-model="duongDan" spellcheck="false" placeholder="Dán đường dẫn tệp .exe, .msi hoặc .msix" />
        <button class="pri" :disabled="!duongDan.trim()">Xem tệp</button>
      </form>
    </header>
    <ul class="ds">
      <DongTep
        v-if="dan"
        :key="'dan' + dan.duong"
        :tep="dan"
        :chu-ky="chuKy[dan.duong]"
        :hoi="hoi === dan.duong"
        @hoi="hoi = dan.duong"
        @thoi="hoi = ''"
      />
      <li v-if="ds?.length" class="muc mo">Trong Tải xuống ({{ thuMuc }})</li>
      <DongTep
        v-for="t in ds ?? []"
        :key="t.duong"
        :tep="t"
        :chu-ky="chuKy[t.duong]"
        :hoi="hoi === t.duong && !(dan?.duong === t.duong)"
        @hoi="hoi = t.duong"
        @thoi="hoi = ''"
      />
      <li v-if="!ds?.length" class="trong">
        {{
          ds
            ? 'Không có tệp cài đặt nào trong Tải xuống' + (thuMuc && ' (' + thuMuc + ')')
            : 'Đang xem Tải xuống'
        }}
      </li>
    </ul>
  </section>
</template>

<style scoped src="./the.css"></style>
<style scoped>
.muc {
  padding: 6px 12px;
}
</style>
