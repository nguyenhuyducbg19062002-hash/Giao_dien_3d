import { expect, it } from 'vitest'
import { coVua } from './co-dock.js'

const daiThanh = ({ co, khe }, soO, soVach) => 48 + co * (soO + 0.62) + soVach * 1.5 + khe * (soO + soVach)

it('ít biểu tượng thì giữ cỡ đã chọn', () => {
  expect(coVua({ muon: 52, dai: 1920, soO: 6, soVach: 2 })).toEqual({ co: 52, khe: 10 })
})

it('nhiều biểu tượng thì thu nhỏ cho vừa, cả ngang lẫn dọc', () => {
  for (const [dai, soO] of [
    [1920, 40],
    [1920, 60],
    [1046, 20],
    [1046, 36],
  ]) {
    const c = coVua({ muon: 52, dai, soO, soVach: 2 })
    expect(c.co).toBeLessThan(52)
    expect(daiThanh(c, soO, 2)).toBeLessThanOrEqual(dai)
  }
})

it('không to hơn cỡ đã chọn', () => {
  expect(coVua({ muon: 38, dai: 1920, soO: 45, soVach: 2 }).co).toBeLessThanOrEqual(38)
})
