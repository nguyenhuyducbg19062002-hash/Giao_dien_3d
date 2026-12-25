import { gio, lichTrongNgay, maNgay, phutHienTai } from '@/tinh-nang/lich/du-lieu.js'

/** Một câu về lịch đang hoặc sắp diễn ra hôm nay. */
export function cauLichKeTiep(lich, luc) {
  const homNay = lichTrongNgay(lich, maNgay(luc))
  if (!homNay.length) return 'Hôm nay chưa có lịch'
  const phut = phutHienTai(luc)
  const toi = homNay.find((l) => l.kt > phut)
  if (!toi) return 'Hôm nay đã xong hết lịch'
  return toi.bd > phut ? `${toi.ten} lúc ${gio(toi.bd)}` : `${toi.ten} đang diễn ra`
}
