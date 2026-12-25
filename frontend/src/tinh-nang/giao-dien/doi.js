import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { GIAO_DIEN } from './danh-sach.js'

const PHAN = ['nen', 'cho', 'ui', 'term']

export const dungGiaoDien = (ma, phan = PHAN) => dat('giaoDien', Object.fromEntries(phan.map((p) => [p, ma])))

export function doiNgauNhien() {
  const ds = [...GIAO_DIEN, ...cauHinh.giaoDienTaiLen].filter((g) => g.id !== cauHinh.giaoDien.nen)
  return dungGiaoDien(ds[Math.floor(Math.random() * ds.length)].id)
}
