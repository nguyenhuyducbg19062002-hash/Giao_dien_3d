import { bienTheCua } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { anhCanh } from '@/tinh-nang/hinh-nen/ve-canh.js'

/** Ảnh thu nhỏ của một giao diện: cảnh vẽ, gói web có sẵn hoặc bản tải lên. */
export function anhNho(g) {
  if (g.goi) return `/goi/${g.id}/${bienTheCua(g)}.jpg`
  if (g.tep || g.tepVao) return `/tai-len/${g.id}/${g.kieuTep === 'anh' ? g.tep : 'thu-nho.jpg'}`
  return anhCanh(g.id)
}
