const MOT = 1 / 3

/* Mỗi ô: [x, y, rộng, cao], phần của vùng làm việc. */
export const KIEU = [
  {
    ten: 'Hai nửa',
    o: [
      [0, 0, 0.5, 1],
      [0.5, 0, 0.5, 1],
    ],
  },
  {
    ten: 'Một rộng, một hẹp',
    o: [
      [0, 0, 0.65, 1],
      [0.65, 0, 0.35, 1],
    ],
  },
  {
    ten: 'Ba cột',
    o: [
      [0, 0, MOT, 1],
      [MOT, 0, MOT, 1],
      [2 * MOT, 0, MOT, 1],
    ],
  },
  {
    ten: 'Một lớn, hai nhỏ',
    o: [
      [0, 0, 0.55, 1],
      [0.55, 0, 0.45, 0.5],
      [0.55, 0.5, 0.45, 0.5],
    ],
  },
  {
    ten: 'Giữa rộng',
    o: [
      [0, 0, 0.25, 1],
      [0.25, 0, 0.5, 1],
      [0.75, 0, 0.25, 1],
    ],
  },
  {
    ten: 'Bốn góc',
    o: [
      [0, 0, 0.5, 0.5],
      [0.5, 0, 0.5, 0.5],
      [0, 0.5, 0.5, 0.5],
      [0.5, 0.5, 0.5, 0.5],
    ],
  },
].map((k) => ({ ...k, o: k.o.map(([x, y, w, h]) => ({ x, y, w, h })) }))

/* Một mục đặt vào ô: { ungDung, tay, ten, anh }. Có tay: đúng cửa sổ đang mở đó. */
const trung = (a, b) =>
  !!a && !!b && (a.tay && b.tay ? a.tay === b.tay : !!a.ungDung && a.ungDung === b.ungDung)

/** Điền đủ so ô: giữ ô đã chọn (null là cố ý để trống), ô chưa chọn lấy cửa sổ đang mở. */
export function dienO(daChon, so, cuaSo) {
  const giu = daChon.slice(0, so)
  const cho = [...cuaSo]
    .sort((a, b) => b.dangDung - a.dangDung || a.thuNho - b.thuNho)
    .filter((c) => !giu.some((d) => trung(c, d)))
  return Array.from({ length: so }, (_, i) => (giu[i] === undefined ? (cho.shift() ?? null) : giu[i]))
}

/** Đặt một mục vào ô i. Mục đó đang ở ô khác thì hai ô đổi chỗ cho nhau. */
export function datO(o, i, muc) {
  const cu = o[i]
  return o.map((x, k) => (k === i ? muc : trung(x, muc) ? cu : x))
}

/** Dạng gửi POST chia/xep; ô trống thì bỏ. */
export const thanhLenh = (kieu, o) =>
  kieu.o.flatMap((c, i) => {
    if (!o[i]) return []
    return [{ ...(o[i].tay ? { tay: o[i].tay } : { ungDung: o[i].ungDung }), ...c }]
  })

/** Tạo bộ để lưu. Bộ chỉ nhớ được ứng dụng, không nhớ được một cửa sổ cụ thể. */
export function taoBo(ten, kieu, o) {
  const co = o.map((m, i) => m && { ungDung: m.ungDung, ten: m.ten, ...kieu.o[i] }).filter(Boolean)
  if (!ten.trim()) return { loi: 'Hãy đặt tên cho bộ này.' }
  if (!co.length) return { loi: 'Hãy chọn ít nhất một ứng dụng.' }
  const la = co.find((m) => !m.ungDung)
  if (la) return { loi: `Không lưu được “${la.ten}” vào bộ. Hãy chọn ứng dụng khác cho ô đó.` }
  if (new Set(co.map((m) => m.ungDung)).size < co.length)
    return { loi: 'Khi lưu bộ, mỗi ô cần một ứng dụng khác nhau.' }
  return {
    bo: {
      id: 'bo' + Date.now(),
      ten: ten.trim(),
      o: co.map(({ ungDung, x, y, w, h }) => ({ ungDung, x, y, w, h })),
    },
  }
}
