import { expect, it } from 'vitest'
import { locUngDung } from './ung-dung.js'

const ds = ['Báo thức', 'Giao diện', 'Google Chrome', 'Đồng hồ', 'Chọn màu'].map((ten) => ({
  ten,
  nhom: 'Khác',
}))
const tim = (q) => locUngDung(ds, q).map((a) => a.ten)

it('gõ không dấu vẫn ra', () => {
  expect(tim('bao')).toEqual(['Báo thức'])
  expect(tim('dong')).toEqual(['Đồng hồ'])
})
it('tên bắt đầu đúng chữ đứng trước', () => {
  expect(tim('ch')[0]).toBe('Chọn màu')
  expect(tim('ch')).toContain('Google Chrome')
})
