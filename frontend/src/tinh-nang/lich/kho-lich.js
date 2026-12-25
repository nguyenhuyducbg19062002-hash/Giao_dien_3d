import { computed, shallowReactive, shallowRef } from 'vue'
import { cauHinh, dat } from '@/chung/cau-hinh.js'

const NGUNG_GO = 500

/* Bản mới nhất chưa ghi xong. Java báo lại cả bản cũ vừa ghi, nên lúc đang ghi phải đọc ở đây. */
const dangGhi = shallowRef(null)
const dangGo = shallowReactive(new Map())
const daCo = computed(() => dangGhi.value ?? cauHinh.lich)
let henGhi = 0
let baoLoi = () => {}

/** Danh sách lịch, đã gồm chữ đang gõ chưa lưu. */
export const dsLich = computed(() => {
  if (!dangGo.size) return daCo.value
  return daCo.value.map((l) => [...dangGo.values()].reduce((x, g) => (g.id === l.id ? g.ham(x) : x), l))
})

export const khiLoiLuu = (ham) => (baoLoi = ham)

/** Ghi lần lượt; đổi nhiều lần trong lúc chờ thì chỉ ghi bản cuối. */
export async function ghi(ds) {
  const coNguoiGhi = dangGhi.value !== null
  dangGhi.value = ds
  if (coNguoiGhi) return
  try {
    let ban
    do {
      ban = dangGhi.value
      await dat('lich', ban)
    } while (dangGhi.value !== ban)
  } catch {
    cauHinh.lich = dangGhi.value
    baoLoi()
  } finally {
    dangGhi.value = null
  }
}

/** Lưu ngay chữ đang gõ dở. Gọi trước mọi việc đổi danh sách hay đổi chỗ đang xem. */
export function ghiNgay() {
  clearTimeout(henGhi)
  if (!dangGo.size) return
  const ds = dsLich.value
  dangGo.clear()
  ghi(ds)
}

/** Đang gõ một ô: hiện ngay trên lịch, ngừng gõ mới ghi. */
export function go(id, o, ham) {
  dangGo.set(id + ':' + o, { id, ham })
  clearTimeout(henGhi)
  henGhi = setTimeout(ghiNgay, NGUNG_GO)
}

export function sua(id, ham) {
  ghiNgay()
  ghi(daCo.value.flatMap((l) => (l.id === id ? ham(l) : l)))
}
export function them(...moi) {
  ghiNgay()
  ghi([...daCo.value, ...moi])
}
export function bo(...id) {
  ghiNgay()
  ghi(daCo.value.filter((l) => !id.includes(l.id)))
}
