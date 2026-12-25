const bo = (s) => s.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replace(/đ/g, 'd')

export const SAP_XEP = [
  { id: 'ten', ten: 'Tên' },
  { id: 'kb', ten: 'Dung lượng' },
  { id: 'ngay', ten: 'Ngày cài' },
]

const theoTen = (a, b) => a.ten.localeCompare(b.ten, 'vi', { numeric: true })
const SO_SANH = {
  ten: theoTen,
  kb: (a, b) => (b.kb ?? -1) - (a.kb ?? -1) || theoTen(a, b),
  ngay: (a, b) => (b.ngay ?? '').localeCompare(a.ngay ?? '') || theoTen(a, b),
}

/** Tìm không cần dấu theo tên và hãng. Thành phần phụ chỉ hiện khi bật hoặc khi đang tìm đúng nó. */
export function locDaCai(ds, { chu = '', xep = 'ten', phu = false } = {}) {
  const q = bo(chu.trim())
  return ds
    .filter((a) => (q ? bo(a.ten + ' ' + (a.hang ?? '')).includes(q) : phu || !a.thanhPhan))
    .sort(SO_SANH[xep])
}

export function coChu(kb) {
  if (kb == null) return ''
  const [so, donVi] = kb >= 1048576 ? [kb / 1048576, 'GB'] : kb >= 1024 ? [kb / 1024, 'MB'] : [kb, 'KB']
  return so.toLocaleString('vi-VN', { maximumFractionDigits: so < 10 ? 1 : 0 }) + ' ' + donVi
}

/** 'YYYY-MM-DD' thành '26/12/2026'. */
export const ngayChu = (ngay) => (ngay ? ngay.split('-').reverse().join('/') : '')

export const TEN_NGUON = { winget: 'Kho winget', msstore: 'Microsoft Store' }

/** Việc nào của danh sách này đang chờ hoặc đang chạy, tra theo id ứng dụng. */
export const viecCua = (viec, id) => viec.find((v) => v.id === id && dangLam(v))

export const dangLam = (v) => v.trangThai === 'cho' || v.trangThai === 'dang-chay'

/** Thêm hoặc thay một việc theo tin Java báo; giữ thứ tự xếp hàng. */
export function ghepViec(ds, v) {
  const i = ds.findIndex((x) => x.viec === v.viec)
  return i < 0 ? [...ds, v] : ds.with(i, v)
}

/** Chữ trên nút dừng: trình gỡ và tệp mở ngoài không dừng hộ được, chỉ thôi chờ. */
export const chuDung = (v) =>
  v.trangThai === 'cho' ? 'Bỏ' : v.loai === 'go' || v.loai === 'tep' ? 'Thôi chờ' : 'Dừng'

/** Câu nói về chữ ký của một tệp cài. */
export function chuKyChu(k) {
  if (!k) return 'Đang xem chữ ký'
  if (k.trangThai === 'hop-le') return 'Có chữ ký của ' + k.hang
  if (k.trangThai === 'khong') return 'Không có chữ ký, không rõ của ai'
  if (k.trangThai === 'loi') return 'Không đọc được chữ ký'
  return 'Chữ ký không đáng tin' + (k.hang ? ' (' + k.hang + ')' : '')
}
