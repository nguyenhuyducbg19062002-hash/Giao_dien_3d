<script setup>
import { computed, ref, watch } from 'vue'
import Icon from '@/chung/Icon.vue'
import HopHoi from './HopHoi.vue'
import { TEN_NGUON, viecCua } from './loc.js'
import { hoiCai, taoViec, viec } from './viec.js'

/* Một gói trong kho. capNhat: đang ở danh sách cập nhật chứ không phải kết quả tìm. */
const props = defineProps({
  goi: { type: Object, required: true },
  hoi: { type: Boolean, default: false },
  capNhat: { type: Boolean, default: false },
})
const emit = defineEmits(['hoi', 'thoi'])

const them = ref(null)
const dangLam = computed(() => viecCua(viec.value, props.goi.id))
const g = computed(() => ({ ...props.goi, ...them.value }))
const viecChu = computed(() => (props.capNhat ? 'Cập nhật' : 'Cài'))
const phu = computed(() => {
  const x = g.value
  const pb = props.capNhat ? `${x.phienBan} lên ${x.moi}` : x.phienBan
  return [x.hang, pb].filter(Boolean).join(', ')
})

/* Bảng tìm của winget không kèm hãng đầy đủ, nên hỏi thêm khi người dùng sắp cài. */
watch(
  () => props.hoi,
  async (mo) => {
    if (!mo || them.value) return
    const d = await hoiCai('chi-tiet', { id: props.goi.id }).catch(() => null)
    if (d) them.value = { hang: d.hang, ...(props.capNhat ? {} : { phienBan: d.phienBan }) }
  },
)

function lam() {
  emit('thoi')
  const { id } = props.goi
  if (props.capNhat) taoViec('cap-nhat', { id: [id], dongY: true })
  else taoViec('cai', { id, dongY: true })
}
</script>

<template>
  <li class="dong" :class="{ 'mo-hoi': hoi }">
    <span class="bi"><Icon :ten="capNhat ? 'rotate-ccw' : 'download'" /></span>
    <span class="ten">
      <b>{{ g.ten }}</b>
      <span class="mo">{{ phu }}</span>
      <span class="mo">{{ TEN_NGUON[g.nguon] }}, mã {{ g.ma }}</span>
    </span>
    <button
      v-if="!hoi"
      class="sec"
      :disabled="!!dangLam"
      :aria-label="viecChu + ' ' + g.ten"
      @click="emit('hoi')"
    >
      {{ dangLam ? 'Đang làm' : viecChu }}
    </button>
    <HopHoi v-else :dong-y="viecChu + ' ngay'" @chon="lam" @bo="emit('thoi')">
      <b>{{ viecChu }} {{ g.ten }}?</b>
      <span>Lấy từ {{ TEN_NGUON[g.nguon] }}, mã gói {{ g.ma }}{{ g.hang ? ', của ' + g.hang : '' }}.</span>
      <span class="mo">Bấm {{ viecChu }} ngay là bạn đồng ý với điều khoản của kho và của ứng dụng này.</span>
    </HopHoi>
  </li>
</template>

<style scoped src="./the.css"></style>
