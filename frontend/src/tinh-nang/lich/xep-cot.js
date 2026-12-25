/* Khối thấp nhất trên lưới cao bằng chừng này phút, nên lịch ngắn vẫn chiếm chỗ của nó khi chia cột. */
const NHIN_THAY = 24

/** Lịch trùng giờ đứng cạnh nhau. ds đã xếp theo giờ. Ra [{ lich, cot, soCot }]. */
export function xepCot(ds) {
  const ra = []
  let nhom = []
  let hetNhom = -1
  const chot = () => {
    const soCot = Math.max(0, ...nhom.map((o) => o.cot + 1))
    ra.push(...nhom.map((o) => ({ lich: o.lich, cot: o.cot, soCot })))
    nhom = []
  }
  for (const lich of ds) {
    const het = Math.max(lich.kt, lich.bd + NHIN_THAY)
    if (lich.bd >= hetNhom) chot()
    let cot = 0
    while (nhom.some((o) => o.cot === cot && o.het > lich.bd)) cot++
    nhom.push({ lich, cot, het })
    hetNhom = Math.max(...nhom.map((o) => o.het))
  }
  chot()
  return ra
}
