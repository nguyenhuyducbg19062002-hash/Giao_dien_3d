import { congNgay, coTrongNgay } from './du-lieu.js'
import { thuCua, viTriThu } from './lich-thang.js'

/* Đổi lịch lặp. Mọi hàm trả bản mới, không sửa bản đưa vào. */
const MOT_NAM = 366

export const laLap = (l) => l.lap !== 'khong'
const xongNgay = (l, ngay) => l.xong?.[ngay]
const boKhoa = (o, khoa) => Object.fromEntries(Object.entries(o ?? {}).filter(([k]) => k !== khoa))

/** Lần gần nhất từ ngày `tu` trở đi, không có trong một năm thì null. */
export function lanToi(l, tu) {
  let ngay = tu > l.ngay ? tu : l.ngay
  for (let i = 0; i < MOT_NAM; i++, ngay = congNgay(ngay, 1)) if (coTrongNgay(l, ngay)) return ngay
  return null
}

const toiThu = (ngay, thu) => {
  while (!thu.includes(thuCua(ngay))) ngay = congNgay(ngay, 1)
  return ngay
}

/** Đổi kiểu lặp khi đang xem lần ở `ngayXem`; ngày bắt đầu luôn khớp kiểu lặp vì coTrongNgay tính cả ngày đó. */
export function doiLap(l, lap, ngayXem) {
  if (lap === 'khong') return { ...l, lap, ngay: ngayXem, boQua: [] }
  if (lap === 'tuan') return { ...l, lap, ngay: toiThu(l.ngay, [thuCua(ngayXem)]) }
  return { ...l, lap, ngay: Array.isArray(lap) ? toiThu(l.ngay, lap) : l.ngay }
}

export const boMotNgay = (l, ngay) => ({
  ...l,
  boQua: [...(l.boQua ?? []), ngay],
  xong: boKhoa(l.xong, ngay),
})

/** Chỉ ngày này: bỏ ngày đó khỏi lịch lặp, thêm một lịch lẻ mang theo phần đã đánh dấu. */
export function tachMotNgay(l, ngay, moi, id) {
  const daXong = xongNgay(l, ngay)
  const le = { ...l, ...moi, id, lap: 'khong', boQua: [], xong: daXong ? { [moi.ngay]: daXong } : {} }
  return [boMotNgay(l, ngay), le]
}

const lechThu = (tu, den) => viTriThu(den) - viTriThu(tu)

/** Dời tất cả có nghĩa khi đổi giờ, hoặc đổi thứ của lịch lặp theo thứ. */
export const doiTatCaDuoc = (l, ngay, moi) =>
  moi.bd !== l.bd || moi.kt !== l.kt || (l.lap !== 'ngay' && lechThu(ngay, moi.ngay) !== 0)

export function doiTatCa(l, ngay, moi) {
  const ra = { ...l, bd: moi.bd, kt: moi.kt }
  if (l.lap === 'ngay') return ra
  if (!laLap(l)) {
    const daXong = xongNgay(l, ngay)
    return { ...ra, ngay: moi.ngay, xong: daXong ? { [moi.ngay]: daXong } : {} }
  }
  const lech = lechThu(ngay, moi.ngay)
  if (!lech) return ra
  const thuCu = thuCua(ngay)
  const doi = (n) => (thuCua(n) === thuCu ? congNgay(n, lech) : n)
  if (Array.isArray(l.lap)) ra.lap = [...new Set(l.lap.map((t) => (t === thuCu ? thuCua(moi.ngay) : t)))]
  ra.ngay = doi(l.ngay)
  if (Array.isArray(ra.lap)) ra.ngay = toiThu(ra.ngay, ra.lap)
  if (moi.ngay < ra.ngay) ra.ngay = moi.ngay
  ra.boQua = (l.boQua ?? []).map(doi).filter((n) => n !== moi.ngay)
  ra.xong = Object.fromEntries(Object.entries(l.xong ?? {}).map(([n, x]) => [doi(n), x]))
  return ra
}
