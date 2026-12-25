import { describe, expect, it } from 'vitest'
import { docLienKet, lienKetUngDung, nhacDaLuu, themNhac } from './lien-ket.js'

const ID = '37i9dQZF1DXcBWIGoYBM5M'

describe('liên kết Spotify', () => {
  it('nhận các dạng người dùng hay sao chép', () => {
    for (const s of [
      `https://open.spotify.com/playlist/${ID}?si=1a2b`,
      ` https://open.spotify.com/intl-vi/playlist/${ID} `,
      `https://open.spotify.com/embed/playlist/${ID}`,
      `spotify:playlist:${ID}`,
    ])
      expect(docLienKet(s)).toBe('playlist/' + ID)
    expect(lienKetUngDung('playlist/' + ID)).toBe('spotify:playlist:' + ID)
  })
  it('từ chối trang khác', () => {
    for (const s of [
      '',
      'nhạc',
      `https://open.spotify.com.xau.vn/track/${ID}`,
      `http://open.spotify.com/track/${ID}`,
      `spotify:user:${ID}`,
    ])
      expect(docLienKet(s)).toBe(null)
  })
})

describe('danh sách nhạc đã lưu', () => {
  it('đặt tên theo loại, không thêm trùng', () => {
    let ds = themNhac([], 'track/' + ID, '')
    ds = themNhac(ds, 'playlist/' + ID, ' Tập gym ')
    expect(ds.map((x) => x.ten)).toEqual(['Tập gym', 'Bài hát 1'])
    expect(themNhac(ds, 'track/' + ID, 'x')).toBe(ds)
  })
  it('cấu hình thiếu hoặc hỏng không làm lỗi trang', () => {
    expect(nhacDaLuu(undefined)).toEqual([])
    expect(nhacDaLuu([null, { ma: '../x' }, { ma: 'track/' + ID, ten: 'a' }])).toHaveLength(1)
  })
})
