import { beforeEach, describe, expect, it, vi } from 'vitest'

const api = vi.hoisted(() => ({ gui: vi.fn(), luu: vi.fn(), doc: vi.fn(), nghe: vi.fn() }))
const guiTep = vi.hoisted(() => vi.fn())
const xemTep = vi.hoisted(() => vi.fn())
vi.mock('@/api.js', () => ({ ...api, guiTep }))

vi.mock('./xem-tep.js', () => ({ xemTep }))

const { cauHinh, MAC_DINH } = await import('@/chung/cau-hinh.js')
const { suaGiaoDien, themTep, xoaGiaoDien } = await import('./tai-len.js')

const x = (duong) => ({ duong, tep: { size: 1 } })
const mau = { nhan: '#111111', mau: ['#1', '#2', '#3', '#4', '#5'], chuToi: false, terminal: ['#a', '#b'] }

beforeEach(() => {
  Object.assign(cauHinh, structuredClone(MAC_DINH))
  api.gui.mockReset().mockImplementation(async (ten) => {
    if (ten === 'tai-len/moi') return { id: 'u1' }
    if (ten === 'tai-len/xong')
      return { muc: [{ id: 'u1', ten: 'bien.png', kieu: 'anh', tep: 'goc.png', dong: false }] }
    return null
  })
  guiTep.mockReset().mockResolvedValue(null)
  xemTep.mockReset().mockResolvedValue({ rong: 10, cao: 5, thuNho: 'nho', mau })
})

describe('tải giao diện lên', () => {
  it('lưu đủ trường mà HinhNen và ô biểu tượng cần', async () => {
    const { chu } = await themTep([x('bien.png')])
    expect(chu).toBe('Đã thêm Bien')
    expect(cauHinh.giaoDienTaiLen[0]).toMatchObject({
      id: 'u1',
      ten: 'Bien',
      loai: 'Của bạn',
      kieuTep: 'anh',
      tep: 'goc.png',
      ...mau,
    })
    expect(guiTep).toHaveBeenLastCalledWith('tai-len/tep', { id: 'u1', ten: 'thu-nho.jpg' }, 'nho')
  })
  it('tệp đã gửi mà không mở được thì xóa khỏi Java, không để lại mục hỏng', async () => {
    xemTep.mockRejectedValue(new Error('hỏng'))
    const { moi } = await themTep([x('bien.png')])
    expect(moi).toEqual([])
    expect(cauHinh.giaoDienTaiLen).toEqual([])
    expect(api.gui).toHaveBeenCalledWith('tai-len/xoa', { id: 'u1' })
  })
  it('đang gửi dở mà lỗi thì hủy lần gửi, tệp sau vẫn thêm được', async () => {
    guiTep.mockRejectedValueOnce(new Error('Tệp hỏng'))
    const { moi, chu } = await themTep([x('a.png'), x('b.png')])
    expect(moi).toHaveLength(1)
    expect(chu).toContain('bỏ qua 1 tệp')
    expect(api.gui).toHaveBeenCalledWith('tai-len/xoa', { id: 'u1' })
  })
})

describe('sửa và xóa', () => {
  it('xóa giao diện đang dùng thì chỉ phần đang dùng về Hoàng hôn', async () => {
    cauHinh.giaoDienTaiLen = [{ id: 'u1' }, { id: 'u2' }]
    Object.assign(cauHinh.giaoDien, { nen: 'u1', cho: 'neon', ui: 'u1', term: 'u2' })
    await xoaGiaoDien('u1')
    expect(cauHinh.giaoDien).toMatchObject({ nen: 'hoanghon', cho: 'neon', ui: 'hoanghon', term: 'u2' })
    expect(cauHinh.giaoDienTaiLen).toEqual([{ id: 'u2' }])
  })
  it('sửa tên không đụng giao diện khác', () => {
    cauHinh.giaoDienTaiLen = [
      { id: 'u1', ten: 'a' },
      { id: 'u2', ten: 'b' },
    ]
    suaGiaoDien('u2', { ten: 'c' })
    expect(cauHinh.giaoDienTaiLen.map((g) => g.ten)).toEqual(['a', 'c'])
  })
})
