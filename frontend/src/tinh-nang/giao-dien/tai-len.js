import { ref } from 'vue'
import { gui, guiTep } from '@/api.js'
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import { chiaLanGui, quaLon, tenDep } from './chon-tep.js'
import { xemTep } from './xem-tep.js'

const KHONG_DUNG =
  'Tệp này chưa dùng được. Hãy thử PNG, JPG, WebP, GIF, MP4, WebM hoặc gói .zip có tệp index.html.'
const PHAN = ['nen', 'cho', 'ui', 'term']

export const dangThem = ref(false)

async function guiMotLan(lan) {
  if (quaLon(lan)) throw new Error('Tệp quá lớn, mỗi giao diện tối đa 2 GB')
  if (lan.kieu === 'zip') return (await guiTep('tai-len/zip', { ten: lan.ten }, lan.tep[0].tep)).muc
  const { id } = await gui('tai-len/moi', { ten: lan.ten })
  try {
    for (const x of lan.tep) await guiTep('tai-len/tep', { id, ten: x.duong }, x.tep)
    return (await gui('tai-len/xong', { id })).muc
  } catch (e) {
    await gui('tai-len/xoa', { id }).catch(() => {})
    throw e
  }
}

async function thanhGiaoDien(muc) {
  try {
    const { rong, cao, thuNho, mau } = await xemTep(muc)
    await guiTep('tai-len/tep', { id: muc.id, ten: 'thu-nho.jpg' }, thuNho)
    return {
      id: muc.id,
      ten: tenDep(muc.ten),
      loai: 'Của bạn',
      hinh: 'image',
      dang: 'muot',
      net: '#fff',
      toi: false,
      lich: 'troi',
      ...mau,
      kieuTep: muc.kieu,
      ...(muc.kieu === 'web' ? { tepVao: muc.tepVao } : { tep: muc.tep, dong: !!muc.dong, rong, cao }),
    }
  } catch {
    await gui('tai-len/xoa', { id: muc.id }).catch(() => {})
    throw new Error(
      muc.kieu === 'video'
        ? 'Máy chưa đọc được kiểu nén của video này. Hãy đổi sang WebM rồi thử lại.'
        : KHONG_DUNG,
    )
  }
}

/** Trả về { moi: [giao diện], chu: câu báo cho người dùng }. */
async function them(cacLan, bo = []) {
  if (dangThem.value) return { moi: [], chu: 'Đang thêm giao diện trước, chờ một chút nhé' }
  dangThem.value = true
  const moi = []
  const hong = [...bo]
  let loi = KHONG_DUNG
  try {
    for (const { ten, chay } of cacLan) {
      try {
        for (const muc of await chay()) {
          try {
            moi.push(await thanhGiaoDien(muc))
          } catch (e) {
            loi = e.message
            hong.push(muc.ten)
          }
        }
      } catch (e) {
        loi = e.message
        hong.push(ten)
      }
    }
    if (!moi.length) return { moi, chu: hong.length > 1 ? 'Không dùng được tệp nào. ' + loi : loi }
    await dat('giaoDienTaiLen', [...cauHinh.giaoDienTaiLen, ...moi])
  } finally {
    dangThem.value = false
  }
  const xong = moi.length > 1 ? `Đã thêm ${moi.length} giao diện` : 'Đã thêm ' + moi[0].ten
  return { moi, chu: xong + (hong.length ? `, bỏ qua ${hong.length} tệp không mở được` : '') }
}

export function themTep(ds) {
  const { lan, bo } = chiaLanGui(ds)
  return them(
    lan.map((l) => ({ ten: l.ten, chay: () => guiMotLan(l) })),
    bo,
  )
}

/** Tệp hoặc thư mục đã có đường dẫn trên máy, ví dụ chọn từ cửa sổ Tệp. */
export const themTuMay = (duong) =>
  them([{ ten: duong, chay: async () => (await gui('tai-len/tu-may', { duong })).muc }])

export const suaGiaoDien = (id, thayDoi) =>
  dat(
    'giaoDienTaiLen',
    cauHinh.giaoDienTaiLen.map((g) => (g.id === id ? { ...g, ...thayDoi } : g)),
  )

/** Phần nào đang dùng giao diện này thì về Hoàng hôn trước, để không cửa sổ nào còn giữ tệp khi Java xóa. */
export async function xoaGiaoDien(id) {
  const dangDung = PHAN.filter((p) => cauHinh.giaoDien[p] === id)
  if (dangDung.length) await dat('giaoDien', Object.fromEntries(dangDung.map((p) => [p, 'hoanghon'])))
  await dat(
    'giaoDienTaiLen',
    cauHinh.giaoDienTaiLen.filter((g) => g.id !== id),
  )
  await gui('tai-len/xoa', { id })
}
