/* Chọn nhiều tệp như Explorer. Trạng thái: { chon: Set đường dẫn, neo, tieu } với tieu là mục đang đứng. */
export const chuaChon = () => ({ chon: new Set(), neo: null, tieu: null })

const viTri = (ds, duong) => ds.findIndex((m) => m.duong === duong)
const khoang = (ds, a, b) => ds.slice(Math.min(a, b), Math.max(a, b) + 1).map((m) => m.duong)

export function chonMuc(tt, ds, i, { ctrl = false, shift = false } = {}) {
  const duong = ds[i]?.duong
  if (!duong) return tt
  if (shift) {
    const neo = Math.max(0, viTri(ds, tt.neo))
    return {
      chon: new Set([...(ctrl ? tt.chon : []), ...khoang(ds, neo, i)]),
      neo: ds[neo].duong,
      tieu: duong,
    }
  }
  if (!ctrl) return { chon: new Set([duong]), neo: duong, tieu: duong }
  const chon = new Set(tt.chon)
  if (!chon.delete(duong)) chon.add(duong)
  return { chon, neo: duong, tieu: duong }
}

export const chonHet = (tt, ds) => ({
  chon: new Set(ds.map((m) => m.duong)),
  neo: ds[0]?.duong ?? null,
  tieu: tt.tieu ?? ds[0]?.duong ?? null,
})

/** Danh sách vừa đổi: bỏ những gì không còn. */
export function giuLai(tt, ds) {
  const con = new Set(ds.map((m) => m.duong))
  const giu = (d) => (con.has(d) ? d : null)
  return { chon: new Set([...tt.chon].filter((d) => con.has(d))), neo: giu(tt.neo), tieu: giu(tt.tieu) }
}

/** Vị trí mới khi bấm phím đi; -1 khi không phải phím đi. */
export function buocToi(phim, i, tong, cot, hangMotTrang) {
  if (!tong) return -1
  const buoc = { ArrowRight: 1, ArrowLeft: -1, ArrowDown: cot, ArrowUp: -cot }
  buoc.PageDown = cot * hangMotTrang
  buoc.PageUp = -buoc.PageDown
  if (phim === 'Home') return 0
  if (phim === 'End') return tong - 1
  if (!(phim in buoc)) return -1
  if (i < 0) return 0
  const toi = i + buoc[phim]
  if (toi < 0) return phim === 'PageUp' ? i % cot : i
  if (toi < tong) return toi
  // hàng cuối thiếu ô thì xuống ô cuối, còn đang ở hàng cuối thì đứng yên
  return Math.floor(i / cot) < Math.floor((tong - 1) / cot) ? tong - 1 : i
}
