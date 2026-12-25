import { expect, test } from 'vitest'
import { dangGiu, doiGiu, dungLuong, khongCan } from './chay-ngam.js'

const zalo = { id: 'zalo', mb: 2028, heThong: false, canhBao: 'Tắt thì không nhận tin' }
const xbox = { id: 'xbox', mb: 139, heThong: false, canhBao: null }
const windows = { id: 'windows', mb: 400, heThong: true, canhBao: null }

test('thứ có cảnh báo mặc định được giữ, bỏ giữ thì nhớ', () => {
  expect(dangGiu(zalo, [])).toBe(true)
  const bo = doiGiu(zalo, [])
  expect(dangGiu(zalo, bo)).toBe(false)
  expect(dangGiu(zalo, doiGiu(zalo, bo))).toBe(true)
})

test('thứ thường bật tắt giữ không để lại rác trong cấu hình', () => {
  const giu = doiGiu(xbox, ['khac'])
  expect(giu).toEqual(['khac', 'xbox'])
  expect(doiGiu(xbox, giu)).toEqual(['khac'])
})

test('nút dọn không bao giờ gồm hệ thống hay thứ đang giữ', () => {
  expect(khongCan([zalo, xbox, windows], [])).toEqual([xbox])
  expect(khongCan([zalo, xbox, windows], ['xbox', '-zalo'])).toEqual([zalo])
})

test('dung lượng viết kiểu Việt', () => {
  expect([0, 300, 1024, 2028].map(dungLuong)).toEqual(['dưới 1 MB', '300 MB', '1,0 GB', '2,0 GB'])
})
