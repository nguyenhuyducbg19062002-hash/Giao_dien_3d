import { onScopeDispose } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { doiNgauNhien } from './doi.js'

const NHIP = 30_000

/** 'doi' khi đã tới giờ, 'dat-moc' khi chưa có mốc hoặc đồng hồ máy bị chỉnh lùi, null là chờ tiếp. */
export function viecTuDoi({ tuDoi, lanDoi }, bayGio) {
  if (!tuDoi) return null
  if (!lanDoi || lanDoi > bayGio) return 'dat-moc'
  return bayGio - lanDoi >= tuDoi * 1000 ? 'doi' : null
}

/** Gọi một lần ở lớp nền chính. Hỏi giờ theo nhịp thay vì hẹn một lần, vì máy ngủ thì hẹn giờ đứng lại. */
export function tuDoiGiaoDien() {
  const xem = () => {
    const viec = viecTuDoi(cauHinh.giaoDien, Date.now())
    if (viec === 'doi') doiNgauNhien()
    if (viec === 'dat-moc') dat('giaoDien', { lanDoi: Date.now() })
  }
  xem()
  const hen = setInterval(xem, NHIP)
  onScopeDispose(() => clearInterval(hen))
}
