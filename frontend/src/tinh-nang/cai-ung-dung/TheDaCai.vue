<script setup>
import { computed, onMounted, ref } from 'vue'
import DongDaCai from './DongDaCai.vue'
import { SAP_XEP, locDaCai } from './loc.js'
import { docCai, khiXongViec, loi } from './viec.js'

const thuong = ref(null)
const store = ref(null)
const chu = ref('')
const xep = ref('ten')
const phu = ref(false)
const hoi = ref('')

const tatCa = computed(() => [...(thuong.value ?? []), ...(store.value ?? [])])
const hien = computed(() => locDaCai(tatCa.value, { chu: chu.value, xep: xep.value, phu: phu.value }))
const soPhu = computed(() => tatCa.value.filter((a) => a.thanhPhan).length)
const dangTai = computed(() => !thuong.value || !store.value)

/* Ứng dụng Store phải hỏi lâu hơn, nên ứng dụng thường hiện trước. */
function tai() {
  const lay = (ten, vao) =>
    docCai(ten).then(
      (ds) => (vao.value = ds ?? []),
      (e) => {
        vao.value ??= []
        loi.value = e.message
      },
    )
  lay('da-cai', thuong)
  lay('da-cai-store', store)
}
onMounted(tai)
khiXongViec(tai)
</script>

<template>
  <section class="khung">
    <header class="dau">
      <h1>Đã cài</h1>
      <span class="mo">{{ hien.length }} ứng dụng{{ dangTai ? ', đang tải thêm' : '' }}</span>
      <div class="o-tim"><input v-model="chu" type="search" placeholder="Tìm trong ứng dụng đã cài" /></div>
      <div class="chips" role="group" aria-label="Sắp xếp">
        <button v-for="s in SAP_XEP" :key="s.id" :class="{ on: xep === s.id }" @click="xep = s.id">
          {{ s.ten }}
        </button>
      </div>
      <label v-if="soPhu" class="phu">
        <input v-model="phu" type="checkbox" class="sw" />Hiện {{ soPhu }} thành phần phụ
      </label>
    </header>
    <ul class="ds">
      <DongDaCai
        v-for="a in hien"
        :key="a.id"
        :app="a"
        :hoi="hoi === a.id"
        @hoi="hoi = a.id"
        @thoi="hoi = ''"
      />
      <li v-if="!hien.length" class="trong">
        {{ dangTai ? 'Đang tải danh sách' : 'Không có ứng dụng nào tên như vậy' }}
      </li>
    </ul>
  </section>
</template>

<style scoped src="./the.css"></style>
<style scoped>
.phu {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 9px;
  cursor: pointer;
}
</style>
