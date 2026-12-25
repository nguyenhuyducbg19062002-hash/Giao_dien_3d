import { shallowRef } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { coTrongNgay, gio } from './du-lieu.js'
import { datDai } from './keo-gio.js'
import { bo, dsLich, ghi, khiLoiLuu, sua, them } from './kho-lich.js'
import * as lap from './lap-lai.js'
import { lichMau } from './lich-mau.js'
import { anLoai, chonLan, boChon, cuonToi, homNay, lichCua, ngayHien, phutNay, vuaTao } from './trang-thai.js'

const HIEN_BAO = 6000
const maMoi = () => crypto.randomUUID()

/** Dòng báo nhỏ phía dưới: { chu, nut, lam }. */
export const thongBao = shallowRef(null)
let henTat = 0
export function bao(chu, nut, lam) {
  clearTimeout(henTat)
  thongBao.value = { chu, nut, lam }
  henTat = setTimeout(tatBao, HIEN_BAO)
}
export const tatBao = () => (thongBao.value = null)
const loiLuu = () => bao('Chưa lưu được lịch', 'Thử lại', () => ghi(dsLich.value))
khiLoiLuu(loiLuu)
const datViec = (ds) =>
  dat('viecChuaXep', ds).catch(() => bao('Chưa lưu được việc', 'Thử lại', () => datViec(cauHinh.viecChuaXep)))

/** Câu hỏi chỉ ngày này hay tất cả: { cau, nutMot, mot, tatCa, dong }. */
export const cauHoi = shallowRef(null)
export function traLoi(cach) {
  const h = cauHoi.value
  cauHoi.value = null
  h?.[cach]?.()
  h?.dong?.()
}

export function taoLich(ngay, khoang, phan) {
  const l = { id: maMoi(), ngay, ...khoang, loai: 'me', ten: 'Lịch mới', ghiChu: '', viec: [], baiTap: [] }
  Object.assign(l, { lap: 'khong', boQua: [], xong: {} }, phan)
  anLoai.delete(l.loai)
  them(l)
  chonLan(l.id, ngay)
  if (!phan) vuaTao.value = l.id
  return l
}

/** Nút Thêm: giờ trống đầu tiên trong ngày, hôm nay thì tính từ bây giờ. */
export function themVaoGioTrong() {
  const ngay = ngayHien.value.includes(homNay.value) ? homNay.value : ngayHien.value[0]
  let bd = ngay === homNay.value ? Math.ceil(phutNay.value / 30) * 30 : 480
  for (const l of lichCua(ngay)) if (l.bd < bd + 60 && l.kt > bd) bd = l.kt
  cuonToi(taoLich(ngay, datDai(bd, 60)).bd)
}

/** Đổi giờ hoặc ngày của một lần. dong: chạy khi người dùng đã trả lời hoặc không cần hỏi. */
export function doiCho(l, ngay, moi, dong) {
  if (moi.ngay === ngay && moi.bd === l.bd && moi.kt === l.kt) {
    chonLan(l.id, ngay)
    return dong?.()
  }
  const tatCa = () => {
    sua(l.id, (x) => lap.doiTatCa(x, ngay, moi))
    chonLan(l.id, l.lap === 'ngay' ? ngay : moi.ngay)
  }
  if (!lap.laLap(l)) {
    tatCa()
    return dong?.()
  }
  chonLan(l.id, ngay)
  cauHoi.value = {
    cau: `“${l.ten}” là lịch lặp lại. Đổi sang ${gio(moi.bd)} – ${gio(moi.kt)} cho:`,
    mot() {
      const id = maMoi()
      sua(l.id, (x) => lap.tachMotNgay(x, ngay, moi, id))
      chonLan(id, moi.ngay)
    },
    tatCa: lap.doiTatCaDuoc(l, ngay, moi) ? tatCa : null,
    dong,
  }
}

export function doiKieuLap(l, ngay, kieu) {
  const moi = lap.doiLap(l, kieu, ngay)
  sua(l.id, (x) => lap.doiLap(x, kieu, ngay))
  if (!coTrongNgay(moi, ngay)) chonLan(l.id, lap.lanToi(moi, ngay) ?? moi.ngay)
}

export function doiLoai(l, loai) {
  anLoai.delete(loai)
  sua(l.id, (x) => ({ ...x, loai }))
}

export function xoaLich(l, ngay) {
  const tatCa = () => {
    bo(l.id)
    boChon()
    bao(`Đã xóa “${l.ten}”`, 'Hoàn tác', () => {
      them(l)
      chonLan(l.id, ngay)
    })
  }
  if (!lap.laLap(l)) return tatCa()
  cauHoi.value = {
    cau: `“${l.ten}” là lịch lặp lại. Xóa:`,
    mot() {
      const daXong = l.xong?.[ngay]
      sua(l.id, (x) => lap.boMotNgay(x, ngay))
      boChon()
      bao(`Đã xóa “${l.ten}” của ngày này`, 'Hoàn tác', () => {
        sua(l.id, (x) => ({
          ...x,
          boQua: x.boQua.filter((n) => n !== ngay),
          xong: daXong ? { ...x.xong, [ngay]: daXong } : x.xong,
        }))
        chonLan(l.id, ngay)
      })
    },
    tatCa,
  }
}

export function themMau(ngay) {
  const ds = lichMau(ngay, maMoi)
  anLoai.clear()
  them(...ds)
  cuonToi(ds[0].bd)
  bao(`Đã thêm ${ds.length} lịch mẫu`, 'Hoàn tác', () => bo(...ds.map((l) => l.id)))
}

/** Mở từ nơi khác (màn hình chính, nhắc giờ): lần gần nhất tính từ hôm nay. */
export function moTheoMa(id) {
  const l = dsLich.value.find((x) => x.id === id)
  if (!l) return
  anLoai.delete(l.loai)
  chonLan(id, lap.lanToi(l, homNay.value) ?? l.ngay)
  cuonToi(l.bd)
}

export const themViecChuaXep = (viec) => datViec([...cauHinh.viecChuaXep, { id: maMoi(), ...viec }])
export const boViecChuaXep = (id) => datViec(cauHinh.viecChuaXep.filter((v) => v.id !== id))
export function xepViec(viec, ngay, khoang) {
  taoLich(ngay, khoang, { ten: viec.ten, loai: viec.loai })
  boViecChuaXep(viec.id)
}
