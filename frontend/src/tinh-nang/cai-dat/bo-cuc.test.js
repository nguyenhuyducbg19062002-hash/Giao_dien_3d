import { describe, expect, it } from 'vitest'
import { KIEU_SAN, dangDung, doiBoCuc } from './bo-cuc.js'

const CU = { dock: 'duoi', wid: 'phai', icon: 'trai', co: 52, anTren: false, anDock: false }

describe('giờ và biểu tượng không cùng một bên', () => {
  it('dời giờ sang trái thì biểu tượng sang phải', () =>
    expect(doiBoCuc(CU, { wid: 'trai' })).toEqual({ wid: 'trai', icon: 'phai' }))
  it('dời biểu tượng sang phải thì giờ sang trái', () =>
    expect(doiBoCuc(CU, { icon: 'phai' })).toEqual({ icon: 'phai', wid: 'trai' }))
  it('không đụng nhau thì chỉ đổi thứ vừa chọn', () => {
    expect(doiBoCuc(CU, { icon: 'an' })).toEqual({ icon: 'an' })
    expect(doiBoCuc(CU, { wid: 'giua' })).toEqual({ wid: 'giua' })
  })
  it('kiểu có sẵn đều hợp lệ và nhận ra được', () => {
    for (const k of KIEU_SAN) {
      expect(doiBoCuc(CU, k.bo)).toEqual(k.bo)
      expect(dangDung(k, { ...CU, ...k.bo, co: 60 })).toBe(true)
    }
  })
})
