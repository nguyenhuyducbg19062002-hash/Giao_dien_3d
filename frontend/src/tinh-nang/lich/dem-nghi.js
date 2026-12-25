import { computed, ref } from 'vue'
import { bayGio } from '@/chung/dong-ho.js'

/* Tính theo giờ đồng hồ nên cửa sổ bị che hay máy chậm vẫn đúng. */
const dat = ref({ het: 0, dai: 0 })
export const nghiCon = computed(() =>
  Math.max(0, Math.min(dat.value.dai, Math.ceil((dat.value.het - bayGio.value) / 1000))),
)
export const batNghi = (giay) => (dat.value = { het: Date.now() + giay * 1000, dai: giay })
export const thoiNghi = () => batNghi(0)
