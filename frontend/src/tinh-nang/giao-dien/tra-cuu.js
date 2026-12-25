import { cauHinh } from '@/chung/cau-hinh.js'
import { GIAO_DIEN } from './danh-sach.js'

/** Giao diện theo mã, kể cả bản người dùng tải lên. Mã đã bị xóa thì về giao diện đầu tiên. */
export const timGiaoDien = (ma) =>
  GIAO_DIEN.find((g) => g.id === ma) ?? cauHinh.giaoDienTaiLen.find((g) => g.id === ma) ?? GIAO_DIEN[0]

export const bienTheCua = (g) => cauHinh.giaoDien.bienThe[g.id] ?? g.bienThe?.[0][0]

/** Hai biến thể đầu của Katana là nền giấy sáng, các biến thể đêm cần chữ sáng. */
export function canChuToi(g) {
  return g.id === 'katana' ? ['0', '1'].includes(bienTheCua(g)) : !!g.chuToi
}
