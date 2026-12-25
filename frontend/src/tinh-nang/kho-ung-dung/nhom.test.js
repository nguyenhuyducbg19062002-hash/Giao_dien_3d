import { expect, it } from 'vitest'
import { chiaNhom } from './nhom.js'

it('giữ thứ tự nhóm, bỏ nhóm trống, nhóm lạ vào Khác', () => {
  const ds = [
    { id: 'a', nhom: 'Hệ thống' },
    { id: 'b', nhom: 'Nhóm cũ' },
    { id: 'c', nhom: 'Làm việc' },
  ]
  expect(chiaNhom(ds).map((n) => [n.ten, n.ds.map((a) => a.id)])).toEqual([
    ['Làm việc', ['c']],
    ['Hệ thống', ['a']],
    ['Khác', ['b']],
  ])
})
