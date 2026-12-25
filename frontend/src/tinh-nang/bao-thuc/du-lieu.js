import { maNgay, tuMa } from '../lich/du-lieu.js'

/* Một mục trong cauHinh.baoThuc: { id, k: 'bt' báo thức | 'nn' nhắc nhở, ten, bat, am, lai (phút báo lại),
     time: 'HH:mm' và ngay: [thứ 0-6] khi lặp, hoặc luc (mili giây) khi chỉ một lần,
     tam, lan: bản báo lại do Java tạo, reo xong tự mất }. Java đọc ở hengio/GioReo.java. */
export const NGAY_TRONG_TUAN = [1, 2, 3, 4, 5, 6, 0]
export const TEN_NGAN = ['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7']
const TEN_DAI = ['Chủ Nhật', 'Thứ Hai', 'Thứ Ba', 'Thứ Tư', 'Thứ Năm', 'Thứ Sáu', 'Thứ Bảy']
export const NHOM_NGAY = [
  { ten: 'Một lần', ngay: [] },
  { ten: 'Hằng ngày', ngay: [0, 1, 2, 3, 4, 5, 6] },
  { ten: 'Ngày thường', ngay: [1, 2, 3, 4, 5] },
  { ten: 'Cuối tuần', ngay: [0, 6] },
]

const hai = (n) => String(n).padStart(2, '0')
const PHUT = 60000
export const lapLai = (x) => !!x.ngay?.length
export const cungNgay = (a, b) => [...a].sort().join() === [...b].sort().join()
export const gioCua = (t) => {
  const d = new Date(t)
  return hai(d.getHours()) + ':' + hai(d.getMinutes())
}
export const gioMuc = (x) => (lapLai(x) ? x.time : gioCua(x.luc))

function lucTrongNgay(ma, time) {
  const d = tuMa(ma)
  const [h, m] = time.split(':').map(Number)
  d.setHours(h, m, 0, 0)
  return d.getTime()
}

function ngaySau(t, n) {
  const d = new Date(t)
  d.setDate(d.getDate() + n)
  return maNgay(d)
}

/** Lần tới của giờ này, hôm nay hoặc ngày mai. */
export function lanToi(time, bayGio) {
  const t = lucTrongNgay(ngaySau(bayGio, 0), time)
  return t > bayGio ? t : lucTrongNgay(ngaySau(bayGio, 1), time)
}

export function keTiep(x, bayGio) {
  if (!lapLai(x)) return x.luc > bayGio ? x.luc : null
  for (let i = 0; i < 8; i++) {
    const t = lucTrongNgay(ngaySau(bayGio, i), x.time)
    if (t > bayGio && x.ngay.includes(new Date(t).getDay())) return t
  }
  return null
}

export function tenNgay(t, bayGio) {
  const ma = maNgay(new Date(t))
  if (ma === ngaySau(bayGio, 0)) return 'hôm nay'
  if (ma === ngaySau(bayGio, 1)) return 'ngày mai'
  const d = new Date(t)
  return `${d.getDate()} tháng ${d.getMonth() + 1}`
}

export const thuNgayDai = (ma) => {
  const d = tuMa(ma)
  return `${TEN_DAI[d.getDay()]}, ${d.getDate()} tháng ${d.getMonth() + 1}`
}

export function conLai(t, bayGio) {
  const m = Math.max(1, Math.round((t - bayGio) / PHUT))
  const ngay = Math.floor(m / 1440)
  const gio = Math.floor((m % 1440) / 60)
  const phut = m % 60
  return [ngay && ngay + ' ngày', gio && gio + ' giờ', !ngay && phut && phut + ' phút']
    .filter(Boolean)
    .join(' ')
}

export function moTaLap(x, bayGio) {
  if (x.tam) return 'Báo lại, ' + tenNgay(x.luc, bayGio)
  if (!lapLai(x)) return x.luc > bayGio ? 'Một lần, ' + tenNgay(x.luc, bayGio) : 'Một lần, đã qua'
  if (cungNgay(x.ngay, NHOM_NGAY[1].ngay)) return 'Hằng ngày'
  if (cungNgay(x.ngay, NHOM_NGAY[2].ngay)) return 'Thứ Hai đến Thứ Sáu'
  if (cungNgay(x.ngay, NHOM_NGAY[3].ngay)) return 'Cuối tuần'
  if (x.ngay.length === 1) return TEN_DAI[x.ngay[0]] + ' hằng tuần'
  return NGAY_TRONG_TUAN.filter((i) => x.ngay.includes(i))
    .map((i) => TEN_NGAN[i])
    .join(', ')
}

export const xepTheoGio = (ds, k) =>
  ds.filter((x) => (x.k ?? 'bt') === k).sort((a, b) => gioMuc(a).localeCompare(gioMuc(b)))

export function formMoi(bayGio) {
  const t = bayGio + 60 * PHUT
  return { time: gioCua(t), ten: '', ngay: [], ngayMotLan: maNgay(new Date(t)), am: 'nhe', lai: 5 }
}

export const formTu = (x, bayGio) => ({
  time: gioMuc(x),
  ten: x.ten ?? '',
  ngay: [...(x.ngay ?? [])],
  ngayMotLan: maNgay(new Date(Math.max(x.luc ?? 0, bayGio))),
  am: x.am ?? 'nhe',
  lai: x.lai ?? 5,
})

/** Đổi ô nhập thành mục để lưu: { muc } hoặc { loi }. */
export function taoMuc(f, k, id, bayGio) {
  const muc = { id, k, ten: f.ten.trim(), bat: true }
  if (k === 'nn' && !muc.ten) return { loi: 'Hãy ghi việc cần nhắc' }
  if (k === 'bt') Object.assign(muc, { am: f.am, lai: f.lai })
  if (f.ngay.length) return { muc: { ...muc, time: f.time, ngay: [...f.ngay].sort() } }
  if (k === 'bt') return { muc: { ...muc, luc: lanToi(f.time, bayGio) } }
  if (!f.ngayMotLan) return { loi: 'Hãy chọn ngày' }
  const luc = lucTrongNgay(f.ngayMotLan, f.time)
  return luc > bayGio ? { muc: { ...muc, luc } } : { loi: 'Giờ này đã qua, hãy chọn giờ khác' }
}

/** Bật lại một mục chỉ một lần đã qua thì dời sang lần tới của giờ đó. */
export function batTat(x, bat, bayGio) {
  const doi = bat && !lapLai(x) && x.luc <= bayGio
  return { ...x, bat, ...(doi ? { luc: lanToi(gioCua(x.luc), bayGio) } : {}) }
}
