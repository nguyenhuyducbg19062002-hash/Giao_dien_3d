/* Bộ màu của giao diện tải lên, lấy từ ảnh thu còn 24 × 24 điểm. */
export const CO_MAU = 24
const MAC_DINH = [106, 87, 196]
const TUONG_PHAN_CHU = 4.5
const TUONG_PHAN_HINH = 3

export const doSang = ([r, g, b]) => r * 0.3 + g * 0.59 + b * 0.11

/** Độ tương phản với chữ trắng theo WCAG. */
export function tuongPhanTrang(mau) {
  const [r, g, b] = mau.map((v) => {
    const s = v / 255
    return s <= 0.03928 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4
  })
  return 1.05 / (0.2126 * r + 0.7152 * g + 0.0722 * b + 0.05)
}

const maHex = (mau) =>
  '#' +
  mau
    .map((v) =>
      Math.round(Math.max(0, Math.min(255, v)))
        .toString(16)
        .padStart(2, '0'),
    )
    .join('')

function sangHsl([r, g, b]) {
  const [x, y, z] = [r / 255, g / 255, b / 255]
  const lon = Math.max(x, y, z)
  const d = lon - Math.min(x, y, z)
  const l = lon - d / 2
  if (!d) return [0, 0, l]
  const h = lon === x ? ((y - z) / d + 6) % 6 : lon === y ? (z - x) / d + 2 : (x - y) / d + 4
  return [h * 60, d / (1 - Math.abs(2 * l - 1)), l]
}

function tuHsl(h, s, l) {
  const a = s * Math.min(l, 1 - l)
  return [0, 8, 4].map((n) => {
    const k = (n + ((h + 360) % 360) / 30) % 12
    return 255 * (l - a * Math.max(-1, Math.min(k - 3, 9 - k, 1)))
  })
}

function toiToi(mau, muc) {
  let m = mau
  while (tuongPhanTrang(m) < muc) m = m.map((v) => v * 0.94)
  return m
}

/** diem: dữ liệu RGBA của ảnh CO_MAU × CO_MAU. Chữ tối khi góc trên phải (chỗ đồng hồ) sáng. */
export function mauTuDiem(diem) {
  let noi = MAC_DINH
  let nhat = 14
  let sang = 0
  let dem = 0
  for (let i = 0; i < diem.length; i += 4) {
    const p = [diem[i], diem[i + 1], diem[i + 2]]
    const lon = Math.max(...p)
    const diemSo = (lon - Math.min(...p)) * (lon > 70 ? 1 : 0.3)
    const o = i / 4
    if (o % CO_MAU > 17 && o < CO_MAU * 10) {
      sang += doSang(p)
      dem++
    }
    if (diemSo > nhat) [nhat, noi] = [diemSo, p]
  }
  const nhan = toiToi(noi, TUONG_PHAN_CHU)
  const [h, s, l] = sangHsl(nhan)
  return {
    nhan: maHex(nhan),
    mau: [-48, -24, 0, 24, 48].map((lech) => maHex(toiToi(tuHsl(h + lech, s, l), TUONG_PHAN_HINH))),
    chuToi: sang / dem > 150,
    terminal: [maHex(tuHsl(h, Math.min(s, 0.42), 0.14)), maHex(tuHsl(h, Math.min(1, s * 1.1), 0.8))],
  }
}
