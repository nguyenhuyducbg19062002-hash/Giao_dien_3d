import { doc, nghe } from '@/api.js'

/** Nhận tham số khi cửa sổ được mở, cả lần mở đầu (trang chưa kịp nghe) lẫn các lần sau. */
export function nhanThamSo(ten, ham) {
  nghe('mo', (v) => v && ham(v))
  doc('cua-so/tham-so?ten=' + ten).then((v) => v && ham(v))
}
