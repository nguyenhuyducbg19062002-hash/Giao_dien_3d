import { reactive } from 'vue'
import { doc, luu, nghe } from '@/api.js'

/* Giá trị khi người dùng chưa chọn gì. Cấu hình cũ thiếu trường mới thì lấy ở đây. */
export const MAC_DINH = {
  giaoDien: {
    nen: 'hoanghon',
    cho: 'hoanghon',
    ui: 'hoanghon',
    term: 'hoanghon',
    bienThe: { nobara: 'dusk', katana: '0', sukuna: 'crimson' },
    chay: true,
    tuDoi: 0,
    lanDoi: 0,
  },
  boCuc: {
    dock: 'duoi',
    wid: 'phai',
    icon: 'trai',
    co: 52,
    anTren: false,
    anDock: false,
    game: true,
    pin: true,
  },
  dock: ['theme', 'file'],
  manHinhCho: { goc: 'tren-phai', sauPhut: 0 },
  lich: [],
  viecChuaXep: [],
  baoThuc: [],
  thongBao: { imLang: false, truoc: 10, danhSach: [] },
  nhomUngDung: {},
  boUngDung: [],
  giuChayNgam: [],
  giaoDienTaiLen: [],
  terminal: { nut: null, thuMuc: null },
  khayTep: [],
  anhSangDem: false,
  nhac: [],
}

/** Cấu hình dùng chung mọi cửa sổ. Đọc trực tiếp, sửa bằng dat(). */
export const cauHinh = reactive(structuredClone(MAC_DINH))

const laDoiTuong = (v) => v && typeof v === 'object' && !Array.isArray(v)

export function tron(khoa, giaTri) {
  const goc = MAC_DINH[khoa]
  if (giaTri === null || giaTri === undefined) return structuredClone(goc)
  if (Array.isArray(goc)) return Array.isArray(giaTri) ? giaTri : structuredClone(goc)
  return laDoiTuong(goc) ? { ...structuredClone(goc), ...(laDoiTuong(giaTri) ? giaTri : {}) } : giaTri
}

export async function taiCauHinh() {
  const d = await doc('cau-hinh')
  for (const khoa of Object.keys(MAC_DINH)) {
    cauHinh[khoa] = tron(khoa, d[khoa])
    nghe('cau-hinh:' + khoa, (v) => (cauHinh[khoa] = tron(khoa, v)))
  }
}

/** Đổi một mục. Với đối tượng chỉ cần đưa phần thay đổi. */
export function dat(khoa, thayDoi) {
  const moi = laDoiTuong(MAC_DINH[khoa]) ? { ...cauHinh[khoa], ...thayDoi } : thayDoi
  cauHinh[khoa] = moi
  return luu(khoa, moi)
}
