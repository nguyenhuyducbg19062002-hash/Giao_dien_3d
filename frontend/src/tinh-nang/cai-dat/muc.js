import { defineAsyncComponent } from 'vue'

const tai = (ham) => defineAsyncComponent(ham)

/* noi: tách riêng ở cuối thanh bên cho dễ thấy. */
export const MUC = [
  { id: 'bo-cuc', ten: 'Bố cục', hinh: 'layout-grid', trang: tai(() => import('./MucBoCuc.vue')) },
  { id: 'giao-dien', ten: 'Giao diện', hinh: 'palette', trang: tai(() => import('./MucGiaoDien.vue')) },
  { id: 'man-hinh-cho', ten: 'Màn hình chờ', hinh: 'lock', trang: tai(() => import('./MucManHinhCho.vue')) },
  { id: 'thong-bao', ten: 'Thông báo', hinh: 'bell', trang: tai(() => import('./MucThongBao.vue')) },
  {
    id: 'hai-man-hinh',
    ten: 'Hai màn hình',
    hinh: 'monitor',
    trang: tai(() => import('./MucHaiManHinh.vue')),
  },
  { id: 'khoi-dong', ten: 'Khởi động và pin', hinh: 'zap', trang: tai(() => import('./MucKhoiDong.vue')) },
  { id: 'ung-dung', ten: 'Ứng dụng', hinh: 'layers', trang: tai(() => import('./MucUngDung.vue')) },
  { id: 'windows', ten: 'Cài đặt Windows', hinh: 'settings', trang: tai(() => import('./MucWindows.vue')) },
  { id: 'doi-chieu', ten: 'Đối chiếu Windows', hinh: 'list', trang: tai(() => import('./MucDoiChieu.vue')) },
  { id: 'cap-nhat', ten: 'Cập nhật', hinh: 'download', trang: tai(() => import('./MucCapNhat.vue')) },
  {
    id: 've-windows',
    ten: 'Dùng giao diện Windows',
    hinh: 'rotate-ccw',
    noi: true,
    trang: tai(() => import('./MucVeWindows.vue')),
  },
]
