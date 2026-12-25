import { watchEffect } from 'vue'
import { gui } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'

/** Báo Java đặt chỗ cho thanh ứng dụng mỗi khi bố cục đổi. */
export function theoDoiBoCuc() {
  watchEffect(() => {
    const b = cauHinh.boCuc
    gui('cua-so/thanh', {
      mep: { trai: 'trai', phai: 'phai' }[b.dock] ?? 'duoi',
      lienMep: b.dock === 'thanh',
      co: b.co,
      tuAn: b.anDock,
      tuAnTren: b.anTren,
    })
  })
}
