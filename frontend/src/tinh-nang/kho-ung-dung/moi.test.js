import { expect, it } from 'vitest'
import { xetMoi } from './moi.js'

const DAU = { biet: null, moi: new Set() }

it('danh sách đầu tiên không có gì mới, cài thêm mới có nhãn', () => {
  const a = xetMoi(DAU, ['w:A', 'w:B'])
  expect([...a.moi]).toEqual([])
  const b = xetMoi(a, ['w:A', 'w:B', 'w:C'])
  expect([...b.moi]).toEqual(['w:C'])
})

it('danh sách chưa tải xong (trống) không làm mọi ứng dụng thành mới', () => {
  const a = xetMoi(xetMoi(DAU, []), ['w:A'])
  expect([...a.moi]).toEqual([])
  expect([...xetMoi(xetMoi(a, []), ['w:A']).moi]).toEqual([])
})
