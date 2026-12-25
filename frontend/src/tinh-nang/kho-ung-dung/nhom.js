import { NHOM } from '@/chung/ung-dung.js'

/** Chia danh sách theo thứ tự nhóm, bỏ nhóm trống. Nhóm lạ (cấu hình cũ) vào Khác. */
export function chiaNhom(ds) {
  const ra = new Map(NHOM.map((ten) => [ten, []]))
  for (const a of ds) (ra.get(a.nhom) ?? ra.get('Khác')).push(a)
  return [...ra].filter(([, d]) => d.length).map(([ten, d]) => ({ ten, ds: d }))
}
