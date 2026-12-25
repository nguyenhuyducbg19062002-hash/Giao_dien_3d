import { watchEffect } from 'vue'
import { gui } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { canChuToi, timGiaoDien } from './tra-cuu.js'

/** Đưa giao diện và bố cục đang chọn vào biến CSS của cửa sổ này, tự cập nhật khi đổi ở cửa sổ khác. */
export function theoDoiGiaoDien() {
  const goc = document.documentElement
  watchEffect(() => {
    const ui = timGiaoDien(cauHinh.giaoDien.ui)
    const nen = timGiaoDien(goc.dataset.trang === 'cho' ? cauHinh.giaoDien.cho : cauHinh.giaoDien.nen)
    goc.style.setProperty('--acc', ui.nhan)
    goc.style.setProperty('--at', ui.toi ? '#1c1836' : '#fff')
    goc.dataset.dark = ui.toi ? 1 : 0
    goc.dataset.ink = canChuToi(nen) ? 1 : 0
    const [nenTerminal, nhanTerminal] = timGiaoDien(cauHinh.giaoDien.term).terminal
    goc.style.setProperty('--tb', nenTerminal)
    goc.style.setProperty('--ta', nhanTerminal)
    const b = cauHinh.boCuc
    Object.assign(goc.dataset, { dock: b.dock, wid: b.wid, icon: b.icon, goc: cauHinh.manHinhCho.goc })
    goc.style.setProperty('--dz', b.co + 'px')
    if (goc.dataset.trang === 'nen') gui('cua-so/mau', { mau: ui.toi ? '#1c1836' : '#ffffff', toi: !!ui.toi })
  })
}
