import { describe, expect, it } from 'vitest'
import {
  batTat,
  conLai,
  formMoi,
  formTu,
  keTiep,
  lanToi,
  moTaLap,
  taoMuc,
  tenNgay,
  xepTheoGio,
} from './du-lieu.js'

const ms = (s) => new Date(s).getTime()
/* 2026-12-31 là thứ Năm */
const BAY_GIO = ms('2026-12-31T22:00:00')

describe('giờ reo kế tiếp', () => {
  it('qua nửa đêm, qua năm mới', () => {
    expect(lanToi('06:00', BAY_GIO)).toBe(ms('2027-01-01T06:00:00'))
    expect(lanToi('22:01', BAY_GIO)).toBe(ms('2026-12-31T22:01:00'))
    expect(keTiep({ time: '22:00', ngay: [4] }, BAY_GIO)).toBe(ms('2027-01-07T22:00:00'))
  })
  it('một lần đã qua thì không còn', () => {
    expect(keTiep({ luc: BAY_GIO }, BAY_GIO)).toBe(null)
  })
})

describe('chữ mô tả', () => {
  it('còn bao lâu', () => {
    expect(conLai(BAY_GIO + 10000, BAY_GIO)).toBe('1 phút')
    expect(conLai(BAY_GIO + 8 * 3600000, BAY_GIO)).toBe('8 giờ')
    expect(conLai(BAY_GIO + 26 * 3600000 + 300000, BAY_GIO)).toBe('1 ngày 2 giờ')
  })
  it('ngày và cách lặp', () => {
    expect(tenNgay(ms('2027-01-01T00:00:00'), BAY_GIO)).toBe('ngày mai')
    expect(moTaLap({ ngay: [5, 1, 2, 3, 4] }, BAY_GIO)).toBe('Thứ Hai đến Thứ Sáu')
    expect(moTaLap({ ngay: [0] }, BAY_GIO)).toBe('Chủ Nhật hằng tuần')
    expect(moTaLap({ ngay: [0, 1] }, BAY_GIO)).toBe('T2, CN')
    expect(moTaLap({ luc: BAY_GIO - 1 }, BAY_GIO)).toBe('Một lần, đã qua')
    expect(moTaLap({ luc: BAY_GIO + 1, tam: true }, BAY_GIO)).toBe('Báo lại, hôm nay')
  })
})

describe('lưu ô nhập', () => {
  it('báo thức một lần lấy lần tới của giờ đó', () => {
    const { muc } = taoMuc({ ...formMoi(BAY_GIO), time: '05:45', ten: ' Dậy ' }, 'bt', '1', BAY_GIO)
    expect(muc).toEqual({
      id: '1',
      k: 'bt',
      ten: 'Dậy',
      bat: true,
      am: 'nhe',
      lai: 5,
      luc: ms('2027-01-01T05:45:00'),
    })
  })
  it('nhắc nhở cần tên, ngày và giờ chưa qua', () => {
    const f = { ...formMoi(BAY_GIO), ten: 'Gọi mẹ' }
    expect(taoMuc({ ...f, ten: ' ' }, 'nn', '1', BAY_GIO).loi).toBe('Hãy ghi việc cần nhắc')
    expect(taoMuc({ ...f, ngayMotLan: '' }, 'nn', '1', BAY_GIO).loi).toBe('Hãy chọn ngày')
    expect(taoMuc({ ...f, time: '21:59' }, 'nn', '1', BAY_GIO).loi).toMatch('đã qua')
    expect(taoMuc(f, 'nn', '1', BAY_GIO).muc.luc).toBe(ms('2026-12-31T23:00:00'))
  })
  it('sửa rồi lưu giữ nguyên mục lặp', () => {
    const x = { id: '1', k: 'bt', ten: 'A', bat: true, am: 'gap', lai: 15, time: '07:00', ngay: [1, 3] }
    expect(taoMuc(formTu(x, BAY_GIO), 'bt', '1', BAY_GIO).muc).toEqual(x)
  })
  it('bật lại mục đã qua thì dời sang lần tới', () => {
    expect(batTat({ luc: ms('2026-12-20T06:00:00') }, true, BAY_GIO).luc).toBe(ms('2027-01-01T06:00:00'))
    expect(batTat({ time: '06:00', ngay: [1] }, true, BAY_GIO).luc).toBeUndefined()
  })
  it('danh sách xếp theo giờ, lẫn cả mục lặp và một lần', () => {
    const ds = [
      { id: 'a', time: '10:00', ngay: [1] },
      { id: 'b', k: 'bt', luc: ms('2026-12-31T05:00:00') },
      { id: 'c', k: 'nn', luc: 1 },
    ]
    expect(xepTheoGio(ds, 'bt').map((x) => x.id)).toEqual(['b', 'a'])
  })
})
