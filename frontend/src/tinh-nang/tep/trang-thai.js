import { KHAY, RAC, gocChua } from './duong-dan.js'
import { coChu } from './loai-tep.js'

/** Chữ ở dòng chân và khi danh sách trống. */
export function trangThai(duyet, soChon) {
  const { ds, noi, chu, timSau, dangTim, dangTai, catBot, goc } = duyet
  const n = ds.value.length
  const dangDoi = dangTai.value || dangTim.value
  let trai = soChon > 1 ? 'Đã chọn ' + soChon + ' trong ' + n + ' mục' : n + ' mục'
  if (dangTim.value) trai += ', đang tìm trong thư mục con…'
  else if (timSau.value?.catBot) trai = 'Mới tìm được ' + n + ' mục, hãy gõ thêm chữ'
  else if (catBot.value) trai += ' đầu tiên, hãy tìm theo tên'
  const o = gocChua(
    noi.value,
    goc.value.filter((g) => g.tong > 0),
  )
  return { trai, phai: o ? o.ten + ' còn trống ' + coChu(o.trong) : '', trong: loiTrong() }

  function loiTrong() {
    if (dangDoi) return 'Đang đọc…'
    if (chu.value.trim()) return 'Không có tệp nào tên như vậy.'
    if (noi.value === KHAY) return 'Khay đang trống. Kéo tệp vào đây để giữ tạm.'
    if (noi.value === RAC) return 'Thùng rác đang trống.'
    return 'Thư mục này trống.'
  }
}
