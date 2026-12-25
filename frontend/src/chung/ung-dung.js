import { computed, ref } from 'vue'
import { doc, gui, moCuaSo, nghe } from '@/api.js'
import { cauHinh, dat } from './cau-hinh.js'

export const NHOM = ['Làm việc', 'Liên lạc', 'Sáng tạo', 'Giải trí', 'Hệ thống', 'Khác']

/* Cửa sổ của Nhịp Ngày. Ứng dụng Windows có mã 'w:<AppUserModelID>', do Java liệt kê. */
const CO_SAN = [
  { id: 'lich', ten: 'Lịch', hinh: 'calendar-days', nhom: 'Làm việc', trang: 'lich' },
  { id: 'theme', ten: 'Giao diện', hinh: 'palette', nhom: 'Hệ thống', trang: 'giao-dien' },
  { id: 'file', ten: 'Tệp', hinh: 'folder', nhom: 'Hệ thống', trang: 'tep' },
  { id: 'baothuc', ten: 'Báo thức', hinh: 'alarm-clock', nhom: 'Hệ thống', trang: 'bao-thuc' },
  { id: 'spotify', ten: 'Nhạc', hinh: 'headphones', nhom: 'Giải trí', trang: 'nhac' },
  { id: 'term', ten: 'Terminal', hinh: 'square-terminal', nhom: 'Làm việc', trang: 'terminal' },
  { id: 'caidat', ten: 'Cài đặt', hinh: 'settings', nhom: 'Hệ thống', trang: 'cai-dat' },
  { id: 'caiapp', ten: 'Cài và gỡ ứng dụng', hinh: 'package', nhom: 'Hệ thống', trang: 'cai-ung-dung' },
  { id: 'rac', ten: 'Thùng rác', hinh: 'trash-2', nhom: 'Hệ thống', trang: 'tep', thamSo: { mo: 'rac' } },
].map((a, stt) => ({ ...a, stt }))

const cuaWindows = ref([])
/** Cửa sổ ứng dụng đang mở: { tay, ten, ungDung, dangDung, thuNho }. */
export const dangMo = ref([])

export const anhUngDung = (id) => '/api/anh/ung-dung?id=' + encodeURIComponent(id)

export const tatCaUngDung = computed(() =>
  [...CO_SAN, ...cuaWindows.value.map((a) => ({ ...a, anh: anhUngDung(a.id), nhom: a.nhom || 'Khác' }))].map(
    (a) => ({ ...a, nhom: cauHinh.nhomUngDung[a.id] ?? a.nhom }),
  ),
)

export const timUngDung = (id) => tatCaUngDung.value.find((a) => a.id === id)

nghe('ung-dung', (ds) => (cuaWindows.value = ds))

export async function taiUngDung() {
  cuaWindows.value = await doc('ung-dung')
}

export function theoDoiDangMo() {
  nghe('dang-mo', (ds) => (dangMo.value = ds))
  return doc('dang-mo').then((ds) => (dangMo.value = ds))
}

export function moUngDung(a) {
  return a.trang ? moCuaSo(a.trang, a.thamSo ?? null) : gui('ung-dung/mo', { id: a.id })
}

/** viec: 'hien' | 'thu' | 'dong' */
export const dieuKhienCuaSo = (tay, viec) => gui('dang-mo', { tay, viec })

export const ghim = (id) => dat('dock', [...new Set([...cauHinh.dock, id])])
export const boGhim = (id) =>
  dat(
    'dock',
    cauHinh.dock.filter((x) => x !== id),
  )

const bo = (s) => s.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replace(/đ/g, 'd')

/** Tìm theo tên không cần gõ dấu; tên bắt đầu bằng chữ đang gõ đứng trước. */
export function locUngDung(ds, chu) {
  const q = bo(chu.trim())
  if (!q) return ds
  const diem = (a) => {
    const t = bo(a.ten)
    return t.startsWith(q) ? 0 : t.split(/\s+/).some((x) => x.startsWith(q)) ? 1 : 2
  }
  return ds.filter((a) => bo(a.ten + ' ' + a.nhom).includes(q)).sort((a, b) => diem(a) - diem(b))
}
