import { watch } from 'vue'
import { gui } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { bienTheCua, timGiaoDien } from '@/tinh-nang/giao-dien/tra-cuu.js'
import { anhCanh } from '@/tinh-nang/hinh-nen/ve-canh.js'

const taiAnh = (src) =>
  new Promise((xong, loi) => {
    const a = new Image()
    a.onload = () => xong(a)
    a.onerror = loi
    a.src = src
  })

async function anhTinh(g) {
  if (!g.goi && !g.tep && !g.tepVao) return anhCanh(g.id, 1920, 1080, 0.92)
  const nguon = g.goi
    ? `/goi/${g.id}/${bienTheCua(g)}.jpg`
    : `/tai-len/${g.id}/${g.kieuTep === 'anh' ? g.tep : 'thu-nho.jpg'}`
  const a = await taiAnh(nguon)
  const c = Object.assign(document.createElement('canvas'), { width: 1920, height: 1080 })
  const s = Math.max(1920 / a.naturalWidth, 1080 / a.naturalHeight)
  const [w, h] = [a.naturalWidth * s, a.naturalHeight * s]
  c.getContext('2d').drawImage(a, (1920 - w) / 2, (1080 - h) / 2, w, h)
  return c.toDataURL('image/jpeg', 0.92)
}

/** Đặt ảnh tĩnh của giao diện làm hình nền Windows, để lúc app chưa mở màn hình vẫn đúng hình đó. */
export function guiHinhNenTinh() {
  watch(
    () => cauHinh.giaoDien.nen + JSON.stringify(cauHinh.giaoDien.bienThe),
    async () => {
      const anh = await anhTinh(timGiaoDien(cauHinh.giaoDien.nen))
      await gui('hinh-nen-tinh', { jpg: anh.slice(anh.indexOf(',') + 1) })
    },
    { immediate: true },
  )
}
