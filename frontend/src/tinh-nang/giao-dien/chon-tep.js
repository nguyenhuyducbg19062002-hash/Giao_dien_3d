/* Tệp người dùng chọn hoặc kéo vào, thành danh sách { duong, tep } rồi chia thành từng lần gửi. */
export const DUNG_LUONG_TOI_DA = 2 * 1024 ** 3
const NHAN = /\.(png|jpe?g|webp|gif|avif|svg|bmp|mp4|webm)$/i
const WEB = /\.html?$/i
const ZIP = /\.zip$/i

export const tuOChon = (files) =>
  [...files].map((tep) => ({ duong: tep.webkitRelativePath || tep.name, tep }))

/** Đọc cả thư mục được kéo vào. Phải gọi ngay trong sự kiện drop, chậm hơn là trình duyệt thu lại quyền đọc. */
export async function tuKeoTha(keo) {
  const muc = [...keo.items].map((i) => i.webkitGetAsEntry?.()).filter(Boolean)
  if (!muc.length) return tuOChon(keo.files)
  const ra = []
  const di = async (m, cha) => {
    if (m.isFile) {
      ra.push({ duong: cha + m.name, tep: await new Promise((xong, loi) => m.file(xong, loi)) })
      return
    }
    const doc = m.createReader()
    for (;;) {
      // mỗi lần readEntries chỉ trả tối đa 100 mục
      const ds = await new Promise((xong, loi) => doc.readEntries(xong, loi))
      if (!ds.length) return
      for (const con of ds) await di(con, cha + m.name + '/')
    }
  }
  for (const m of muc) await di(m, '')
  return ra
}

/** Có trang html thì cả bộ là một gói web; không thì mỗi zip, ảnh, video là một lần gửi. */
export function chiaLanGui(ds) {
  const dung = ds.filter((x) => x.tep.size && !/(^|\/)(\.|__MACOSX)/.test(x.duong))
  const web = dung.filter((x) => WEB.test(x.duong))
  const bo = []
  if (web.length) {
    const goc = dung[0].duong.split('/')
    return { lan: [{ kieu: 'goi', ten: goc.length > 1 ? goc[0] : web[0].duong, tep: dung }], bo }
  }
  const lan = []
  for (const x of dung) {
    if (ZIP.test(x.duong)) lan.push({ kieu: 'zip', ten: x.duong, tep: [x] })
    else if (NHAN.test(x.duong)) lan.push({ kieu: 'goi', ten: x.duong, tep: [x] })
    else bo.push(x.duong.split('/').pop())
  }
  return { lan, bo }
}

export const quaLon = (lan) => lan.tep.reduce((t, x) => t + x.tep.size, 0) > DUNG_LUONG_TOI_DA

/** Tên hiện cho người dùng từ tên tệp: bỏ đuôi, mã tải về và gạch nối. */
export const tenDep = (s) =>
  (
    s
      .split('/')
      .pop()
      .replace(/\.(png|jpe?g|webp|gif|avif|svg|bmp|mp4|webm|zip|html?)$/i, '')
      .replace(/^[A-Za-z0-9]{10}-(?=[a-z])/, '')
      .replace(/-?live-wallpaper/i, '')
      .replace(/[-_]+/g, ' ')
      .trim() || 'Giao diện mới'
  )
    .slice(0, 40)
    .replace(/^./, (c) => c.toUpperCase())
