/* Một lịch: { id, ngay: 'YYYY-MM-DD', bd, kt (phút trong ngày), loai, ten, ghiChu, viec: ['...'],
     baiTap: [{ ten, nghi, hiep: ['10 × 14 kg', ...] }], lap: 'khong' | 'ngay' | 'tuan' | [thứ 0-6],
     boQua: [ngày đã xóa lẻ], xong: { [ngày]: { viec: [chỉ số], hiep: ['bài,hiệp'] } } }
   Java đọc cùng cấu trúc này để nhắc giờ: hengio/LichNhac.java. */
export const LOAI_LICH = {
  gym: { ten: 'Tập luyện', hinh: 'dumbbell', mau: '#ff8b78' },
  meal: { ten: 'Ăn uống', hinh: 'utensils', mau: '#f3b04d' },
  work: { ten: 'Công việc', hinh: 'briefcase', mau: '#79b8ff' },
  study: { ten: 'Học tập', hinh: 'book-open', mau: '#b9a3ff' },
  me: { ten: 'Cá nhân', hinh: 'heart', mau: '#62d3bb' },
}

const hai = (n) => String(n).padStart(2, '0')
export const maNgay = (d) => `${d.getFullYear()}-${hai(d.getMonth() + 1)}-${hai(d.getDate())}`
export const tuMa = (ma) => {
  const [y, m, d] = ma.split('-').map(Number)
  return new Date(y, m - 1, d)
}
export const congNgay = (ma, n) => {
  const d = tuMa(ma)
  d.setDate(d.getDate() + n)
  return maNgay(d)
}
export const gio = (phut) => `${hai(Math.floor(phut / 60))}:${hai(phut % 60)}`
export const phutHienTai = (d = new Date()) => d.getHours() * 60 + d.getMinutes()

export function coTrongNgay(l, ngay) {
  if (ngay < l.ngay || l.boQua?.includes(ngay)) return false
  if (ngay === l.ngay) return true
  if (l.lap === 'ngay') return true
  const thu = tuMa(ngay).getDay()
  if (l.lap === 'tuan') return thu === tuMa(l.ngay).getDay()
  return Array.isArray(l.lap) && l.lap.includes(thu)
}

export const lichTrongNgay = (ds, ngay) =>
  ds.filter((l) => coTrongNgay(l, ngay)).sort((a, b) => a.bd - b.bd || b.kt - a.kt)
