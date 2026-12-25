import { describe, expect, it } from 'vitest'
import { buocCuon, cotTai, daDiChuyen, datDai, doDai, khoangKhiBam, phutTai, tinhKhoang } from './keo-gio.js'

const lich = { bd: 600, kt: 690 }

describe('kéo chỗ trống', () => {
  it('kéo xuôi lấy đúng khoảng', () => {
    expect(tinhKhoang('moi', { phut0: 541, phut: 634 })).toEqual({ bd: 540, kt: 630 })
  })
  it('kéo ngược vẫn giữ ô bắt đầu', () => {
    expect(tinhKhoang('moi', { phut0: 634, phut: 541 })).toEqual({ bd: 540, kt: 645 })
  })
  it('ngắn nhất 15 phút, không ra khỏi ngày', () => {
    expect(tinhKhoang('moi', { phut0: 540, phut: 542 })).toEqual({ bd: 540, kt: 555 })
    expect(tinhKhoang('moi', { phut0: 1439, phut: 1600 })).toEqual({ bd: 1425, kt: 1440 })
    expect(tinhKhoang('moi', { phut0: 20, phut: -90 })).toEqual({ bd: 0, kt: 30 })
  })
})

describe('kéo mép', () => {
  it('mép trên đổi giờ bắt đầu, không vượt qua giờ kết thúc', () => {
    expect(tinhKhoang('dau', { phut0: 602, phut: 572, ...lich })).toEqual({ bd: 570, kt: 690 })
    expect(tinhKhoang('dau', { phut0: 602, phut: 900, ...lich })).toEqual({ bd: 675, kt: 690 })
  })
  it('mép dưới đổi giờ kết thúc, tối đa 24:00', () => {
    expect(tinhKhoang('cuoi', { phut0: 688, phut: 733, ...lich })).toEqual({ bd: 600, kt: 735 })
    expect(tinhKhoang('cuoi', { phut0: 688, phut: 100, ...lich })).toEqual({ bd: 600, kt: 615 })
    expect(tinhKhoang('cuoi', { phut0: 688, phut: 2000, ...lich }).kt).toBe(1440)
  })
})

describe('kéo thân', () => {
  it('giữ độ dài, bước 15 phút', () => {
    expect(tinhKhoang('doi', { phut0: 640, phut: 663, ...lich })).toEqual({ bd: 630, kt: 720 })
  })
  it('chạm đầu và cuối ngày thì dừng', () => {
    expect(tinhKhoang('doi', { phut0: 640, phut: -500, ...lich })).toEqual({ bd: 0, kt: 90 })
    expect(tinhKhoang('doi', { phut0: 640, phut: 3000, ...lich })).toEqual({ bd: 1350, kt: 1440 })
  })
})

it('bấm một cái ra 60 phút, kể cả cuối ngày', () => {
  expect(khoangKhiBam(557)).toEqual({ bd: 540, kt: 600 })
  expect(khoangKhiBam(1435)).toEqual({ bd: 1380, kt: 1440 })
})
it('thả việc 45 phút sát cuối ngày không tràn', () => {
  expect(datDai(1430, 45)).toEqual({ bd: 1395, kt: 1440 })
})
it('run tay vài điểm ảnh vẫn là bấm', () => {
  expect(daDiChuyen(3, 3)).toBe(false)
  expect(daDiChuyen(0, 5)).toBe(true)
})
it('điểm ảnh ra phút, độ dài ra chữ', () => {
  expect(phutTai(176, 100)).toBe(60)
  expect([doDai(45), doDai(120), doDai(135)]).toEqual(['45 phút', '2 giờ', '2 giờ 15 phút'])
})
it('cuộn khi sát mép', () => {
  expect([buocCuon(110, 100, 500), buocCuon(300, 100, 500), buocCuon(490, 100, 500)]).toEqual([-12, 0, 12])
})
it('cột theo x, ra ngoài thì lấy cột gần nhất', () => {
  const cot = [
    { trai: 50, phai: 100 },
    { trai: 107, phai: 157 },
  ]
  expect([cotTai(60, cot), cotTai(0, cot), cotTai(105, cot), cotTai(900, cot)]).toEqual([0, 0, 1, 1])
})
