<script setup>
import { computed, onUnmounted, ref } from 'vue'
import { doc, gui, nghe } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import { cuaBan, dangGiu, doiGiu, dungLuong, heThong, hinhCua, khongCan, tongMb } from './chay-ngam.js'
import { bao, lam } from './trang-thai.js'
import UngDungNgam from './UngDungNgam.vue'

const ds = ref(null)
const daTat = ref([])
const dangTat = ref([])
const giu = computed(() => cauHinh.giuChayNgam)
const dangChay = computed(() => cuaBan(ds.value ?? []))
const don = computed(() => khongCan(ds.value ?? [], giu.value))

const tai = () =>
  lam(async () => {
    ds.value = await doc('chay-ngam')
    daTat.value = daTat.value.filter((t) => !ds.value.some((a) => a.id === t.id))
  })
tai()
onUnmounted(nghe('hien', tai))

async function tat(nhom) {
  dangTat.value = nhom.map((a) => a.id)
  const kq = await Promise.allSettled(nhom.map((a) => gui('chay-ngam/tat', { id: a.id })))
  dangTat.value = []
  const xong = nhom.filter((a, i) => kq[i].status === 'fulfilled')
  daTat.value = [...daTat.value.filter((t) => !xong.some((a) => a.id === t.id)), ...xong]
  await tai()
  const loi = kq.find((k) => k.status === 'rejected')
  if (loi) bao(loi.reason.message)
  else
    bao(
      `Đã tắt ${xong.length === 1 ? xong[0].ten : xong.length + ' ứng dụng'}, nhẹ ${dungLuong(tongMb(xong))}`,
    )
}
</script>

<template>
  <div class="kd">
    <b class="ten">Đang chạy ngầm</b>
    <span v-if="ds" class="tong">{{
      dangChay.length
        ? `${dangChay.length} ứng dụng, ${dungLuong(tongMb(dangChay))}`
        : 'Không có ứng dụng nào'
    }}</span>
  </div>
  <div class="ds">
    <UngDungNgam
      v-for="a in dangChay"
      :key="a.id"
      :ung-dung="a"
      :giu="dangGiu(a, giu)"
      :dang-tat="dangTat.includes(a.id)"
      @giu="lam(() => dat('giuChayNgam', doiGiu(a, giu)))"
      @tat="tat([a])"
    />
    <template v-if="daTat.length">
      <h4>Đã tắt</h4>
      <div v-for="a in daTat" :key="a.id" class="kr mo">
        <span class="bi"><Icon :ten="hinhCua(a)" /></span>
        <div>
          <b>{{ a.ten }}</b>
        </div>
      </div>
    </template>
    <template v-if="ds">
      <h4>Hệ thống, nên để chạy</h4>
      <UngDungNgam v-for="a in heThong(ds)" :key="a.id" :ung-dung="a" />
    </template>
  </div>
  <button v-if="ds" class="pri" :disabled="!don.length || dangTat.length > 0" @click="tat(don)">
    {{
      dangTat.length
        ? 'Đang tắt'
        : don.length
          ? `Tắt ${don.length} ứng dụng không cần, nhẹ ${dungLuong(tongMb(don))}`
          : 'Không còn ứng dụng không cần'
    }}
  </button>
</template>

<style scoped src="./khay.css"></style>
<style scoped>
.ten {
  font-size: 16px;
  font-weight: 800;
}
.tong {
  color: var(--soft);
  font-size: 13px;
}
.ds {
  flex: 1;
  min-height: 0;
  overflow: auto;
  scrollbar-width: thin;
  margin: 0 -6px;
  padding: 0 6px;
}
h4 {
  margin: 12px 0 4px;
}
.mo .bi {
  opacity: 0.45;
}
.pri {
  flex: none;
}
</style>
