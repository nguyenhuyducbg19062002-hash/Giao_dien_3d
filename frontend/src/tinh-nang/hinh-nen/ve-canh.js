import { CANH } from './canh/index.js'

/** Vẽ một cảnh lên canvas. Phần tĩnh vẽ một lần vào ảnh đệm, mỗi hình chỉ vẽ phần chuyển động. */
export class VeCanh {
  constructor(canvas) {
    this.canvas = canvas
    this.dem = document.createElement('canvas')
    this.khoa = ''
  }

  ve(ma, giay) {
    const cv = this.canvas
    const tyLe = Math.min(2, devicePixelRatio || 1)
    const w = Math.round(cv.clientWidth * tyLe)
    const h = Math.round(cv.clientHeight * tyLe)
    const canh = CANH[ma]
    if (!w || !h || !canh) return
    if (cv.width !== w || cv.height !== h) Object.assign(cv, { width: w, height: h })
    const u = h / 900
    const rong = w / u
    if (this.khoa !== ma + w + 'x' + h) {
      Object.assign(this.dem, { width: w, height: h })
      const d = this.dem.getContext('2d')
      d.setTransform(u, 0, 0, u, 0, 0)
      canh.bg(d, rong)
      this.khoa = ma + w + 'x' + h
    }
    const c = cv.getContext('2d')
    c.setTransform(1, 0, 0, 1, 0, 0)
    c.globalAlpha = 1
    c.drawImage(this.dem, 0, 0)
    c.setTransform(u, 0, 0, u, 0, 0)
    canh.fg(c, rong, giay)
  }
}

const anhNho = new Map()

/** Ảnh tĩnh của một cảnh, dùng làm hình thu nhỏ hoặc hình nền Windows. */
export function anhCanh(ma, rong = 480, cao = 270, chatLuong = 0.86) {
  const khoa = ma + rong
  if (!anhNho.has(khoa)) {
    const c = Object.assign(document.createElement('canvas'), { width: rong, height: cao })
    const x = c.getContext('2d')
    x.setTransform(cao / 900, 0, 0, cao / 900, 0, 0)
    CANH[ma].bg(x, (rong * 900) / cao)
    CANH[ma].fg(x, (rong * 900) / cao, 7)
    anhNho.set(khoa, c.toDataURL('image/jpeg', chatLuong))
  }
  return anhNho.get(khoa)
}
