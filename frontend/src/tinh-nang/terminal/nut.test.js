import { expect, it } from 'vitest'
import { doiCho, donNut } from './nut.js'

it('đổi chỗ nút, ra ngoài hai đầu thì thôi', () => {
  expect(doiCho([1, 2, 3], 0, 1)).toEqual([2, 1, 3])
  expect(doiCho([1, 2, 3], 0, -1)).toEqual([1, 2, 3])
  expect(doiCho([1, 2, 3], 2, 1)).toEqual([1, 2, 3])
})

it('lưu nút: bỏ dòng chưa có lệnh, thiếu tên thì dùng lệnh', () => {
  const vao = [
    { ten: ' A ', lenh: ' ls ' },
    { ten: 'B', lenh: ' ' },
    { ten: '', lenh: 'git status' },
  ]
  expect(donNut(vao)).toEqual([
    { ten: 'A', lenh: 'ls' },
    { ten: 'git status', lenh: 'git status' },
  ])
})
