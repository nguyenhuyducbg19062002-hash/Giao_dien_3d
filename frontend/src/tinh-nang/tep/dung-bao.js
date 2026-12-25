import { reactive } from 'vue'

/** Câu báo nhỏ ở dưới, và hộp hỏi trả lời bằng Promise. */
export function dungBao() {
  const bao = reactive({ chu: '', nut: '', lam: null })
  const hop = reactive({ mo: null })
  let hen

  function noi(chu, nut = '', lam = null) {
    clearTimeout(hen)
    Object.assign(bao, { chu, nut, lam })
    hen = setTimeout(im, nut ? 8000 : 3500)
  }
  function im() {
    Object.assign(bao, { chu: '', nut: '', lam: null })
  }
  /** Trả true / chữ đã nhập, hoặc null khi hủy. */
  function hoi(cauHoi) {
    hop.mo?.xong(null)
    return new Promise((xong) => {
      hop.mo = {
        ...cauHoi,
        xong: (v) => {
          hop.mo = null
          xong(v)
        },
      }
    })
  }
  /** Chạy một việc, lỗi thì báo bằng lời của Java. */
  async function thu(viec) {
    try {
      return await viec()
    } catch (e) {
      noi(e.message)
      return undefined
    }
  }
  return { bao, hop, noi, im, hoi, thu }
}
