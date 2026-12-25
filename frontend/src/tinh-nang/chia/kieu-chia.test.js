import { describe, expect, it } from 'vitest'
import { KIEU, datO, dienO, taoBo, thanhLenh } from './kieu-chia.js'

const cua = (tay, ungDung, them = {}) => ({
  tay,
  ungDung,
  ten: 'Cửa ' + tay,
  dangDung: false,
  thuNho: false,
  ...them,
})
const CHROME = { ungDung: 'w:Chrome', ten: 'Chrome' }
const ZALO = { ungDung: 'w:Zalo', ten: 'Zalo' }

describe('kiểu chia', () => {
  it('mỗi kiểu phủ kín màn hình', () => {
    expect(KIEU).toHaveLength(6)
    for (const k of KIEU) expect(k.o.reduce((s, c) => s + c.w * c.h, 0)).toBeCloseTo(1)
  })
})

describe('điền ô', () => {
  it('cửa sổ đang dùng trước, thu nhỏ sau, thiếu thì trống', () => {
    const cs = [cua('1', 'w:A', { thuNho: true }), cua('2', 'w:B'), cua('3', 'w:C', { dangDung: true })]
    expect(dienO([], 4, cs).map((c) => c?.tay)).toEqual(['3', '2', '1', undefined])
  })
  it('ô cố ý để trống không bị điền lại', () => {
    expect(dienO([null], 2, [cua('1', 'w:A')]).map((c) => c?.tay)).toEqual([undefined, '1'])
  })
  it('không điền cửa sổ của ứng dụng đã chọn ở ô khác', () => {
    expect(dienO([CHROME], 2, [cua('1', 'w:Chrome')])).toEqual([CHROME, null])
  })
  it('hai cửa sổ không rõ ứng dụng là hai cửa sổ khác nhau', () => {
    expect(dienO([], 2, [cua('1', null), cua('2', null)]).map((c) => c.tay)).toEqual(['1', '2'])
  })
})

it('chọn mục đang ở ô khác thì đổi chỗ', () => {
  expect(datO([CHROME, ZALO, null], 1, CHROME)).toEqual([ZALO, CHROME, null])
  expect(datO([CHROME, ZALO], 0, null)).toEqual([null, ZALO])
})

it('lệnh xếp dùng tay của cửa sổ, bỏ ô trống', () => {
  expect(thanhLenh(KIEU[0], [cua('7', 'w:A'), null])).toEqual([{ tay: '7', x: 0, y: 0, w: 0.5, h: 1 }])
})

describe('lưu bộ', () => {
  it('chỉ giữ mã ứng dụng và chỗ', () => {
    const { bo } = taoBo(' Làm việc ', KIEU[0], [cua('7', 'w:A'), ZALO])
    expect(bo.ten).toBe('Làm việc')
    expect(bo.o).toEqual([
      { ungDung: 'w:A', x: 0, y: 0, w: 0.5, h: 1 },
      { ungDung: 'w:Zalo', x: 0.5, y: 0, w: 0.5, h: 1 },
    ])
  })
  it('báo rõ khi chưa lưu được', () => {
    expect(taoBo('', KIEU[0], [ZALO, null]).loi).toMatch('đặt tên')
    expect(taoBo('A', KIEU[0], [null, null]).loi).toMatch('ít nhất một')
    expect(taoBo('A', KIEU[0], [cua('1', null), null]).loi).toMatch('Cửa 1')
    expect(taoBo('A', KIEU[0], [cua('1', 'w:A'), cua('2', 'w:A')]).loi).toMatch('khác nhau')
  })
})
