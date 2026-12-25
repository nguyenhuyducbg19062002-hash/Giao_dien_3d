import { LOAI_LICH } from './du-lieu.js'

/* Loại lạ (bản mới hơn ghi) hiện như lịch cá nhân, không làm trắng trang. */
const biet = (loai) => (LOAI_LICH[loai] ? loai : 'me')
export const loaiCua = (loai) => LOAI_LICH[biet(loai)]
/** Màu theo bảng màu lịch đang dùng (kieu/mau.css), đậm nhạt hợp nền hơn màu gốc trong LOAI_LICH. */
export const mauLoai = (loai) => `var(--m-${biet(loai)})`
