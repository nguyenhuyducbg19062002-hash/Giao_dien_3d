import { describe, expect, it } from 'vitest'
import { oKeTiep } from './chon-phim.js'

/* 0 1 2
   3 4   */
const LUOI = [
  { x: 0, y: 0 },
  { x: 100, y: 0 },
  { x: 200, y: 0 },
  { x: 0, y: 100 },
  { x: 100, y: 100 },
]

describe('mũi tên trong kho ứng dụng', () => {
  it('chưa chọn gì thì vào ô đầu', () => expect(oKeTiep(LUOI, -1, 'ArrowDown')).toBe(0))
  it('không có ô nào thì không chọn', () => expect(oKeTiep([], 0, 'ArrowDown')).toBe(-1))
  it('xuống và lên giữ cột', () => {
    expect(oKeTiep(LUOI, 1, 'ArrowDown')).toBe(4)
    expect(oKeTiep(LUOI, 4, 'ArrowUp')).toBe(1)
  })
  it('hàng dưới thiếu cột thì lấy ô gần nhất', () => expect(oKeTiep(LUOI, 2, 'ArrowDown')).toBe(4))
  it('ở mép thì đứng yên', () => {
    expect(oKeTiep(LUOI, 4, 'ArrowRight')).toBe(4)
    expect(oKeTiep(LUOI, 0, 'ArrowLeft')).toBe(0)
    expect(oKeTiep(LUOI, 3, 'ArrowDown')).toBe(3)
  })
  it('danh sách ngắn lại thì về ô đầu', () => expect(oKeTiep(LUOI, 40, 'ArrowDown')).toBe(0))
})
