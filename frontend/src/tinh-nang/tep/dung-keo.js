import { ref } from 'vue'
import { RAC, chaCua, cungCho, dacBiet, namTrong } from './duong-dan.js'

const KIEU = 'application/x-nhip-ngay-tep'

/** Kéo tệp thả vào thư mục, đường dẫn, khay, thùng rác. Giữ Ctrl để chép thay vì chuyển. */
export function dungKeo(tha) {
  const nhan = ref('')
  let dangKeo = []

  function batDau(ds, v) {
    dangKeo = ds
    v.dataTransfer.setData(KIEU, '1')
    v.dataTransfer.effectAllowed = 'copyMove'
  }
  const nhanDuoc = (den) => {
    if (!dangKeo.length || !den) return false
    if (dacBiet(den)) return true
    return dangKeo.some((d) => !cungCho(chaCua(d), den)) && !dangKeo.some((d) => namTrong(den, d))
  }
  function qua(den, v, ten = den) {
    const duoc = nhanDuoc(den)
    nhan.value = duoc ? ten : ''
    if (!duoc) return
    v.preventDefault()
    v.dataTransfer.dropEffect = v.ctrlKey && den !== RAC ? 'copy' : 'move'
  }
  function ra() {
    nhan.value = ''
  }
  function thaVao(den, v) {
    const ds = dangKeo
    const duoc = nhanDuoc(den)
    xong()
    if (duoc) tha(ds, den, !v.ctrlKey)
  }
  function xong() {
    dangKeo = []
    ra()
  }
  /** Chỗ không nhận: hiện dấu cấm, và tệp kéo từ ngoài vào không làm trang nhảy sang tệp đó. */
  function chan(v) {
    if (v.defaultPrevented) return
    v.preventDefault()
    v.dataTransfer.dropEffect = 'none'
  }
  return { nhan, batDau, qua, ra, thaVao, xong, chan }
}
