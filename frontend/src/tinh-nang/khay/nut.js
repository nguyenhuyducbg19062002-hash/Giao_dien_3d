/* 14 nút nhanh. Windows không cho ứng dụng khác bật tắt phần lớn các mục này, nên nút mở đúng trang Cài đặt
   và không hiện trạng thái. Chỉ nút có 'bat' là app đọc và đổi được thật. */
const HINH_MANG = { day: 'ethernet-port', wifi: 'wifi', khong: 'globe' }

const lienKet = (id, hinh, ten, trang) => ({ id, hinh, ten, lienKet: 'ms-settings:' + trang })

export function nutNhanh(may, cauHinh) {
  return [
    {
      id: 'mang',
      hinh: HINH_MANG[may?.mang] ?? 'globe',
      ten: may?.mang === 'khong' ? 'Không có mạng' : (may?.tenMang ?? 'Mạng'),
      sang: !!may && may.mang !== 'khong',
      con: 'mang',
    },
    lienKet('bluetooth', 'bluetooth', 'Bluetooth', 'bluetooth'),
    lienKet('may-bay', 'plane', 'Máy bay', 'network-airplanemode'),
    { id: 'dem', hinh: 'moon', ten: 'Ánh sáng đêm', bat: cauHinh.anhSangDem },
    lienKet('tiet-kiem', 'leaf', 'Tiết kiệm pin', 'batterysaver'),
    { id: 'im-lang', hinh: 'bell-off', ten: 'Không làm phiền', bat: cauHinh.thongBao.imLang },
    lienKet('chieu', 'projector', 'Chiếu màn hình', 'display'),
    lienKet('phat-song', 'router', 'Điểm phát sóng', 'network-mobilehotspot'),
    lienKet('chia-se', 'share-2', 'Chia sẻ lân cận', 'crossdevice'),
    lienKet('truyen', 'cast', 'Truyền không dây', 'display'),
    lienKet('phu-de', 'captions', 'Phụ đề trực tiếp', 'easeofaccess-closedcaptioning'),
    { id: 'tro-nang', hinh: 'accessibility', ten: 'Trợ năng', con: 'tro-nang' },
    ...(may?.boGo ? [lienKet('bo-go', 'keyboard', 'Bộ gõ ' + may.boGo, 'regionlanguage')] : []),
    { id: 'chup', hinh: 'scissors', ten: 'Chụp màn hình', lienKet: 'ms-screenclip:' },
  ]
}

export const TRO_NANG = [
  ['Kính lúp', 'easeofaccess-magnifier'],
  ['Trình đọc màn hình', 'easeofaccess-narrator'],
  ['Bộ lọc màu', 'easeofaccess-colorfilter'],
  ['Bàn phím ảo', 'easeofaccess-keyboard'],
  ['Nhập bằng giọng nói', 'easeofaccess-speechrecognition'],
]
