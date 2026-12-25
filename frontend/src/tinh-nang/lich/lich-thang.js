import { congNgay, maNgay, tuMa } from './du-lieu.js'

export const THU_DAI = ['Chủ Nhật', 'Thứ Hai', 'Thứ Ba', 'Thứ Tư', 'Thứ Năm', 'Thứ Sáu', 'Thứ Bảy']
export const THU_NGAN = ['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7']
/* Tuần bắt đầu thứ Hai */
export const THU_TU = [1, 2, 3, 4, 5, 6, 0]

export const thuCua = (ma) => tuMa(ma).getDay()
/** Vị trí trong tuần: thứ Hai 0, Chủ Nhật 6. */
export const viTriThu = (ma) => (thuCua(ma) + 6) % 7
export const tuanCua = (ma) => {
  const dau = congNgay(ma, -viTriThu(ma))
  return Array.from({ length: 7 }, (_, i) => congNgay(dau, i))
}

export const thangCua = (ma) => ma.slice(0, 7)
export function congThang(thang, n) {
  const [y, m] = thang.split('-').map(Number)
  return thangCua(maNgay(new Date(y, m - 1 + n, 1)))
}
/** Các ngày của tháng và số ô trống trước ngày 1. */
export function oThang(thang) {
  const [y, m] = thang.split('-').map(Number)
  const so = new Date(y, m, 0).getDate()
  const dau = thang + '-01'
  return { trong: viTriThu(dau), ngay: Array.from({ length: so }, (_, i) => congNgay(dau, i)) }
}

const namNeuKhac = (nam, namNay) => (nam === namNay ? '' : ', ' + nam)
export function tenThang(thang, namNay) {
  const [y, m] = thang.split('-').map(Number)
  return 'Tháng ' + m + namNeuKhac(y, namNay)
}
export function tenNgay(ma, namNay) {
  const d = tuMa(ma)
  return `${THU_DAI[d.getDay()]}, ${d.getDate()} tháng ${d.getMonth() + 1}${namNeuKhac(d.getFullYear(), namNay)}`
}
export function tenTuan(ma, namNay) {
  const tuan = tuanCua(ma)
  const a = tuMa(tuan[0])
  const b = tuMa(tuan[6])
  const thangDau = a.getMonth() === b.getMonth() ? '' : ' tháng ' + (a.getMonth() + 1)
  return `Tuần ${a.getDate()}${thangDau} đến ${b.getDate()} tháng ${b.getMonth() + 1}${namNeuKhac(b.getFullYear(), namNay)}`
}
