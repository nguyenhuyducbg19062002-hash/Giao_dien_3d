import { reactive } from 'vue'

const NGUONG_KEO = 7
const NGUONG_BO = 80

/**
 * Danh sách ghim mới sau khi kéo. hien: thứ tự các ô đang thấy, đã bỏ id nếu kéo ra ngoài.
 * Ứng dụng ghim mà đang không thấy (danh sách chưa tải xong, đã gỡ) được giữ lại ở cuối.
 */
export const ghepThuTu = (cu, hien, id) => [...hien, ...cu.filter((x) => x !== id && !hien.includes(x))]

/* Kéo biểu tượng để đổi chỗ, kéo ra khỏi thanh để bỏ ghim.
   chieu(): { doc: thanh nằm dọc, huong: -1 | 1 phía rời thanh }. */
export function dungKeoDock({ layDs, chieu, xong }) {
  const keo = reactive({ id: null, dx: 0, dy: 0, ra: false, lech: {} })
  let chanBam = false

  function batDau(e, id, thanh) {
    if (e.button) return
    const { doc, huong } = chieu()
    const goc = layDs()
    const tam = [...thanh.querySelectorAll('[data-ghim]')].map((n) => {
      const r = n.getBoundingClientRect()
      return { id: n.dataset.ghim, x: doc ? r.top + r.height / 2 : r.left + r.width / 2 }
    })
    const buoc = tam[1] ? tam[1].x - tam[0].x : 62
    let ds = goc
    const di = (v) => {
      const dx = v.clientX - e.clientX
      const dy = v.clientY - e.clientY
      if (!keo.id && Math.hypot(dx, dy) < NGUONG_KEO) return
      const ra = (doc ? dx : dy) * huong > NGUONG_BO
      const khac = tam.filter((t) => t.id !== id)
      ds = khac.map((t) => t.id)
      if (!ra) ds.splice(khac.filter((t) => t.x < (doc ? v.clientY : v.clientX)).length, 0, id)
      const lech = {}
      goc.forEach((x, i) => x !== id && ds.includes(x) && (lech[x] = (ds.indexOf(x) - i) * buoc))
      Object.assign(keo, { id, dx, dy, ra, lech })
    }
    const het = (v) => {
      removeEventListener('pointermove', di)
      removeEventListener('pointerup', het)
      removeEventListener('pointercancel', het)
      if (keo.id) {
        chanBam = true
        setTimeout(() => (chanBam = false))
        if (v.type === 'pointerup') xong(ds, id)
      }
      Object.assign(keo, { id: null, dx: 0, dy: 0, ra: false, lech: {} })
    }
    addEventListener('pointermove', di)
    addEventListener('pointerup', het)
    addEventListener('pointercancel', het)
  }

  function kieu(id, doc) {
    if (keo.id === id) return { translate: `${keo.dx}px ${keo.dy}px` }
    const l = keo.lech[id]
    return l ? { translate: doc ? `0 ${l}px` : `${l}px 0` } : {}
  }

  return { keo, batDau, kieu, vuaKeo: () => chanBam }
}
