import { ref } from 'vue'
import { doc, gui, nghe } from '@/api.js'

/** Tệp và lối tắt thật trên Màn hình của Windows. */
export const tepManHinh = ref([])

export function theoDoiTepManHinh() {
  nghe('man-hinh-tep', (ds) => (tepManHinh.value = ds))
  doc('man-hinh/tep').then(
    (ds) => (tepManHinh.value = ds ?? []),
    () => {},
  )
}

export const anhTep = (t) =>
  `/api/tep/anh-nho?bieuTuong=1&duong=${encodeURIComponent(t.duong)}&v=${encodeURIComponent(t.sua)}`

/** Bấm đúp trên màn hình là đã muốn mở, nên không hỏi lại; cảnh báo SmartScreen của Windows vẫn còn. */
export const moTep = (t) => gui('tep/mo', { duong: t.duong, xacNhan: true })
