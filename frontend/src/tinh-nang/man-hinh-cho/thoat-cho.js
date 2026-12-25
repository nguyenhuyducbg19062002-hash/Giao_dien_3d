import { onMounted, onScopeDispose } from 'vue'
import { dongCuaSo } from '@/api.js'

const BO_QUA_CHUOT_MS = 600
const RE_CHUOT = 30

/** Khi nào thì rời màn hình chờ. Trả về các hàm nhận sự kiện, thoat chỉ được gọi một lần. */
export function boThoat(thoat, bayGio = () => performance.now()) {
  const luc = bayGio()
  let goc = null
  let xong = false
  const dong = () => {
    if (xong) return
    xong = true
    thoat()
  }
  const conSom = () => bayGio() - luc < BO_QUA_CHUOT_MS
  return {
    // giữ nguyên phím vừa dùng để mở thì không tính
    phim: (e) => e.repeat || dong(),
    bam: () => conSom() || dong(),
    re({ screenX: x, screenY: y }) {
      if (conSom()) return
      goc ??= { x, y }
      if (Math.hypot(x - goc.x, y - goc.y) > RE_CHUOT) dong()
    },
  }
}

export function thoatKhiDungMay() {
  const bo = boThoat(() => dongCuaSo('cho'))
  const nghe = { keydown: bo.phim, pointerdown: bo.bam, pointermove: bo.re }
  // gói web giành bàn phím thì phím bấm không tới được trang này
  const giuPhim = () => setTimeout(() => window.focus())
  onMounted(() => {
    for (const [ten, ham] of Object.entries(nghe)) addEventListener(ten, ham)
    addEventListener('blur', giuPhim)
    window.focus()
  })
  onScopeDispose(() => {
    for (const [ten, ham] of Object.entries(nghe)) removeEventListener(ten, ham)
    removeEventListener('blur', giuPhim)
  })
}
