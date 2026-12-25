import { nextTick, ref } from 'vue'

/** Ô được chọn tiếp theo khi bấm mũi tên. o: tâm từng ô { x, y }, theo thứ tự hiện trên màn hình. */
export function oKeTiep(o, i, phim) {
  if (!o.length) return -1
  if (i < 0 || i >= o.length) return 0
  if (phim === 'ArrowRight') return Math.min(o.length - 1, i + 1)
  if (phim === 'ArrowLeft') return Math.max(0, i - 1)
  const huong = phim === 'ArrowDown' ? 1 : -1
  let tot = i
  let itNhat = Infinity
  o.forEach((v, k) => {
    const doc = (v.y - o[i].y) * huong
    if (doc < 4) return
    const xa = doc + 2 * Math.abs(v.x - o[i].x)
    if (xa < itNhat) [tot, itNhat] = [k, xa]
  })
  return tot
}

/** Chọn ô bằng mũi tên và Enter trong khi con trỏ vẫn ở ô tìm. Mỗi ô có thuộc tính data-o. */
export function dungChonPhim({ khung, ds, mo }) {
  const chon = ref(-1)
  const cacO = () => [...khung.value.querySelectorAll('[data-o]')]

  /** Trả true nếu đã xử lý phím này. */
  function phim(e) {
    if (e.isComposing) return false
    if (e.key === 'Enter' && ds.value[chon.value]) {
      mo(ds.value[chon.value])
      return true
    }
    if (!['ArrowRight', 'ArrowLeft', 'ArrowDown', 'ArrowUp'].includes(e.key)) return false
    const tam = cacO().map((n) => {
      const r = n.getBoundingClientRect()
      return { x: r.left + r.width / 2, y: r.top + r.height / 2 }
    })
    chon.value = oKeTiep(tam, chon.value, e.key)
    nextTick(() => cacO()[chon.value]?.scrollIntoView({ block: 'nearest' }))
    return true
  }
  return { chon, phim }
}
