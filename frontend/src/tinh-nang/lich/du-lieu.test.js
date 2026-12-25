import { describe, expect, it } from 'vitest'
import { congNgay, coTrongNgay, lichTrongNgay } from './du-lieu.js'

/* 2026-12-25 là thứ Sáu */
const l = (them) => ({ id: '1', ngay: '2026-12-25', bd: 60, kt: 120, lap: 'khong', ...them })

describe('lịch có trong ngày nào', () => {
  it('một lần chỉ ở đúng ngày', () => {
    expect(coTrongNgay(l(), '2026-12-25')).toBe(true)
    expect(coTrongNgay(l(), '2027-01-01')).toBe(false)
  })
  it('hằng tuần đúng thứ, không tính ngày trước khi tạo', () => {
    expect(coTrongNgay(l({ lap: 'tuan' }), '2027-01-01')).toBe(true)
    expect(coTrongNgay(l({ lap: 'tuan' }), '2026-12-18')).toBe(false)
  })
  it('lặp theo các thứ và bỏ một ngày lẻ', () => {
    const x = l({ lap: [1, 5], boQua: ['2026-12-28'] })
    expect(coTrongNgay(x, '2026-12-28')).toBe(false)
    expect(coTrongNgay(x, '2027-01-04')).toBe(true)
    expect(coTrongNgay(x, '2027-01-05')).toBe(false)
  })
  it('xếp theo giờ, qua năm mới', () => {
    expect(congNgay('2026-12-31', 1)).toBe('2027-01-01')
    expect(lichTrongNgay([l({ id: 'b', bd: 90 }), l({ id: 'a' })], '2026-12-25').map((x) => x.id)).toEqual([
      'a',
      'b',
    ])
  })
})
