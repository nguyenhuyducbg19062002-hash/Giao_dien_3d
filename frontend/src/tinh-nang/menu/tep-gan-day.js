const HINH = {
  image: 'jpg jpeg png gif webp bmp svg heic ico avif',
  film: 'mp4 mkv mov avi webm wmv',
  music: 'mp3 wav flac m4a ogg aac',
  'file-archive': 'zip rar 7z tar gz',
  'file-text': 'txt md doc docx pdf xls xlsx csv ppt pptx',
}
const CO_ANH_NHO = 'jpg jpeg png gif webp bmp'.split(' ')
const duoi = (ten) => (ten.includes('.') ? ten.split('.').pop().toLowerCase() : '')

export const hinhTep = (ten) => {
  const d = duoi(ten)
  return Object.keys(HINH).find((h) => d && HINH[h].split(' ').includes(d)) ?? 'file'
}
export const coAnhNho = (ten) => CO_ANH_NHO.includes(duoi(ten))

/** Hôm nay, Hôm qua, hoặc ngày/tháng. sua: mốc mili giây hoặc chuỗi ngày. */
export function ngayChu(sua, nay = new Date()) {
  const d = new Date(sua)
  if (Number.isNaN(d.getTime())) return ''
  const dau = (x) => new Date(x.getFullYear(), x.getMonth(), x.getDate())
  const cach = Math.round((dau(nay) - dau(d)) / 864e5)
  if (cach === 0) return 'Hôm nay'
  if (cach === 1) return 'Hôm qua'
  const ngay = d.getDate() + '/' + (d.getMonth() + 1)
  return d.getFullYear() === nay.getFullYear() ? ngay : ngay + '/' + d.getFullYear()
}
