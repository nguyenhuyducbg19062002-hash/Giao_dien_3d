import { describe, expect, it } from 'vitest'
import { coTrongNgay } from './du-lieu.js'
import { boMotNgay, doiLap, doiTatCa, doiTatCaDuoc, lanToi, tachMotNgay } from './lap-lai.js'

/* 2026-12-21 là thứ Hai */
const l = (them) => ({
  id: 'a',
  ngay: '2026-12-21',
  bd: 600,
  kt: 660,
  lap: 'tuan',
  boQua: [],
  xong: {},
  ...them,
})

describe('chỉ ngày này', () => {
  it('bỏ ngày đó, tạo lịch lẻ mang theo phần đã đánh dấu', () => {
    const goc = l({ lap: 'ngay', xong: { '2026-12-23': { viec: [0], hiep: [] } } })
    const [cu, le] = tachMotNgay(goc, '2026-12-23', { ngay: '2026-12-24', bd: 540, kt: 600 }, 'b')
    expect(coTrongNgay(cu, '2026-12-23')).toBe(false)
    expect(cu.xong).toEqual({})
    expect(le).toMatchObject({ id: 'b', lap: 'khong', ngay: '2026-12-24', bd: 540, boQua: [] })
    expect(le.xong).toEqual({ '2026-12-24': { viec: [0], hiep: [] } })
    expect(goc.boQua).toEqual([])
  })
  it('xóa một ngày không đụng ngày khác', () => {
    const cu = boMotNgay(l(), '2026-12-28')
    expect([coTrongNgay(cu, '2026-12-28'), coTrongNgay(cu, '2027-01-04')]).toEqual([false, true])
  })
})

describe('dời tất cả', () => {
  it('hằng tuần sang thứ khác, kèm phần đã xong và ngày đã bỏ', () => {
    const goc = l({ boQua: ['2026-12-28'], xong: { '2026-12-21': { viec: [], hiep: ['0,0'] } } })
    const m = doiTatCa(goc, '2027-01-04', { ngay: '2027-01-06', bd: 540, kt: 600 })
    expect(m).toMatchObject({ ngay: '2026-12-23', bd: 540, boQua: ['2026-12-30'] })
    expect(Object.keys(m.xong)).toEqual(['2026-12-23'])
    expect(coTrongNgay(m, '2027-01-06')).toBe(true)
  })
  it('các thứ: chỉ đổi thứ đang kéo, không sót lịch ở thứ cũ', () => {
    const m = doiTatCa(l({ lap: [1, 3] }), '2026-12-21', { ngay: '2026-12-22', bd: 600, kt: 660 })
    expect(m.lap).toEqual([2, 3])
    expect(['2026-12-21', '2026-12-22', '2026-12-23'].map((n) => coTrongNgay(m, n))).toEqual([
      false,
      true,
      true,
    ])
  })
  it('kéo về trước ngày bắt đầu vẫn thấy lịch ở chỗ thả', () => {
    const goc = l({ ngay: '2026-12-24', lap: [4, 0] })
    const m = doiTatCa(goc, '2026-12-27', { ngay: '2026-12-22', bd: 600, kt: 660 })
    expect(coTrongNgay(m, '2026-12-22')).toBe(true)
  })
  it('hằng ngày chỉ đổi giờ; chỉ đổi ngày thì không có nghĩa', () => {
    const goc = l({ lap: 'ngay' })
    expect(doiTatCaDuoc(goc, '2026-12-21', { ngay: '2026-12-22', bd: 600, kt: 660 })).toBe(false)
    expect(doiTatCa(goc, '2026-12-21', { ngay: '2026-12-22', bd: 0, kt: 60 })).toMatchObject({
      ngay: '2026-12-21',
      bd: 0,
    })
  })
})

describe('đổi kiểu lặp', () => {
  it('ngày bắt đầu luôn khớp kiểu lặp', () => {
    const m = doiLap(l(), [3, 5], '2026-12-21')
    expect(m.ngay).toBe('2026-12-23')
    expect(coTrongNgay(m, '2026-12-21')).toBe(false)
  })
  it('hằng ngày sang hằng tuần: giữ thứ đang xem', () => {
    expect(doiLap(l({ lap: 'ngay' }), 'tuan', '2026-12-31').ngay).toBe('2026-12-24')
  })
  it('thôi lặp: giữ lại lần đang xem', () => {
    expect(doiLap(l({ boQua: ['2026-12-28'] }), 'khong', '2027-01-04')).toMatchObject({
      ngay: '2027-01-04',
      boQua: [],
    })
  })
})

it('lần tới bỏ qua ngày đã xóa', () => {
  expect(lanToi(l({ boQua: ['2026-12-28'] }), '2026-12-22')).toBe('2027-01-04')
  expect(lanToi(l({ lap: 'khong' }), '2026-12-22')).toBeNull()
})
