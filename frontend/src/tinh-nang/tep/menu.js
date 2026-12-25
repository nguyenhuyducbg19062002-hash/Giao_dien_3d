import { chayQuanTriDuoc, lamGiaoDienDuoc, laNhacChuong } from './loai-tep.js'
import { KHAY, RAC } from './duong-dan.js'

const NGAN = null

/** Các dòng của menu chuột phải: { viec, ten, hinh }, null là vạch ngăn. */
export function dongMenu(noi, chon, coGiDeDan) {
  const dan = coGiDeDan && { viec: 'dan', ten: 'Dán vào đây', hinh: 'inbox' }
  if (!chon.length) {
    if (noi === RAC) return [{ viec: 'mo-rac', ten: 'Mở Thùng rác của Windows', hinh: 'external-link' }]
    return gon([
      dan,
      noi !== KHAY && { viec: 'thu-muc-moi', ten: 'Thư mục mới', hinh: 'folder' },
      { viec: 'chon-het', ten: 'Chọn tất cả', hinh: 'layers' },
      { viec: 'tai-lai', ten: 'Tải lại', hinh: 'rotate-ccw' },
      NGAN,
      noi !== KHAY && { viec: 'explorer', ten: 'Mở bằng Windows', hinh: 'external-link' },
    ])
  }
  const mot = chon.length === 1 ? chon[0] : undefined
  if (noi === RAC)
    return gon([
      { viec: 'khoi-phuc', ten: 'Khôi phục', hinh: 'rotate-ccw' },
      mot && !mot.thuMuc && { viec: 'xem', ten: 'Xem nhanh', hinh: 'image' },
    ])
  return gon([
    mot && { viec: 'mo', ten: 'Mở', hinh: mot.thuMuc ? 'folder-open' : 'play' },
    mot && !mot.thuMuc && { viec: 'xem', ten: 'Xem nhanh', hinh: 'image' },
    mot &&
      chayQuanTriDuoc(mot) && { viec: 'quan-tri', ten: 'Chạy bằng quyền quản trị', hinh: 'shield-check' },
    mot && lamGiaoDienDuoc(mot) && { viec: 'giao-dien', ten: 'Đặt làm giao diện', hinh: 'palette' },
    mot && laNhacChuong(mot) && { viec: 'bao-thuc', ten: 'Dùng làm báo thức', hinh: 'alarm-clock' },
    NGAN,
    { viec: 'cat', ten: 'Cắt', hinh: 'scissors' },
    { viec: 'chep', ten: 'Chép', hinh: 'layers' },
    mot?.thuMuc && coGiDeDan && { viec: 'dan-vao', ten: 'Dán vào thư mục này', hinh: 'inbox' },
    noi === KHAY
      ? { viec: 'bo-khay', ten: 'Bỏ khỏi khay', hinh: 'x' }
      : { viec: 'vao-khay', ten: 'Cho vào khay tạm', hinh: 'inbox' },
    NGAN,
    mot && { viec: 'doi-ten', ten: 'Đổi tên', hinh: 'keyboard' },
    noi !== KHAY && { viec: 'xoa', ten: 'Xóa vào Thùng rác', hinh: 'trash-2' },
    mot && { viec: 'explorer', ten: 'Chỉ chỗ trong Windows', hinh: 'external-link' },
  ])
}

/** Bỏ dòng không dùng, bỏ vạch ngăn thừa ở đầu, cuối, và hai vạch liền nhau. */
function gon(ds) {
  const co = ds.filter((d) => d || d === NGAN)
  return co.filter((d, i) => d || (i > 0 && co[i - 1] && co.slice(i).some(Boolean)))
}
