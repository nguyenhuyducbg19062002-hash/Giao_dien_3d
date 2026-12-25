/* Một bản nhạc đã lưu: { ma: 'playlist/37i9...', ten } */
export const LOAI_NHAC = {
  track: 'Bài hát',
  album: 'Album',
  playlist: 'Danh sách phát',
  artist: 'Nghệ sĩ',
  episode: 'Tập podcast',
  show: 'Podcast',
}
export const MAU = { ma: 'playlist/37i9dQZF1DXcBWIGoYBM5M', ten: 'Today’s Top Hits' }

const LOAI = Object.keys(LOAI_NHAC).join('|')
const WEB = new RegExp(
  `^https://open\\.spotify\\.com/(?:intl-[a-z]{2}(?:-[a-z]{2})?/)?(?:embed/)?(${LOAI})/([A-Za-z0-9]{22})/?(?:[?#]\\S*)?$`,
)
const UNG_DUNG = new RegExp(`^spotify:(${LOAI}):([A-Za-z0-9]{22})$`)
const MA = new RegExp(`^(${LOAI})/[A-Za-z0-9]{22}$`)

/** Mã dạng 'loại/mã' từ liên kết Spotify, null nếu không phải. */
export function docLienKet(chu) {
  const m = chu.trim().match(WEB) ?? chu.trim().match(UNG_DUNG)
  return m && m[1] + '/' + m[2]
}

export const loaiCua = (ma) => LOAI_NHAC[ma.split('/')[0]]
export const diaChiNhung = (ma) => 'https://open.spotify.com/embed/' + ma
export const lienKetUngDung = (ma) => 'spotify:' + ma.replace('/', ':')

/** Bỏ mục hỏng trong cấu hình: mã đi thẳng vào địa chỉ khung nhúng. */
export const nhacDaLuu = (ds) => (Array.isArray(ds) ? ds.filter((x) => MA.test(x?.ma)) : [])

/** Thêm lên đầu; đã có thì giữ nguyên danh sách. Không đặt tên thì đánh số theo loại. */
export function themNhac(ds, ma, ten) {
  if (ds.some((x) => x.ma === ma)) return ds
  const loai = loaiCua(ma)
  const so = ds.filter((x) => loaiCua(x.ma) === loai).length + 1
  return [{ ma, ten: ten.trim() || `${loai} ${so}` }, ...ds]
}
