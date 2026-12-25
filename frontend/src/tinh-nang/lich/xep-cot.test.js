import { expect, it } from 'vitest'
import { xepCot } from './xep-cot.js'

const xep = (...ds) =>
  xepCot(ds.map(([bd, kt], id) => ({ id, bd, kt }))).map((o) => [o.lich.id, o.cot, o.soCot])

it('không trùng thì mỗi lịch trọn chiều ngang', () => {
  expect(xep([60, 120], [120, 180])).toEqual([
    [0, 0, 1],
    [1, 0, 1],
  ])
})
it('hai lịch trùng giờ chia hai cột', () => {
  expect(xep([60, 180], [90, 150])).toEqual([
    [0, 0, 2],
    [1, 1, 2],
  ])
})
it('nối đuôi qua lịch dài: dùng lại cột trống, cùng số cột', () => {
  expect(xep([60, 300], [60, 120], [130, 200], [300, 360])).toEqual([
    [0, 0, 2],
    [1, 1, 2],
    [2, 1, 2],
    [3, 0, 1],
  ])
})
it('hai lịch 15 phút liền nhau không đè chữ lên nhau', () => {
  expect(xep([60, 75], [75, 90]).map((o) => o[2])).toEqual([2, 2])
})
