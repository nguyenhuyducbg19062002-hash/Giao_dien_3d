import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { effectScope } from 'vue'

vi.mock('@/api.js', () => ({ gui: vi.fn(), luu: vi.fn(), doc: vi.fn(), nghe: vi.fn() }))
const { cauHinh, MAC_DINH } = await import('@/chung/cau-hinh.js')
const { tuDoiGiaoDien } = await import('./tu-doi.js')

const GIO = 3_600_000
let vung
const moApp = () => {
  vung?.stop()
  vung = effectScope()
  vung.run(tuDoiGiaoDien)
}

beforeEach(() => {
  vi.useFakeTimers({ now: new Date(2026, 11, 26, 8) })
  Object.assign(cauHinh, structuredClone(MAC_DINH))
})
afterEach(() => {
  vung?.stop()
  vi.useRealTimers()
})

describe('tự đổi giao diện', () => {
  it('chưa bật thì không bao giờ đổi', () => {
    moApp()
    vi.advanceTimersByTime(100 * GIO)
    expect(cauHinh.giaoDien.nen).toBe('hoanghon')
  })
  it('tắt mở app giữa chừng không tính giờ lại từ đầu', () => {
    cauHinh.giaoDien.tuDoi = 3600
    moApp()
    vi.advanceTimersByTime(0.7 * GIO)
    moApp()
    expect(cauHinh.giaoDien.nen).toBe('hoanghon')
    vi.advanceTimersByTime(0.31 * GIO)
    expect(cauHinh.giaoDien.nen).not.toBe('hoanghon')
  })
  it('máy tắt nhiều ngày thì mở lại chỉ đổi một lần', () => {
    Object.assign(cauHinh.giaoDien, { tuDoi: 86400, lanDoi: Date.now() - 200 * GIO })
    moApp()
    const lan1 = cauHinh.giaoDien.nen
    expect(lan1).not.toBe('hoanghon')
    vi.advanceTimersByTime(20 * GIO)
    expect(cauHinh.giaoDien.nen).toBe(lan1)
  })
  it('đồng hồ máy bị chỉnh lùi không làm kẹt', () => {
    Object.assign(cauHinh.giaoDien, { tuDoi: 3600, lanDoi: Date.now() + 1000 * GIO })
    moApp()
    vi.advanceTimersByTime(1.1 * GIO)
    expect(cauHinh.giaoDien.nen).not.toBe('hoanghon')
  })
})
