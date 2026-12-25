import { describe, expect, it } from 'vitest'
import { catBot, gonCuoi, noiChu } from './dau-ra.js'

const chuCua = (doan) => doan.map((d) => d.chu).join('')

describe('chữ lệnh in ra', () => {
  it('thanh tiến độ viết đè một dòng, kể cả khi bị cắt giữa chừng', () => {
    const d = []
    noiChu(d, 'tải\n10%\r')
    noiChu(d, '50%\r100%')
    noiChu(d, '\r')
    noiChu(d, '\nxong\r\n')
    expect(chuCua(d)).toBe('tải\n100%\nxong\n')
  })
  it('lỗi nằm khúc riêng, giữ thứ tự', () => {
    const d = []
    noiChu(d, '\r\n')
    noiChu(d, 'a\n')
    noiChu(d, 'b\n', true)
    noiChu(d, 'c\n')
    expect(d.map((x) => [x.loi, x.chu])).toEqual([
      [false, 'a\n'],
      [true, 'b\n'],
      [false, 'c\n'],
    ])
  })
  it('in nhiều thì tách khúc ở đầu dòng', () => {
    const d = []
    for (let i = 0; i < 900; i++) noiChu(d, 'mười ký tự\n')
    expect(d.length).toBeGreaterThan(1)
    expect(d.every((x) => x.chu.endsWith('\n'))).toBe(true)
  })
  it('gọn dòng trống ở cuối', () => {
    const d = []
    noiChu(d, 'a\n\n\n')
    noiChu(d, '\n', true)
    gonCuoi(d)
    expect(d.map((x) => x.chu)).toEqual(['a'])
  })
  it('quá nhiều chữ thì bỏ phần cũ nhất', () => {
    const muc = (...c) => ({ doan: c.map((chu) => ({ loi: false, chu })) })
    const ds = [muc('aaaa'), muc(), muc('bbbb', 'cccc')]
    catBot(ds, 5)
    expect(ds).toHaveLength(1)
    expect(chuCua(ds[0].doan)).toBe('cccc')
    expect(ds[0].daCat).toBe(true)
    catBot(ds, 3)
    expect(chuCua(ds[0].doan)).toBe('ccc')
  })
})
