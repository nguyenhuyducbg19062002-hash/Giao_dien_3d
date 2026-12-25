import { many, sin, sky, glow, disc, ell, hy, ridge, wrap } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#4b5aa8', 0.3, '#a883c4', 0.52, '#f59f96', 0.68, '#ffd79a', 1, '#ffd79a')
    const sx = W * 0.4
    glow(c, sx, 560, 520, '255,232,170', 0.85)
    disc(c, sx, 560, 62, '#fff3cd')
    many(9, 3, (r) => [r() * W, 120 + r() * 260, 140 + r() * 240, 8 + r() * 16]).forEach(([x, y, a, b]) => {
      ell(c, x, y, a, b, 'rgba(255,205,200,.20)')
      ell(c, x + a * 0.3, y - b * 0.8, a * 0.55, b * 0.9, 'rgba(255,225,205,.20)')
    })
    ridge(c, W, 585, 60, 1.2, '#dc93a5')
    ridge(c, W, 625, 50, 3.1, '#b9789f')
    ridge(c, W, 665, 36, 5.2, '#8a5f96')
    const g = c.createLinearGradient(0, 690, 0, 900)
    g.addColorStop(0, '#f3a795')
    g.addColorStop(0.35, '#a5719f')
    g.addColorStop(1, '#3e3a72')
    c.fillStyle = g
    c.fillRect(0, 690, W, 210)
  },
  fg(c, W, t) {
    const sx = W * 0.4
    many(46, 8, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const y = 696 + b * b * 180,
        w = (16 + b * 110) * (0.6 + 0.4 * sin(t * 1.3 + d * 9))
      c.fillStyle = 'rgba(255,236,190,' + (0.55 - b * 0.4) + ')'
      c.fillRect(sx + (a - 0.5) * (60 + b * 340) - w / 2, y, w, 2 + b * 3)
    })
    c.strokeStyle = '#4a3a6e'
    c.lineCap = 'round'
    many(9, 5, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const x = wrap(a * W + t * (14 + d * 8), W + 100) - 50,
        y = 250 + b * 170 + sin(t * 0.6 + d * 8) * 10,
        s = 7 + d * 9,
        f = sin(t * (5 + d * 2) + a * 20) * 0.55
      c.lineWidth = 2.4
      c.beginPath()
      c.moveTo(x - s * 1.5, y - s * f)
      c.quadraticCurveTo(x - s * 0.6, y - s * 0.5, x, y)
      c.quadraticCurveTo(x + s * 0.6, y - s * 0.5, x + s * 1.5, y - s * f)
      c.stroke()
    })
    ridge(c, W, 850, 34, 2.2, '#2f2a58')
    for (let x = -10; x < W + 20; x += 13) {
      const h = 26 + 18 * sin(x * 1.7),
        q = sin(t * 1.2 + x * 0.02) * 7,
        y = hy(x, 852, 34, 2.2)
      c.strokeStyle = '#2f2a58'
      c.lineWidth = 2.6
      c.beginPath()
      c.moveTo(x, y)
      c.quadraticCurveTo(x + 2, y - h * 0.6, x + q, y - h)
      c.stroke()
    }
  },
}
