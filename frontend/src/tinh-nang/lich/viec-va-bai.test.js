import { describe, expect, it } from 'vitest'
import * as v from './viec-va-bai.js'

const N = '2026-12-25'
const M = '2026-12-26'
const l = {
  loai: 'gym',
  viec: ['a', 'b', 'c'],
  baiTap: [
    { ten: 'Squat', nghi: 60, hiep: ['10 lần', '8 lần', '6 lần'] },
    { ten: 'Plank', nghi: 30, hiep: ['45 giây'] },
  ],
  xong: { [N]: { viec: [0, 2], hiep: ['0,0', '0,2', '1,0'] }, [M]: { viec: [1] } },
}

describe('đánh dấu theo từng ngày', () => {
  it('ngày này không ảnh hưởng ngày kia', () => {
    const m = v.batHiep(v.batViec(l, M, 0), M, 1, 0)
    expect(m.xong[M]).toEqual({ viec: [1, 0], hiep: ['1,0'] })
    expect(m.xong[N]).toEqual(l.xong[N])
    expect(v.batViec(l, N, 2).xong[N].viec).toEqual([0])
  })
  it('đếm hiệp, bỏ qua dấu của hiệp không còn', () => {
    expect(v.demHiep(l, N)).toEqual({ xong: 3, tong: 4, phan: 0.75 })
    expect(v.demHiep({ ...l, xong: { [N]: { hiep: ['9,9'] } } }, N).xong).toBe(0)
  })
})

describe('xóa mục thì dấu của mục khác vẫn đúng chỗ ở mọi ngày', () => {
  it('việc', () => {
    const m = v.xoaViec(l, 0)
    expect(m.viec).toEqual(['b', 'c'])
    expect([m.xong[N].viec, m.xong[M].viec]).toEqual([[1], [0]])
  })
  it('hiệp', () => {
    expect(v.xoaHiep(l, 0, 0).xong[N].hiep).toEqual(['0,1', '1,0'])
  })
  it('bài, và hiệp cuối cùng của bài', () => {
    expect(v.xoaBai(l, 0).xong[N].hiep).toEqual(['0,0'])
    expect(v.xoaHiep(l, 1, 0).baiTap).toHaveLength(1)
  })
})

it('đọc và ghi hiệp không làm mất số', () => {
  for (const c of ['10 × 14 kg', '10 lần', '45 giây', '5 phút', '12 × 7,5 kg', '30 giây × 5 kg'])
    expect(v.ghepHiep(v.tachHiep(c))).toBe(c)
  expect(v.tachHiep('tới khi mỏi')).toBeNull()
})
it('thêm hiệp chép hiệp cuối', () => {
  expect(v.themHiep(l, 0).baiTap[0].hiep.at(-1)).toBe('6 lần')
})
