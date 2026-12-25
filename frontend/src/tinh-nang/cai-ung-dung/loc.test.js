import { describe, expect, it } from 'vitest'
import { chuDung, chuKyChu, coChu, ghepViec, locDaCai, ngayChu, viecCua } from './loc.js'

const DS = [
  { id: 'a', ten: 'Đấu Trường Chân Lý', hang: 'Riot Games', kb: 100, ngay: '2026-12-20' },
  { id: 'b', ten: 'Zalo', hang: 'VNG Corp.', kb: null, ngay: '2026-11-24' },
  { id: 'c', ten: 'Chrome', hang: 'Google', kb: 900, ngay: null },
  { id: 'd', ten: 'HEIF Image Extension', hang: 'Microsoft', kb: 5, ngay: '2026-12-25', thanhPhan: true },
]
const id = (ds) => ds.map((a) => a.id).join('')

describe('danh sách đã cài', () => {
  it('tìm không dấu theo tên và hãng', () => {
    expect(id(locDaCai(DS, { chu: 'dau truong' }))).toBe('a')
    expect(id(locDaCai(DS, { chu: ' vng ' }))).toBe('b')
  })
  it('ẩn thành phần phụ, trừ khi bật hoặc tìm đúng nó', () => {
    expect(id(locDaCai(DS))).toBe('cab')
    expect(id(locDaCai(DS, { phu: true }))).toBe('cadb')
    expect(id(locDaCai(DS, { chu: 'heif' }))).toBe('d')
  })
  it('sắp theo dung lượng, ngày; chưa rõ thì xuống cuối', () => {
    expect(id(locDaCai(DS, { xep: 'kb' }))).toBe('cab')
    expect(id(locDaCai(DS, { xep: 'ngay' }))).toBe('abc')
  })
})

describe('chữ hiện ra', () => {
  it('dung lượng và ngày', () => {
    expect(coChu(860)).toBe('860 KB')
    expect(coChu(33279)).toBe('32 MB')
    expect(coChu(4 * 1048576 + 104858)).toBe('4,1 GB')
    expect(coChu(null)).toBe('')
    expect(ngayChu('2026-12-06')).toBe('06/12/2026')
    expect(ngayChu(null)).toBe('')
  })
  it('chữ ký', () => {
    expect(chuKyChu({ trangThai: 'hop-le', hang: 'Google LLC' })).toBe('Có chữ ký của Google LLC')
    expect(chuKyChu({ trangThai: 'sai', hang: '' })).toBe('Chữ ký không đáng tin')
  })
})

describe('việc', () => {
  it('tin mới thay đúng việc cũ', () => {
    let ds = ghepViec([], { viec: 'v1', id: 'a', trangThai: 'cho' })
    ds = ghepViec(ds, { viec: 'v2', id: 'b', trangThai: 'cho' })
    ds = ghepViec(ds, { viec: 'v1', id: 'a', trangThai: 'xong' })
    expect(ds.map((v) => v.viec + v.trangThai)).toEqual(['v1xong', 'v2cho'])
    expect(viecCua(ds, 'a')).toBeUndefined()
    expect(viecCua(ds, 'b').viec).toBe('v2')
  })
  it('trình gỡ ngoài thì chỉ thôi chờ', () => {
    expect(chuDung({ trangThai: 'dang-chay', loai: 'go' })).toBe('Thôi chờ')
    expect(chuDung({ trangThai: 'dang-chay', loai: 'cai' })).toBe('Dừng')
    expect(chuDung({ trangThai: 'cho', loai: 'go' })).toBe('Bỏ')
  })
})
