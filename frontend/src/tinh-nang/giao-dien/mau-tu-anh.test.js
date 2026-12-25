import { describe, expect, it } from 'vitest'
import { CO_MAU, mauTuDiem, tuongPhanTrang } from './mau-tu-anh.js'

const anh = (mauO) =>
  Array.from({ length: CO_MAU * CO_MAU }, (_, i) => [...mauO(i % CO_MAU, Math.floor(i / CO_MAU)), 255]).flat()
const rgb = (hex) => [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16))

describe('màu lấy từ ảnh', () => {
  it('lấy màu nổi nhất làm màu nhấn', () => {
    const { nhan } = mauTuDiem(anh((x) => (x === 3 ? [230, 40, 40] : [120, 118, 116])))
    const [r, g, b] = rgb(nhan)
    expect(r).toBeGreaterThan(g * 3)
    expect(r).toBeGreaterThan(b * 3)
  })
  it.each([
    ['vàng chói', [255, 240, 0]],
    ['trắng', [255, 255, 255]],
    ['đen', [0, 0, 0]],
    ['xanh lơ', [0, 255, 255]],
  ])('nền %s thì chữ trắng trên màu nhấn và biểu tượng vẫn đọc được', (_, mau) => {
    const kq = mauTuDiem(anh(() => mau))
    expect(tuongPhanTrang(rgb(kq.nhan))).toBeGreaterThanOrEqual(4.4)
    for (const m of kq.mau) expect(tuongPhanTrang(rgb(m))).toBeGreaterThanOrEqual(2.95)
    for (const m of [kq.nhan, ...kq.mau, ...kq.terminal]) expect(m).toMatch(/^#[0-9a-f]{6}$/)
  })
  it('chữ tối chỉ khi góc trên phải sáng', () => {
    expect(mauTuDiem(anh((x, y) => (x > 17 && y < 10 ? [250, 250, 250] : [0, 0, 0]))).chuToi).toBe(true)
    expect(mauTuDiem(anh((x, y) => (x > 17 && y < 10 ? [0, 0, 0] : [250, 250, 250]))).chuToi).toBe(false)
  })
})
