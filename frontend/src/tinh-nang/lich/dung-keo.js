import { computed, shallowRef } from 'vue'
import { cauHoi, doiCho, taoLich, xepViec } from './hanh-dong.js'
import { buocCuon, cotTai, daDiChuyen, datDai, khoangKhiBam, phutTai, tinhKhoang } from './keo-gio.js'
import { ghiNgay } from './kho-lich.js'
import { chonLan } from './trang-thai.js'

/** Đang kéo gì, để lưới vẽ: { kieu, ngay, bd, kt, lich, ngayGoc, viec, x, y }. ngay null: đang ở ngoài lưới. */
export const keo = shallowRef(null)
export const kieuKeo = computed(() => keo.value?.kieu ?? null)

/* luoi: { cuon: phần tử cuộn, cot: () => [{ ngay, el }] } do LuoiGio đăng ký. */
let luoi = null
let tay = null
let nhip = 0
export const dangKyLuoi = (l) => (luoi = l)

const oTrong = (h, x, y) => x >= h.left && x <= h.right && y >= h.top && y <= h.bottom

/** kieu: 'moi' | 'dau' | 'cuoi' | 'doi' | 'viec' (từ hộp chưa xếp giờ). */
export function batDau(v, { kieu, ngay = null, lich = null, viec = null }) {
  if (v.button || cauHoi.value || !luoi) return
  huy()
  ghiNgay()
  document.activeElement?.blur()
  const cot = luoi.cot().find((c) => c.ngay === ngay)
  const phut0 = cot ? phutTai(v.clientY, cot.el.getBoundingClientRect().top) : 0
  tay = { kieu, ngay, lich, viec, phut0, ma: v.pointerId, x0: v.clientX, y0: v.clientY }
  Object.assign(tay, { x: v.clientX, y: v.clientY, daKeo: false })
  window.addEventListener('pointermove', diChuyen)
  window.addEventListener('pointerup', tha)
  window.addEventListener('pointercancel', huy)
  window.addEventListener('blur', huy)
  window.addEventListener('keydown', phim, true)
}

function diChuyen(v) {
  if (v.pointerId !== tay.ma) return
  if (!v.buttons) return huy()
  Object.assign(tay, { x: v.clientX, y: v.clientY })
  if (!tay.daKeo) {
    if (!daDiChuyen(tay.x - tay.x0, tay.y - tay.y0)) return
    tay.daKeo = true
    luoi.cuon.setPointerCapture(tay.ma)
    nhip = setInterval(cuonMep, 16)
  }
  veLai()
}

/** Tính lại theo chỗ con trỏ; gọi cả khi lưới cuộn mà tay đứng yên. */
export function veLai() {
  if (!tay?.daKeo) return
  const { kieu, ngay, lich, viec, phut0, x, y } = tay
  const ds = luoi.cot()
  const khung = ds.map((c) => c.el.getBoundingClientRect())
  const phut = phutTai(y, khung[0].top)
  const chung = { kieu, lich, viec, ngayGoc: ngay, x, y }
  if (kieu === 'viec') {
    const trong = oTrong(luoi.cuon.getBoundingClientRect(), x, y)
    keo.value = { ...chung, ...datDai(phut, viec.phut), ngay: trong ? ds[cotO(x, khung)].ngay : null }
    return
  }
  const khoang = tinhKhoang(kieu, { phut0, phut, bd: lich?.bd, kt: lich?.kt })
  keo.value = { ...chung, ...khoang, ngay: kieu === 'doi' ? ds[cotO(x, khung)].ngay : ngay }
}
const cotO = (x, khung) =>
  cotTai(
    x,
    khung.map((h) => ({ trai: h.left, phai: h.right })),
  )

function cuonMep() {
  const h = luoi.cuon.getBoundingClientRect()
  if (tay.kieu === 'viec' && (tay.x < h.left || tay.x > h.right)) return
  const d = buocCuon(tay.y, h.top, h.bottom)
  if (!d) return
  luoi.cuon.scrollTop += d
  veLai()
}

function thaTay() {
  clearInterval(nhip)
  window.removeEventListener('pointermove', diChuyen)
  window.removeEventListener('pointerup', tha)
  window.removeEventListener('pointercancel', huy)
  window.removeEventListener('blur', huy)
  window.removeEventListener('keydown', phim, true)
  const t = tay
  tay = null
  return t
}
export function huy() {
  if (!tay) return
  thaTay()
  keo.value = null
}
function phim(v) {
  if (v.key !== 'Escape') return
  v.stopPropagation()
  v.preventDefault()
  huy()
}

function tha(v) {
  if (v.pointerId !== tay.ma) return
  const { kieu, ngay, lich, viec, phut0, daKeo } = thaTay()
  if (!daKeo) {
    if (kieu === 'moi') taoLich(ngay, khoangKhiBam(phut0))
    else if (lich) chonLan(lich.id, ngay)
    return
  }
  const k = keo.value
  const cho = { bd: k.bd, kt: k.kt }
  const xong = () => (keo.value = null)
  if (lich) return doiCho(lich, ngay, { ngay: k.ngay, ...cho }, xong)
  xong()
  if (kieu === 'moi') taoLich(ngay, cho)
  else if (k.ngay) xepViec(viec, k.ngay, cho)
}
