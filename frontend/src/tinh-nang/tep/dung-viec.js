import { reactive } from 'vue'
import { doc, gui } from '@/api.js'

const HOI_LAI = 300
const ngu = (ms) => new Promise((r) => setTimeout(r, ms))

/** Chép, chuyển. Việc lâu thì Java làm ngầm, ở đây hỏi tiến độ để vẽ thanh chạy. */
export function dungViec() {
  const dangLam = reactive([])

  async function chep(tu, den, chuyen) {
    let t = await gui(chuyen ? 'tep/chuyen' : 'tep/chep', { tu, den })
    if (t.ketThuc) return t
    dangLam.push(t)
    const id = t.id
    try {
      while (!t.ketThuc) {
        await ngu(HOI_LAI)
        t = await doc('tep/viec?id=' + id)
        const i = dangLam.findIndex((v) => v.id === id)
        dangLam[i] = t
      }
      return t
    } finally {
      const i = dangLam.findIndex((v) => v.id === id)
      if (i >= 0) dangLam.splice(i, 1)
    }
  }
  const huy = (id) => gui('tep/viec/huy', { id })
  return { dangLam, chep, huy }
}
