/* Loại tệp theo phần đuôi, và cách đọc cỡ, ngày cho người xem. */
export const LOAI = {
  img: ['Ảnh', 'image'],
  vid: ['Video', 'film'],
  aud: ['Nhạc', 'music'],
  doc: ['Tài liệu', 'file-text'],
  zip: ['Tệp nén', 'file-archive'],
  app: ['Ứng dụng', 'layout-grid'],
  oth: ['Tệp', 'file'],
}
const DUOI = {
  img: 'png jpg jpeg jfif webp gif avif bmp svg ico heic tif tiff',
  vid: 'mp4 m4v webm mkv mov avi wmv ogv',
  aud: 'mp3 wav ogg oga opus m4a aac flac wma',
  doc: 'doc docx pdf txt md xls xlsx ppt pptx csv rtf odt',
  zip: 'zip rar 7z tar gz',
  app: 'exe msi msix msixbundle appx appxbundle appinstaller lnk url bat cmd appref-ms',
}
const LOAI_THEO_DUOI = Object.fromEntries(
  Object.entries(DUOI).flatMap(([l, ds]) => ds.split(' ').map((d) => [d, l])),
)
const CHU = new Set(
  'txt md csv tsv log json xml html htm css js mjs ts vue java py ini cfg conf yml yaml toml sql sh bat cmd ps1 srt vtt properties'.split(
    ' ',
  ),
)
const CO_ANH_NHO = new Set('exe msi lnk url appref-ms pdf'.split(' '))
const LAM_NHAC_CHUONG = new Set('mp3 wav ogg oga opus m4a aac flac'.split(' '))
const QUYEN_QUAN_TRI = new Set('exe msi bat cmd lnk'.split(' '))
const BO_CAI = /^(msi|msix|msixbundle|appx|appxbundle|appinstaller)$/

export const duoi = (ten) =>
  ten.lastIndexOf('.') < 0 ? '' : ten.slice(ten.lastIndexOf('.') + 1).toLowerCase()
export const loaiTep = (ten) => LOAI_THEO_DUOI[duoi(ten)] ?? 'oth'
export const laChu = (ten) => CHU.has(duoi(ten))
export const laNhacChuong = (m) => !m.thuMuc && LAM_NHAC_CHUONG.has(duoi(m.ten))
export const chayQuanTriDuoc = (m) => !m.thuMuc && QUYEN_QUAN_TRI.has(duoi(m.ten))
export const lamGiaoDienDuoc = (m) => !m.thuMuc && ['img', 'vid'].includes(loaiTep(m.ten))
export const coAnhNho = (m) =>
  !m.thuMuc &&
  duoi(m.ten) !== 'svg' &&
  (['img', 'vid'].includes(loaiTep(m.ten)) || CO_ANH_NHO.has(duoi(m.ten)))

/* Windows không tạo được ảnh nhỏ thì thử chính tấm ảnh, nếu nó đủ nhẹ. */
const ANH_NHE = 8 * 1024 * 1024
const TU_XEM_DUOC = /^(jpe?g|jfif|png|webp|gif|avif|bmp|ico)$/
/** Các địa chỉ ảnh nhỏ, thử lần lượt. Đổi theo ngày sửa để không dùng nhầm ảnh cũ. */
export function nguonAnh(m, lon) {
  if (!coAnhNho(m)) return []
  const thamSo = '?duong=' + encodeURIComponent(m.duong) + '&v=' + m.sua + '-' + m.co
  const ds = ['/api/tep/anh-nho' + thamSo + (lon ? '&co=lon' : '')]
  if (TU_XEM_DUOC.test(duoi(m.ten)) && m.co < ANH_NHE) ds.push('/api/tep/noi-dung' + thamSo)
  return ds
}

/** Vị trí hết phần tên, để khi đổi tên chỉ bôi đen phần đó. */
export const dauDuoi = (m) => {
  const i = m.thuMuc ? -1 : m.ten.lastIndexOf('.')
  return i > 0 ? i : m.ten.length
}

const so = (n, le) => n.toFixed(le).replace(/\.0$/, '').replace('.', ',')
export function coChu(b) {
  if (b == null) return ''
  if (b < 1024) return b + ' B'
  if (b < 1024 ** 2) return so(b / 1024, 0) + ' KB'
  if (b < 1024 ** 3) return so(b / 1024 ** 2, b < 1e8 ? 1 : 0) + ' MB'
  return so(b / 1024 ** 3, 1) + ' GB'
}

const dauNgay = (d) => new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime()
export function ngayChu(ms, nay = new Date()) {
  if (!ms) return ''
  const d = new Date(ms)
  const cach = Math.round((dauNgay(nay) - dauNgay(d)) / 864e5)
  if (cach === 0) return 'Hôm nay'
  if (cach === 1) return 'Hôm qua'
  const nam = d.getFullYear() === nay.getFullYear() ? '' : ', ' + d.getFullYear()
  return d.getDate() + ' tháng ' + (d.getMonth() + 1) + nam
}

/** Câu hỏi trước khi mở thứ chạy được trên máy. */
export function hoiTruocKhiMo(ten, quanTri) {
  const d = duoi(ten)
  if (BO_CAI.test(d) || (d === 'exe' && /setup|install|cài/i.test(ten)))
    return {
      tieuDe: 'Cài đặt ' + ten + '?',
      noiDung: 'Chỉ cài khi bạn tin nơi đã tải tệp này. Windows có thể hỏi thêm quyền.',
      nut: 'Cài đặt',
    }
  if (d === 'lnk' || d === 'url')
    return {
      tieuDe: 'Mở lối tắt ' + ten.slice(0, -4) + '?',
      noiDung: 'Lối tắt này sẽ mở một ứng dụng hoặc trang web.',
      nut: 'Mở',
    }
  return {
    tieuDe: 'Chạy ' + ten + '?',
    noiDung: quanTri
      ? 'Ứng dụng chạy bằng quyền quản trị thay đổi được cả máy. Chỉ chạy khi bạn tin tệp này.'
      : 'Đây là một chương trình. Chỉ chạy khi bạn tin nơi đã tải tệp này.',
    nut: 'Chạy',
  }
}

/** Windows luôn giấu đuôi của lối tắt. */
export const tenHien = (m) => (m.thuMuc ? m.ten : m.ten.replace(/\.(lnk|url)$/i, ''))
