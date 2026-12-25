import { ref } from 'vue'
import { gui, moCuaSo } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { KHAY, RAC, chaCua, cungCho, namTrong, tenCua } from './duong-dan.js'
import { dauDuoi, duoi, hoiTruocKhiMo } from './loai-tep.js'

const dem = (ds) => (ds.length === 1 ? tenCua(ds[0]) : ds.length + ' mục')

/** Mọi việc làm thay đổi tệp. Xóa và chuyển đều hoàn tác được từ câu báo. */
export function dungThaoTac({ duyet, bao, viec, chonLai }) {
  const giu = ref({ duong: [], cat: false })
  const { noi, hoi, thu } = bao

  const xongRoi = async (duongMoi) => {
    await duyet.taiLai()
    if (duongMoi?.length) chonLai(duongMoi)
  }

  async function mo(m, quanTri = false) {
    if (m.thuMuc) return duyet.mo(m.duong)
    const than = { duong: m.duong, ...(quanTri && { quanTri }) }
    const r = await gui('tep/mo', than)
    if (r?.canXacNhan && (await hoi(hoiTruocKhiMo(m.ten, quanTri))))
      await gui('tep/mo', { ...than, xacNhan: true })
  }

  async function khoiPhuc(ds) {
    const r = await gui('tep/khoi-phuc', { duong: ds })
    noi(r.loi[0] ?? 'Đã khôi phục về chỗ cũ')
    await xongRoi(Object.values(r.daXoa))
  }

  async function xoa(ds) {
    const r = await gui('tep/xoa', { duong: ds })
    const rac = Object.values(r.daXoa).filter(Boolean)
    const chu = r.loi[0] ?? 'Đã cho ' + dem(ds) + ' vào Thùng rác'
    noi(chu, rac.length ? 'Hoàn tác' : '', () => thu(() => khoiPhuc(rac)))
    await xongRoi()
  }

  async function chep(tu, den, chuyen) {
    const that = chuyen ? tu.filter((d) => !cungCho(chaCua(d), den)) : tu
    if (!that.length) return
    const t = await viec.chep(that, den, chuyen)
    const cu = chaCua(that[0])
    const veDuoc = chuyen && t.ketQua.length && that.every((d) => cungCho(chaCua(d), cu))
    const chu = t.huy
      ? 'Đã dừng lại'
      : (chuyen ? 'Đã chuyển ' : 'Đã chép ') + dem(that) + ' vào ' + tenCua(den)
    noi(t.loi[0] ?? chu, veDuoc ? 'Hoàn tác' : '', () => thu(() => chep(t.ketQua, cu, true)))
    await xongRoi(cungCho(den, duyet.noi.value) ? t.ketQua : null)
  }

  function vaoKhay(ds) {
    const moi = ds.filter((d) => !cauHinh.khayTep.some((k) => cungCho(k, d)))
    if (!moi.length) return noi('Đã có trong khay tạm')
    noi('Đã cho ' + dem(moi) + ' vào khay tạm')
    return dat('khayTep', [...cauHinh.khayTep, ...moi])
  }
  const boKhay = (ds) =>
    dat(
      'khayTep',
      cauHinh.khayTep.filter((k) => !ds.includes(k)),
    )
  function donKhay() {
    noi('Đã dọn khay. Tệp gốc vẫn ở chỗ cũ.')
    return dat('khayTep', [])
  }

  /** Thả hoặc dán vào một nơi: thư mục, Khay tạm hoặc Thùng rác. */
  async function duaVao(ds, den, chuyen) {
    if (den === KHAY) return vaoKhay(ds)
    if (den === RAC) return xoa(ds)
    if (ds.some((d) => namTrong(den, d))) return noi('Không thể đặt một thư mục vào trong chính nó')
    return chep(ds, den, chuyen)
  }

  async function dan(den = duyet.noi.value) {
    const { duong, cat } = giu.value
    if (!duong.length) return
    if (den === RAC) return noi('Không dán vào Thùng rác được')
    if (cat && den !== KHAY) giu.value = { duong: [], cat: false }
    await duaVao(duong, den, cat)
  }
  function giuLay(ds, cat) {
    giu.value = { duong: ds, cat }
    noi('Sẵn sàng ' + (cat ? 'chuyển ' : 'chép ') + dem(ds) + '. Mở nơi muốn để rồi dán.')
  }

  async function doiTen(m) {
    const ten = await hoi({ tieuDe: 'Đổi tên', nhap: m.ten, boiDen: dauDuoi(m), nut: 'Đổi tên' })
    if (!ten || ten.trim() === m.ten) return
    if (!m.thuMuc && duoi(ten.trim()) !== duoi(m.ten)) {
      const tiep = await hoi({
        tieuDe: 'Đổi cả phần đuôi?',
        noiDung:
          'Đổi từ .' + duoi(m.ten) + ' sang .' + duoi(ten.trim()) + ' có thể làm tệp không mở được nữa.',
        nut: 'Vẫn đổi',
      })
      if (!tiep) return
    }
    const r = await gui('tep/doi-ten', { duong: m.duong, ten })
    if (cauHinh.khayTep.includes(m.duong))
      await dat(
        'khayTep',
        cauHinh.khayTep.map((k) => (k === m.duong ? r.duong : k)),
      )
    await xongRoi([r.duong])
  }

  async function thuMucMoi() {
    const ten = await hoi({ tieuDe: 'Thư mục mới', nhap: 'Thư mục mới', boiDen: 11, nut: 'Tạo' })
    if (!ten) return
    const r = await gui('tep/thu-muc-moi', { duong: duyet.noi.value, ten })
    await xongRoi([r.duong])
  }

  async function lamGiaoDien(m) {
    await moCuaSo('giao-dien', { taiLen: m.duong })
  }
  async function lamBaoThuc(m) {
    const nhac = await gui('nhac/tu-may', { duong: m.duong })
    await moCuaSo('bao-thuc', { nhac: nhac.id })
  }
  const trongExplorer = (duong) => gui('tep/hien-trong-explorer', { duong })

  return {
    ...{ giu, mo, xoa, khoiPhuc, duaVao, dan, giuLay, vaoKhay, boKhay, donKhay },
    ...{ doiTen, thuMucMoi, lamGiaoDien, lamBaoThuc, trongExplorer },
  }
}
