import { computed, reactive, ref, shallowRef } from 'vue'
import { bayGio } from '@/chung/dong-ho.js'
import { coTrongNgay, congNgay, lichTrongNgay, maNgay, phutHienTai } from './du-lieu.js'
import { dsLich, ghiNgay } from './kho-lich.js'
import { tuanCua } from './lich-thang.js'

/* Đang xem gì trong cửa sổ Lịch. Dữ liệu lịch ở kho-lich.js. */
export const homNay = computed(() => maNgay(bayGio.value))
export const phutNay = computed(() => phutHienTai(bayGio.value))
export const namNay = computed(() => bayGio.value.getFullYear())

export const cheDo = ref('ngay')
export const ngayXem = ref(maNgay(new Date()))
export const ngayHien = computed(() => (cheDo.value === 'tuan' ? tuanCua(ngayXem.value) : [ngayXem.value]))
export const anLoai = reactive(new Set())
export const lichCua = (ngay) => lichTrongNgay(dsLich.value, ngay).filter((l) => !anLoai.has(l.loai))

/* Lần đang chọn: { id, ngay }. Lịch lặp có nhiều lần nên phải nhớ cả ngày. */
const chon = shallowRef(null)
export const dangChon = computed(() => {
  const l = chon.value && dsLich.value.find((x) => x.id === chon.value.id)
  return l && coTrongNgay(l, chon.value.ngay) ? { l, ngay: chon.value.ngay } : null
})
/** Mã lịch vừa tạo, để con trỏ vào sẵn ô tên. */
export const vuaTao = ref(null)
/** Phút cần cuộn tới; đối tượng mới mỗi lần để cuộn lại được cùng một giờ. */
export const cuonDen = shallowRef(null)
export const cuonToi = (phut) => (cuonDen.value = { phut })
/** Ngăn lịch tháng khi cửa sổ hẹp. */
export const moNgan = ref(false)

export function chonLan(id, ngay) {
  ghiNgay()
  vuaTao.value = null
  chon.value = { id, ngay }
  if (!ngayHien.value.includes(ngay)) ngayXem.value = ngay
}
export function boChon() {
  ghiNgay()
  chon.value = null
}
export function toiNgay(ngay) {
  ngayXem.value = ngay
  moNgan.value = false
  if (chon.value && !ngayHien.value.includes(chon.value.ngay)) boChon()
}
export const luiToi = (huong) => toiNgay(congNgay(ngayXem.value, huong * (cheDo.value === 'tuan' ? 7 : 1)))
export function doiCheDo(kieu) {
  cheDo.value = kieu
  toiNgay(chon.value?.ngay ?? ngayXem.value)
}
export const batLoai = (loai) => anLoai.delete(loai) || anLoai.add(loai)
