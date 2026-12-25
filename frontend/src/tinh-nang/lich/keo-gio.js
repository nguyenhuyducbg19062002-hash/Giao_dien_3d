/* Tính giờ khi kéo trên lưới. Không đụng DOM: vào là phút và điểm ảnh, ra là khoảng giờ. */
export const BUOC = 15
export const CA_NGAY = 1440
export const CAO_GIO = 76
const NGUONG_KEO = 5
const VUNG_CUON = 36
const BUOC_CUON = 12
const BAM_DAI = 60

export const CAC_MOC = Array.from({ length: CA_NGAY / BUOC + 1 }, (_, i) => i * BUOC)

const kep = (n, thap, cao) => Math.max(thap, Math.min(cao, n))
export const tronBuoc = (phut) => kep(Math.round(phut / BUOC) * BUOC, 0, CA_NGAY)
export const phutTai = (y, dinhCot) => ((y - dinhCot) / CAO_GIO) * 60
export const daDiChuyen = (dx, dy) => Math.hypot(dx, dy) >= NGUONG_KEO

/** kieu: 'moi' (chỗ trống), 'dau', 'cuoi' (hai mép), 'doi' (thân). phut0: chỗ bắt đầu bấm. bd, kt: giờ cũ của lịch. */
export function tinhKhoang(kieu, { phut0, phut, bd, kt }) {
  const lech = phut - phut0
  if (kieu === 'dau') return { bd: Math.min(tronBuoc(bd + lech), kt - BUOC), kt }
  if (kieu === 'cuoi') return { bd, kt: Math.max(tronBuoc(kt + lech), bd + BUOC) }
  if (kieu === 'doi') return datDai(bd + lech, kt - bd)
  const neo = kep(Math.floor(phut0 / BUOC) * BUOC, 0, CA_NGAY - BUOC)
  const dich = tronBuoc(phut)
  return dich > neo ? { bd: neo, kt: dich } : { bd: dich, kt: neo + BUOC }
}

/** Đặt một khoảng dài sẵn vào giờ gần chỗ thả, không tràn khỏi ngày. */
export function datDai(phut, dai) {
  const bd = kep(tronBuoc(phut), 0, CA_NGAY - dai)
  return { bd, kt: bd + dai }
}

/** Bấm một cái: 60 phút từ nửa giờ gần nhất phía trên. */
export const khoangKhiBam = (phut) => datDai(Math.floor(phut / 30) * 30, BAM_DAI)

export function doDai(phut) {
  const g = Math.floor(phut / 60)
  const p = phut % 60
  return [g && g + ' giờ', p && p + ' phút'].filter(Boolean).join(' ')
}

/** Điểm ảnh cần cuộn mỗi nhịp khi con trỏ sát mép trên hoặc dưới. */
export function buocCuon(y, tren, duoi) {
  if (y < tren + VUNG_CUON) return -BUOC_CUON
  return y > duoi - VUNG_CUON ? BUOC_CUON : 0
}

/** Cột chứa x; ra ngoài thì cột gần nhất. cot: [{ trai, phai }]. */
export function cotTai(x, cot) {
  const xa = cot.map((c) => Math.max(c.trai - x, x - c.phai, 0))
  return xa.indexOf(Math.min(...xa))
}
