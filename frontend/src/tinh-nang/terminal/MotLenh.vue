<script setup>
import { computed } from 'vue'
import NoiDangO from './NoiDangO.vue'

const props = defineProps({ muc: { type: Object, required: true } })

const DAI = 70
const tieuDe = computed(() => (props.muc.ten && props.muc.lenh.length > DAI ? props.muc.ten : props.muc.lenh))
const ketQua = computed(() => {
  const m = props.muc
  if (m.xong === null) return 'Đang chạy…'
  if (m.dongPhien) return 'PowerShell đã đóng. Lệnh sau sẽ mở phiên mới.'
  if (m.daDung) return 'Đã dừng'
  if (m.xong !== 0) return `Có lỗi (mã ${m.xong})`
  return m.doan.length ? '' : 'Xong'
})
const hong = computed(() => props.muc.xong !== null && props.muc.xong !== 0 && !props.muc.daDung)
</script>

<template>
  <article>
    <div class="dong">
      <NoiDangO :noi="muc.noi" /><code :title="muc.lenh">{{ tieuDe }}</code>
    </div>
    <p v-if="muc.daCat" class="ket">Đã bỏ bớt phần đầu vì quá dài</p>
    <pre v-if="muc.doan.length"><span
      v-for="(d, i) in muc.doan" :key="i" :class="{ loi: d.loi }">{{ d.chu }}</span></pre>
    <p v-if="ketQua" class="ket" :class="{ loi: hong }">{{ ketQua }}</p>
  </article>
</template>

<style scoped>
article {
  padding-bottom: 14px;
}
.dong {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px 11px;
}
code {
  font: inherit;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
pre {
  font: inherit;
  padding: 3px 0;
  color: #d9d3ee;
  overflow-x: auto;
  scrollbar-width: thin;
  scrollbar-color: #ffffff40 #0000;
}
.ket {
  color: #b9b2d6;
  font-size: 13px;
}
.loi {
  color: #ff9d9d;
}
</style>
