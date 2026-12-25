import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('@/api.js', () => ({ dongCuaSo: vi.fn() }))
const { boThoat } = await import('./thoat-cho.js')

let gio, thoat, bo
const re = (x, y) => bo.re({ screenX: x, screenY: y })

beforeEach(() => {
  gio = 0
  thoat = vi.fn()
  bo = boThoat(thoat, () => gio)
})

describe('rời màn hình chờ', () => {
  it('chuột trong 600 ms đầu bị bỏ qua, kể cả bấm', () => {
    re(0, 0)
    re(500, 500)
    bo.bam()
    expect(thoat).not.toHaveBeenCalled()
  })
  it('rung chuột tới 30 điểm thì chưa rời, quá 30 mới rời', () => {
    gio = 700
    re(100, 100)
    re(130, 100)
    re(100, 100)
    expect(thoat).not.toHaveBeenCalled()
    re(131, 100)
    expect(thoat).toHaveBeenCalledOnce()
  })
  it('phím bất kỳ rời ngay, phím đang giữ từ trước thì không', () => {
    bo.phim({ repeat: true })
    expect(thoat).not.toHaveBeenCalled()
    bo.phim({ repeat: false })
    bo.phim({ repeat: false })
    expect(thoat).toHaveBeenCalledOnce()
  })
})
