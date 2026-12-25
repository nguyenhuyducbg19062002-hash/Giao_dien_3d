import { describe, expect, it } from 'vitest'
import { MAC_DINH, tron } from './cau-hinh.js'

describe('trộn cấu hình đã lưu với mặc định', () => {
  it('bản cũ thiếu trường mới thì lấy mặc định, giữ trường đã chọn', () => {
    expect(tron('boCuc', { dock: 'trai' })).toEqual({ ...MAC_DINH.boCuc, dock: 'trai' })
  })
  it('chưa lưu lần nào thì trả bản sao, không sửa nhầm mặc định', () => {
    const d = tron('dock', undefined)
    d.push('x')
    expect(MAC_DINH.dock).toEqual(['theme', 'file'])
  })
  it('dữ liệu sai kiểu không làm hỏng danh sách', () => {
    expect(tron('lich', { a: 1 })).toEqual([])
  })
})
