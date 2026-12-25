import { ref } from 'vue'
import { doc, gui, guiTep } from '@/api.js'

export const LOAI_TEP = '.mp3,.wav,.ogg,.m4a,.flac'
const TOI_DA = 80e6
const CHO_DOC = 8000

/** Nhạc của người dùng: [{ id, ten }]. */
export const nhacCuaBan = ref([])
export const taiNhac = async () => (nhacCuaBan.value = (await doc('nhac')) ?? [])

async function phatDuoc(tep) {
  const duong = URL.createObjectURL(tep)
  try {
    return await new Promise((tra) => {
      const a = new Audio()
      a.onloadeddata = () => tra(a.duration > 0)
      a.onerror = () => tra(false)
      setTimeout(tra, CHO_DOC, false)
      a.src = duong
    })
  } finally {
    URL.revokeObjectURL(duong)
  }
}

async function themMot(tep) {
  if (tep.size > TOI_DA) throw new Error(`${tep.name} quá lớn, tối đa 80 MB`)
  if (!(await phatDuoc(tep))) throw new Error(`Không phát được ${tep.name}. Hãy thử tệp MP3, WAV hoặc OGG.`)
  return guiTep('nhac/them?ten=' + encodeURIComponent(tep.name), tep)
}

/** Thêm lần lượt; tệp lỗi không chặn tệp khác. Trả về { them: [...], loi: [câu lỗi] }. */
export async function themNhac(cacTep) {
  const ra = { them: [], loi: [] }
  for (const t of cacTep) {
    try {
      ra.them.push(await themMot(t))
    } catch (e) {
      ra.loi.push(e.message)
    }
  }
  if (ra.them.length) await taiNhac()
  return ra
}

/** Trả về số báo thức Java đã chuyển sang chuông nhẹ. */
export async function xoaNhac(id) {
  const { daDoi } = await gui('nhac/xoa', { id })
  await taiNhac()
  return daDoi
}
