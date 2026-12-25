import { computed, ref } from 'vue'

/* Đồng hồ dùng chung của cửa sổ, đổi mỗi giây. */
export const bayGio = ref(new Date())
setInterval(() => (bayGio.value = new Date()), 1000)

const THU = ['Chủ Nhật', 'Thứ Hai', 'Thứ Ba', 'Thứ Tư', 'Thứ Năm', 'Thứ Sáu', 'Thứ Bảy']
const hai = (n) => String(n).padStart(2, '0')
export const gioPhut = computed(() => hai(bayGio.value.getHours()) + ':' + hai(bayGio.value.getMinutes()))
export const thuNgay = computed(() => {
  const d = bayGio.value
  return `${THU[d.getDay()]}, ${d.getDate()} tháng ${d.getMonth() + 1}`
})
