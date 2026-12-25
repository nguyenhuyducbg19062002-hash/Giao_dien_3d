/* Đường dẫn Windows. 'rac' là Thùng rác, 'khay' là Khay tạm. */
export const RAC = 'rac'
export const KHAY = 'khay'
export const KHAY_TAM = { id: KHAY, ten: 'Khay tạm', hinh: 'inbox', duong: KHAY }
export const dacBiet = (d) => d === RAC || d === KHAY

const goc = (d) => d.replace(/\\+$/, '')
const thuong = (d) => goc(d).toLowerCase()
export const cungCho = (a, b) => thuong(a) === thuong(b)
export const namTrong = (con, cha) => cungCho(con, cha) || thuong(con).startsWith(thuong(cha) + '\\')
export const tenCua = (d) => goc(d).split('\\').at(-1)
export const chaCua = (d) => {
  const c = goc(d).split('\\').slice(0, -1).join('\\')
  return /^[a-z]:$/i.test(c) ? c + '\\' : c
}

/** Thư mục nhanh hoặc ổ đĩa sát nhất chứa đường dẫn này. */
export function gocChua(duong, dsGoc) {
  return dsGoc
    .filter((g) => (dacBiet(g.duong) ? g.duong === duong : !dacBiet(duong) && namTrong(duong, g.duong)))
    .sort((a, b) => b.duong.length - a.duong.length)[0]
}

/** Từng mảnh bấm được trên thanh đường dẫn, bắt đầu từ thư mục nhanh hoặc ổ đĩa. */
export function manhDuong(duong, dsGoc) {
  const g = gocChua(duong, dsGoc)
  if (!g) return [{ ten: tenCua(duong), duong }]
  const manh = [{ ten: g.ten, duong: g.duong }]
  if (dacBiet(duong)) return manh
  let d = goc(g.duong)
  for (const t of goc(duong).slice(d.length).split('\\').filter(Boolean)) {
    d += '\\' + t
    manh.push({ ten: t, duong: d })
  }
  return manh
}

/** Đường dẫn sâu thì gộp đoạn giữa thành "…", bấm vào lên thư mục ngay trên đoạn còn thấy. */
export const gonManh = (manh) =>
  manh.length > 4 ? [manh[0], { ten: '…', duong: manh.at(-3).duong }, ...manh.slice(-2)] : manh

const bo = (s) => s.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replace(/đ/g, 'd')
export function loc(ds, chu) {
  const q = bo(chu.trim())
  return q ? ds.filter((m) => bo(m.ten).includes(q)) : ds
}

const soSanh = new Intl.Collator('vi', { numeric: true, sensitivity: 'base' }).compare
const KIEU = {
  moi: (a, b) => b.sua - a.sua,
  ten: () => 0,
  co: (a, b) => b.co - a.co,
}
/** Thư mục luôn đứng trước; bằng nhau thì theo tên. */
export function sapXep(ds, kieu) {
  return [...ds].sort((a, b) => b.thuMuc - a.thuMuc || KIEU[kieu](a, b) || soSanh(a.ten, b.ten))
}
