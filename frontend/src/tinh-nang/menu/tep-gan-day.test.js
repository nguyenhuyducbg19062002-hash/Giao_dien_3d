import { expect, it } from 'vitest'
import { hinhTep, ngayChu } from './tep-gan-day.js'

const NAY = new Date(2026, 11, 26, 0, 30)

it('ngày sửa đọc theo ngày trên lịch, không theo 24 giờ', () => {
  expect(ngayChu(new Date(2026, 11, 26, 0, 5).getTime(), NAY)).toBe('Hôm nay')
  expect(ngayChu(new Date(2026, 11, 25, 23, 50).getTime(), NAY)).toBe('Hôm qua')
  expect(ngayChu(new Date(2026, 11, 1).toISOString(), NAY)).toBe('1/12')
  expect(ngayChu(new Date(2025, 0, 2).getTime(), NAY)).toBe('2/1/2025')
  expect(ngayChu(undefined, NAY)).toBe('')
})

it('hình theo đuôi tệp', () => {
  expect(hinhTep('Ảnh.PNG')).toBe('image')
  expect(hinhTep('ghi chu.txt')).toBe('file-text')
  expect(hinhTep('README')).toBe('file')
  expect(hinhTep('txt')).toBe('file')
})
