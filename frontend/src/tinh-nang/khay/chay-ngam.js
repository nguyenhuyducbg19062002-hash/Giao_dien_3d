/* Quy tắc của thẻ Chạy ngầm. ungDung: { id, ten, moTa, mb, heThong, canhBao } từ Java. */
const HINH = {
  zalo: 'message-square-text',
  'nhan-tin': 'send',
  'tien-ich': 'layout-grid',
  spotify: 'headphones',
  'dien-thoai': 'smartphone',
  xbox: 'gamepad-2',
  'hinh-nen-dong': 'image',
  vanguard: 'shield-check',
  'chong-gian-lan': 'shield-check',
  onedrive: 'cloud',
  'dong-bo': 'cloud',
  'bo-go': 'keyboard',
  'chup-man-hinh': 'scissors',
  'lap-trinh': 'code-xml',
  windows: 'monitor',
  'nhip-ngay': 'sun',
}
export const hinhCua = (a) => HINH[a.id] ?? (a.heThong ? 'wrench' : 'layers')

export const tongMb = (ds) => ds.reduce((t, a) => t + a.mb, 0)

export function dungLuong(mb) {
  if (mb < 1) return 'dưới 1 MB'
  return mb < 1000 ? mb + ' MB' : (mb / 1024).toFixed(1).replace('.', ',') + ' GB'
}

/* Danh sách giuChayNgam: 'id' là giữ, '-id' là đã bỏ giữ. Thứ có cảnh báo (Zalo, OneDrive...) mặc định được giữ
   để nút dọn không làm lỡ tin nhắn hay dừng đồng bộ. */
export function dangGiu(a, giu) {
  if (giu.includes(a.id)) return true
  return !!a.canhBao && !giu.includes('-' + a.id)
}

export function doiGiu(a, giu) {
  const con = giu.filter((x) => x !== a.id && x !== '-' + a.id)
  if (!dangGiu(a, giu)) return [...con, a.id]
  return a.canhBao ? [...con, '-' + a.id] : con
}

export const cuaBan = (ds) => ds.filter((a) => !a.heThong)
export const heThong = (ds) => ds.filter((a) => a.heThong)
export const khongCan = (ds, giu) => cuaBan(ds).filter((a) => !dangGiu(a, giu))
