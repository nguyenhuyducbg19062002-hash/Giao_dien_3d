import { ref } from 'vue'
import { doc, moLienKet, nghe } from '@/api.js'

/** Mạng, âm lượng, pin; null khi chưa đọc xong. */
export const may = ref(null)
/** Dòng báo dưới đáy khay: { chu, lienKet } */
export const tin = ref(null)
let hen = 0

nghe('trang-thai-may', (v) => (may.value = v))

export async function taiMay() {
  may.value = await doc('trang-thai-may')
}

export function bao(chu, lienKet = null) {
  tin.value = { chu, lienKet }
  clearTimeout(hen)
  hen = setTimeout(() => (tin.value = null), 5000)
}

/** Chạy một việc, lỗi thì hiện câu Java trả về. true khi xong. */
export async function lam(viec, lienKet = null) {
  try {
    await viec()
    return true
  } catch (e) {
    bao(e.message, lienKet)
    return false
  }
}

export const mo = (url) =>
  lam(async () => {
    if ((await moLienKet(url)) === false) throw new Error('Không mở được mục này của Windows')
  })
