import { gui } from '@/api.js'

/** Câu giải thích dùng ở nút nguồn và trong Cài đặt. */
export const VE_WINDOWS =
  'Thanh tác vụ và hình nền cũ của Windows trở lại ngay. Muốn quay lại Nhịp Ngày, bấm đúp biểu tượng Nhịp Ngày ở khay góc phải dưới màn hình, hoặc mở lại ứng dụng Nhịp Ngày.'
export const VE_THOAT =
  'Giao diện Windows trở lại như cũ. Khi Nhịp Ngày đã thoát, báo thức và nhắc lịch không reo cho tới khi bạn mở lại ứng dụng.'

export const dungGiaoDienWindows = () => gui('che-do', { nhipNgay: false })
export const thoatNhipNgay = () => gui('thoat')

const nguon = (viec) => () => gui('nguon', { viec })
const HAY_LUU = 'Các ứng dụng đang mở sẽ bị đóng. Hãy lưu việc đang làm trước.'

/* hoi: phải hỏi lại một lần trước khi làm. */
export const VIEC_NGUON = [
  { ten: 'Khóa máy', lam: nguon('khoa') },
  { ten: 'Ngủ', lam: nguon('ngu') },
  {
    ten: 'Ngủ đông',
    lam: nguon('ngu-dong'),
    hoi: 'Máy tắt hẳn nhưng nhớ các ứng dụng đang mở. Báo thức không reo khi máy ngủ đông.',
  },
  { ten: 'Đăng xuất', lam: nguon('dang-xuat'), hoi: HAY_LUU },
  { ten: 'Khởi động lại', lam: nguon('khoi-dong-lai'), hoi: HAY_LUU },
  { ten: 'Tắt máy', lam: nguon('tat'), hoi: HAY_LUU },
]
export const VIEC_NHIP_NGAY = [
  { ten: 'Dùng giao diện Windows', lam: dungGiaoDienWindows, hoi: VE_WINDOWS },
  { ten: 'Thoát Nhịp Ngày', lam: thoatNhipNgay, hoi: VE_THOAT },
]
