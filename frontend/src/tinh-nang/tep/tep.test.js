import { describe, expect, it } from 'vitest'
import { chonHet, chonMuc, chuaChon, giuLai, buocToi } from './chon.js'
import { chaCua, cungCho, gocChua, loc, manhDuong, namTrong, sapXep, tenCua } from './duong-dan.js'
import { coAnhNho, coChu, dauDuoi, duoi, hoiTruocKhiMo, laNhacChuong, ngayChu, nguonAnh } from './loai-tep.js'
import { dongMenu } from './menu.js'
import { cuonToi, oNhin, soCotVua } from './o-nhin.js'
import { viecCuaPhim } from './phim.js'

const m = (ten, them) => ({ ten, duong: 'C:\\T\\' + ten, thuMuc: false, co: 1, sua: 1, ...them })
const GOC = [
  { id: 'man', ten: 'Màn hình', duong: 'C:\\Users\\A\\Desktop' },
  { id: 'o-c', ten: 'Ổ C:', duong: 'C:\\' },
  { id: 'rac', ten: 'Thùng rác', duong: 'rac' },
]

describe('đường dẫn', () => {
  it('mảnh đường dẫn bắt đầu từ thư mục nhanh sát nhất', () => {
    expect(manhDuong('C:\\Users\\A\\Desktop\\Game\\Cũ', GOC).map((x) => x.ten)).toEqual([
      'Màn hình',
      'Game',
      'Cũ',
    ])
    expect(manhDuong('C:\\Dự án\\a', GOC)).toEqual([
      { ten: 'Ổ C:', duong: 'C:\\' },
      { ten: 'Dự án', duong: 'C:\\Dự án' },
      { ten: 'a', duong: 'C:\\Dự án\\a' },
    ])
    expect(manhDuong('C:\\', GOC).map((x) => x.duong)).toEqual(['C:\\'])
    expect(manhDuong('rac', GOC).map((x) => x.ten)).toEqual(['Thùng rác'])
  })
  it('Desktop2 không nằm trong Desktop', () => {
    expect(gocChua('C:\\Users\\A\\Desktop2', GOC).id).toBe('o-c')
    expect(namTrong('C:\\ab', 'C:\\a')).toBe(false)
    expect(namTrong('c:\\A\\b', 'C:\\a')).toBe(true)
  })
  it('thư mục cha của mục ngay dưới ổ đĩa là cả ổ đĩa', () => {
    expect(chaCua('D:\\a.txt')).toBe('D:\\')
    expect(chaCua('D:\\a\\b')).toBe('D:\\a')
    expect(tenCua('D:\\')).toBe('D:')
    expect(cungCho('D:\\', 'd:')).toBe(true)
  })
  it('tìm không cần dấu, sắp xếp thư mục trước và số theo giá trị', () => {
    expect(loc([m('Đồ án.txt'), m('b')], 'do an').length).toBe(1)
    const ds = [m('a10', { sua: 5 }), m('a2', { sua: 9 }), m('z', { thuMuc: true })]
    expect(sapXep(ds, 'ten').map((x) => x.ten)).toEqual(['z', 'a2', 'a10'])
    expect(sapXep(ds, 'moi').map((x) => x.ten)).toEqual(['z', 'a2', 'a10'])
  })
})

describe('chọn nhiều', () => {
  const ds = ['a', 'b', 'c', 'd'].map((t) => m(t))
  const ten = (tt) => ds.filter((x) => tt.chon.has(x.duong)).map((x) => x.ten)
  it('bấm, Ctrl, Shift như Explorer', () => {
    let tt = chonMuc(chuaChon(), ds, 1)
    tt = chonMuc(tt, ds, 3, { shift: true })
    expect(ten(tt)).toEqual(['b', 'c', 'd'])
    tt = chonMuc(tt, ds, 0, { shift: true })
    expect(ten(tt)).toEqual(['a', 'b'])
    tt = chonMuc(tt, ds, 3, { ctrl: true })
    tt = chonMuc(tt, ds, 0, { ctrl: true })
    expect(ten(tt)).toEqual(['b', 'd'])
    expect(ten(chonHet(tt, ds))).toEqual(['a', 'b', 'c', 'd'])
  })
  it('tệp đã mất thì không còn được chọn, tránh xóa nhầm', () => {
    const tt = giuLai(chonHet(chuaChon(), ds), ds.slice(2))
    expect([...tt.chon]).toEqual([ds[2].duong, ds[3].duong])
    expect(tt.neo).toBe(null)
  })
  it('phím mũi tên đi trong lưới', () => {
    expect(buocToi('ArrowDown', 1, 10, 4, 2)).toBe(5)
    expect(buocToi('ArrowDown', 7, 10, 4, 2)).toBe(9)
    expect(buocToi('ArrowDown', 9, 10, 4, 2)).toBe(9)
    expect(buocToi('ArrowUp', 2, 10, 4, 2)).toBe(2)
    expect(buocToi('PageUp', 6, 10, 4, 2)).toBe(2)
    expect(buocToi('End', 0, 10, 4, 2)).toBe(9)
    expect(buocToi('ArrowRight', -1, 10, 4, 2)).toBe(0)
    expect(buocToi('a', 0, 10, 4, 2)).toBe(-1)
    expect(buocToi('ArrowDown', -1, 0, 4, 2)).toBe(-1)
  })
})

describe('vẽ phần nhìn thấy', () => {
  it('5000 tệp chỉ vẽ vài hàng', () => {
    const k = oNhin({ tong: 5000, cot: 5, caoHang: 100, cuon: 20000, cao: 500 })
    expect(k).toEqual({ tu: 985, den: 1040, dem: 19700, caoTong: 100000 })
  })
  it('danh sách ngắn lại khi đang cuộn sâu vẫn có hàng để vẽ', () => {
    const k = oNhin({ tong: 3, cot: 5, caoHang: 100, cuon: 20000, cao: 500 })
    expect([k.tu, k.den]).toEqual([0, 3])
  })
  it('cuộn vừa đủ để thấy mục', () => {
    const k = { cot: 1, caoHang: 50, cuon: 100, cao: 200 }
    expect(cuonToi(0, k)).toBe(0)
    expect(cuonToi(3, k)).toBe(100)
    expect(cuonToi(10, k)).toBe(350)
    expect(soCotVua(100, 128, 8)).toBe(1)
    expect(soCotVua(264, 128, 8)).toBe(2)
  })
})

describe('loại tệp', () => {
  it('cỡ và ngày', () => {
    expect([coChu(0), coChu(2048), coChu(3.4 * 1048576), coChu(5 * 1024 ** 3)]).toEqual([
      '0 B',
      '2 KB',
      '3,4 MB',
      '5 GB',
    ])
    const nay = new Date(2026, 0, 1, 0, 5)
    expect(ngayChu(new Date(2025, 11, 31, 23, 59).getTime(), nay)).toBe('Hôm qua')
    expect(ngayChu(new Date(2025, 5, 2).getTime(), nay)).toBe('2 tháng 6, 2025')
  })
  it('đuôi và phần bôi đen khi đổi tên', () => {
    expect([duoi('A.JPG'), duoi('khong')]).toEqual(['jpg', ''])
    expect([dauDuoi(m('ảnh.jpg')), dauDuoi(m('.env')), dauDuoi(m('v1.0', { thuMuc: true }))]).toEqual([
      3, 4, 4,
    ])
    expect([coAnhNho(m('a.svg')), coAnhNho(m('a.exe')), laNhacChuong(m('a.mp3'))]).toEqual([
      false,
      true,
      true,
    ])
  })
  it('đọc lại thư mục không làm đổi địa chỉ ảnh, sửa ảnh thì đổi', () => {
    expect(nguonAnh(m('a.jpg'), false)).toEqual(nguonAnh(m('a.jpg'), false))
    expect(nguonAnh(m('a.jpg', { sua: 2 }), false)).not.toEqual(nguonAnh(m('a.jpg'), false))
    expect(nguonAnh(m('a.jpg', { co: 1e9 }), false).length).toBe(1)
  })
  it('câu hỏi trước khi mở', () => {
    expect(hoiTruocKhiMo('a.msix').nut).toBe('Cài đặt')
    expect(hoiTruocKhiMo('ChromeSetup.exe').nut).toBe('Cài đặt')
    expect(hoiTruocKhiMo('a.exe').nut).toBe('Chạy')
    expect(hoiTruocKhiMo('Game.lnk').tieuDe).toBe('Mở lối tắt Game?')
  })
})

describe('phím và menu', () => {
  it('phím tắt', () => {
    const p = (key, them) => viecCuaPhim({ key, ctrlKey: false, altKey: false, shiftKey: false, ...them })
    expect(p('v', { ctrlKey: true })).toBe('dan')
    expect(p('ArrowLeft', { altKey: true })).toBe('lui')
    expect(p('Delete')).toBe('xoa')
    expect(p('Delete', { shiftKey: true })).toBe(null)
    expect(p('N', { ctrlKey: true, shiftKey: true })).toBe('thu-muc-moi')
  })
  it('trong Thùng rác không có lệnh nào xóa hẳn hay sửa tệp', () => {
    const viec = (ds) => ds.filter(Boolean).map((d) => d.viec)
    expect(viec(dongMenu('rac', [m('a.txt')], true))).toEqual(['khoi-phuc', 'xem'])
    expect(viec(dongMenu('rac', [], true))).toEqual(['mo-rac'])
    expect(viec(dongMenu('khay', [m('a.txt')], false))).not.toContain('xoa')
    expect(viec(dongMenu('C:\\T', [m('a.exe')], false))).toContain('quan-tri')
  })
  it('không có hai vạch ngăn liền nhau hay vạch thừa', () => {
    for (const chon of [[], [m('a.txt')], [m('a'), m('b')], [m('x', { thuMuc: true })]])
      for (const noi of ['C:\\T', 'khay', 'rac']) {
        const ds = dongMenu(noi, chon, false)
        expect(ds[0] && ds.at(-1)).toBeTruthy()
        expect(ds.some((d, i) => !d && !ds[i + 1])).toBe(false)
      }
  })
})
