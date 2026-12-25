import { many, TAU, sin, sky, glow, disc, ell, hy, ridge, wrap, data } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#7be0e6', 0.22, '#2aa5cf', 0.6, '#135d9e', 1, '#0b2660')
    glow(c, W * 0.42, -60, 700, '235,255,245', 0.8)
    ridge(c, W, 770, 50, 2, '#124c86')
    ridge(c, W, 825, 34, 4.4, '#0c3568')
    many(20, 6, (r) => [r() * W, r(), r()]).forEach(([x, q, z]) => {
      const y = hy(x, 830, 34, 4.4) + 6,
        col = ['#ff8f8a', '#ffb56b', '#c98be0', '#ff7fb0'][(q * 4) | 0]
      c.strokeStyle = col
      c.lineCap = 'round'
      for (let i = -2; i <= 2; i++) {
        c.lineWidth = 8 + z * 6
        c.beginPath()
        c.moveTo(x, y + 12)
        c.quadraticCurveTo(x + i * 10, y - 14, x + i * (13 + z * 8), y - 28 - z * 38 + Math.abs(i) * 9)
        c.stroke()
      }
    })
  },
  fg(c, W, t) {
    for (let i = 0; i < 8; i++) {
      const x = W * (0.06 + i * 0.115) + sin(t * 0.25 + i * 2) * 50,
        a = 0.07 + 0.05 * sin(t * 0.5 + i * 1.7)
      const g = c.createLinearGradient(0, 0, 0, 720)
      g.addColorStop(0, 'rgba(240,255,250,' + a * 1.9 + ')')
      g.addColorStop(1, 'rgba(240,255,250,0)')
      c.fillStyle = g
      c.beginPath()
      c.moveTo(x, -5)
      c.lineTo(x + 60, -5)
      c.lineTo(x + 10 + (i - 3) * 36 + 120, 740)
      c.lineTo(x - 90 + (i - 3) * 36, 740)
      c.fill()
    }
    c.lineCap = 'round'
    many(24, 9, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const x = a * W,
        y = hy(x, 830, 34, 4.4) + 20,
        n = 7,
        s = 15 + d * 15
      c.strokeStyle = b > 0.5 ? '#1f8a78' : '#176d6b'
      c.lineWidth = 9
      c.beginPath()
      c.moveTo(x, y)
      for (let i = 1; i <= n; i++) c.lineTo(x + sin(t * 0.9 + i * 0.55 + a * 20) * i * 3.8, y - i * s)
      c.stroke()
    })
    many(26, 15, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const x = wrap(W * 0.1 + a * 330 + t * 34, W + 420) - 210,
        y = 520 + b * 130 + sin(t * 0.8 + d * 7) * 12,
        s = 9 + d * 9,
        k = sin(t * 7 + a * 30) * 0.35
      ell(c, x, y, s, s * 0.42, '#ffd873')
      c.fillStyle = '#ffb84f'
      c.beginPath()
      c.moveTo(x - s * 0.8, y)
      c.lineTo(x - s * 1.6, y - s * 0.5 + k * s)
      c.lineTo(x - s * 1.6, y + s * 0.5 + k * s)
      c.fill()
      disc(c, x + s * 0.5, y - s * 0.08, 1.6, '#24345c')
    })
    ;[
      [0.3, 330, 1.25, '255,190,230', 0],
      [0.52, 250, 0.85, '190,205,255', 2],
      [0.17, 480, 0.65, '255,215,180', 4],
      [0.63, 520, 0.6, '255,185,215', 5.5],
    ].forEach(([fx, fy, s, rgb, o]) => {
      const x = fx * W + sin(t * 0.22 + o) * 46,
        y = fy + sin(t * 0.55 + o) * 34,
        p = 1 + 0.09 * sin(t * 2 + o),
        w = 80 * s * p,
        h = (74 * s) / p
      glow(c, x, y, 200 * s, rgb, 0.42)
      c.lineCap = 'round'
      for (let i = 0; i < 7; i++) {
        const x0 = x - w * 0.7 + i * w * 0.233
        c.strokeStyle = 'rgba(' + rgb + ',' + (i % 2 ? 0.8 : 0.45) + ')'
        c.lineWidth = (i % 2 ? 5 : 2.4) * s
        c.beginPath()
        c.moveTo(x0, y)
        for (let j = 1; j <= 9; j++)
          c.lineTo(x0 + sin(t * 1.5 + j * 0.6 + i + o) * j * 2.2 * s, y + j * (i % 2 ? 15 : 21) * s)
        c.stroke()
      }
      const g = c.createLinearGradient(0, y - h, 0, y + 12)
      g.addColorStop(0, 'rgba(255,255,255,.92)')
      g.addColorStop(1, 'rgba(' + rgb + ',.62)')
      c.fillStyle = g
      c.beginPath()
      c.moveTo(x - w, y)
      c.bezierCurveTo(x - w, y - h * 1.35, x + w, y - h * 1.35, x + w, y)
      for (let i = 0; i < 5; i++)
        c.quadraticCurveTo(x + w - (i + 0.5) * w * 0.4, y + 15 * s, x + w - (i + 1) * w * 0.4, y)
      c.fill()
      ell(c, x - w * 0.36, y - h * 0.62, w * 0.2, h * 0.12, 'rgba(255,255,255,.75)', -0.5)
    })
    data('bub', () => many(46, 27, (r) => [r(), r(), r()])).forEach(([a, b, d]) => {
      const y = 920 - wrap(b * 940 + t * (24 + d * 36), 940),
        x = a * W + sin(t + d * 20) * 12,
        r = 2 + d * d * 13
      c.strokeStyle = 'rgba(255,255,255,.55)'
      c.lineWidth = 1.5
      c.beginPath()
      c.arc(x, y, r, 0, TAU)
      c.stroke()
      disc(c, x - r * 0.35, y - r * 0.35, r * 0.2, 'rgba(255,255,255,.85)')
    })
  },
}
