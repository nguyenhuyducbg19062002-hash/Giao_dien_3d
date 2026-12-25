import { expect, it } from 'vitest'
import { congThang, oThang, tenNgay, tenThang, tenTuan, tuanCua } from './lich-thang.js'

it('tuần bắt đầu thứ Hai, Chủ Nhật thuộc tuần trước đó', () => {
  expect(tuanCua('2026-12-27')[0]).toBe('2026-12-21')
  expect(tuanCua('2026-12-28')).toHaveLength(7)
  expect(tuanCua('2026-12-28')[6]).toBe('2027-01-03')
})
it('ô tháng: tháng 12/2026 bắt đầu thứ Ba, tháng 2 năm nhuận 29 ngày', () => {
  expect(oThang('2026-12').trong).toBe(1)
  expect(oThang('2026-12').ngay.at(-1)).toBe('2026-12-31')
  expect(oThang('2028-02').ngay).toHaveLength(29)
})
it('tháng trước, tháng sau qua năm', () => {
  expect(congThang('2026-12', 1)).toBe('2027-01')
  expect(congThang('2027-01', -1)).toBe('2026-12')
})
it('tên chỉ ghi năm khi khác năm nay', () => {
  expect(tenNgay('2026-12-25', 2026)).toBe('Thứ Sáu, 25 tháng 12')
  expect(tenNgay('2027-01-01', 2026)).toBe('Thứ Sáu, 1 tháng 1, 2027')
  expect(tenTuan('2026-12-25', 2026)).toBe('Tuần 21 đến 27 tháng 12')
  expect(tenTuan('2026-12-30', 2026)).toBe('Tuần 28 tháng 12 đến 3 tháng 1, 2027')
  expect(tenThang('2027-03', 2026)).toBe('Tháng 3, 2027')
})
