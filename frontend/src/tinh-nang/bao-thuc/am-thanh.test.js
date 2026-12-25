import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { dungTieng, reo, toChuong, toNhac } from './am-thanh.js'

let hoi
let nhac
const nut = () => ({
  gain: { setValueAtTime() {}, exponentialRampToValueAtTime() {} },
  frequency: {},
  connect: (x) => x,
  disconnect() {},
  start: () => hoi++,
  stop() {},
})

beforeEach(() => {
  vi.useFakeTimers()
  hoi = 0
  vi.stubGlobal(
    'AudioContext',
    class {
      currentTime = 0
      resume() {}
      createGain = nut
      createOscillator = nut
    },
  )
  vi.stubGlobal(
    'Audio',
    class {
      constructor() {
        nhac = this
      }
      play = () => nhac.ketQua
      pause = vi.fn()
      removeAttribute() {}
      load() {}
      ketQua = globalThis.ketQuaPhat()
    },
  )
})
afterEach(() => {
  dungTieng()
  vi.useRealTimers()
  vi.unstubAllGlobals()
})

describe('tiếng báo thức', () => {
  it('to dần rồi giữ ở mức cao nhất', () => {
    expect(toChuong(0)).toBeCloseTo(0.08)
    expect(toChuong(100)).toBe(0.4)
    expect(toNhac(5)).toBeCloseTo(0.32)
    expect(toNhac(100)).toBe(1)
  })
  it('nhạc hỏng hoặc treo thì dùng chuông có sẵn', async () => {
    vi.stubGlobal('ketQuaPhat', () => Promise.reject(new Error('hỏng')))
    await reo('n-1')
    expect(hoi).toBe(3)
    dungTieng()
    vi.stubGlobal('ketQuaPhat', () => new Promise(() => {}))
    const cho = reo('n-1')
    await vi.advanceTimersByTimeAsync(3000)
    await cho
    expect(hoi).toBe(6)
  })
  it('nhạc hỏng giữa chừng cũng chuyển sang chuông', async () => {
    vi.stubGlobal('ketQuaPhat', () => Promise.resolve())
    await reo('n-1')
    expect(hoi).toBe(0)
    nhac.onerror()
    expect(hoi).toBe(3)
  })
  it('tắt trong lúc nhạc đang mở thì im hẳn', async () => {
    let phat
    vi.stubGlobal('ketQuaPhat', () => new Promise((r) => (phat = r)))
    const cho = reo('n-1')
    dungTieng()
    phat()
    await cho
    await vi.advanceTimersByTimeAsync(9000)
    expect(hoi).toBe(0)
    expect(nhac.pause).toHaveBeenCalled()
  })
})
