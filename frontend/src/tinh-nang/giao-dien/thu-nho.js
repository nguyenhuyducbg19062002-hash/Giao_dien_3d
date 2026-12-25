import { anhCanh } from '@/tinh-nang/hinh-nen/ve-canh.js'
import { bienTheCua } from './tra-cuu.js'

export function thuNho(g) {
  if (g.goi) return `/goi/${g.id}/${bienTheCua(g)}.jpg`
  return g.kieuTep ? `/tai-len/${g.id}/thu-nho.jpg` : anhCanh(g.id)
}

/** Dòng nhỏ dưới tên giao diện. */
export function moTa(g) {
  if (g.goi) return 'Mẫu của bạn, nguồn ' + g.nguon
  if (!g.kieuTep) return g.loai
  if (g.kieuTep === 'web') return 'Hình nền web'
  const kieu = g.kieuTep === 'video' ? 'Video' : g.dong ? 'Ảnh động' : 'Ảnh'
  return `${kieu} ${g.rong} × ${g.cao}`
}
