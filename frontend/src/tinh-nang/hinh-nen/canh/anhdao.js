import { many, TAU, sin, cos, sky, glow, disc, ell, ridge, wrap, data } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#a9d3f2', 0.4, '#fbe0ea', 0.68, '#ffd3d3', 1, '#ffe9dd')
    glow(c, W * 0.62, 330, 430, '255,255,235', 0.85)
    disc(c, W * 0.62, 330, 48, '#fffdf0')
    const x = W * 0.4,
      top = 250
    c.fillStyle = '#8f9cc9'
    c.beginPath()
    c.moveTo(x - 560, 700)
    c.quadraticCurveTo(x - 170, 500, x - 58, top)
    c.quadraticCurveTo(x, top + 14, x + 58, top)
    c.quadraticCurveTo(x + 170, 500, x + 560, 700)
    c.fill()
    c.fillStyle = '#fff'
    c.beginPath()
    c.moveTo(x - 58, top)
    c.quadraticCurveTo(x, top + 14, x + 58, top)
    c.quadraticCurveTo(x + 98, 360, x + 136, 418)
    c.lineTo(x + 92, 392)
    c.lineTo(x + 58, 440)
    c.lineTo(x + 20, 392)
    c.lineTo(x - 16, 450)
    c.lineTo(x - 52, 396)
    c.lineTo(x - 90, 432)
    c.lineTo(x - 134, 416)
    c.quadraticCurveTo(x - 98, 360, x - 58, top)
    c.fill()
    for (let i = 0; i < 5; i++)
      ell(c, W * (0.08 + i * 0.21), 640 + sin(i * 3) * 18, 250, 30, 'rgba(255,245,248,.6)')
    ridge(c, W, 690, 34, 2, '#c9a3c4')
    many(60, 5, (r) => [r() * W, r(), r()]).forEach(([a, b, d]) =>
      disc(c, a, 708 + b * 36, 20 + d * 28, ['#f7b7cd', '#f39dbd', '#fbcddb'][(d * 3) | 0]),
    )
    const g = c.createLinearGradient(0, 735, 0, 900)
    g.addColorStop(0, '#cfe0f1')
    g.addColorStop(1, '#8fb7d9')
    c.fillStyle = g
    c.fillRect(0, 745, W, 155)
    const q = W * 0.2
    c.strokeStyle = '#d6483f'
    c.lineCap = 'round'
    c.lineWidth = 15
    c.beginPath()
    c.moveTo(q - 62, 815)
    c.lineTo(q - 54, 625)
    c.moveTo(q + 62, 815)
    c.lineTo(q + 54, 625)
    c.stroke()
    c.lineWidth = 11
    c.beginPath()
    c.moveTo(q - 76, 664)
    c.lineTo(q + 76, 664)
    c.stroke()
    c.lineWidth = 17
    c.strokeStyle = '#b93a35'
    c.beginPath()
    c.moveTo(q - 104, 606)
    c.quadraticCurveTo(q, 626, q + 104, 606)
    c.stroke()
  },
  fg(c, W, t) {
    many(40, 33, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const w = (30 + d * 90) * (0.6 + 0.4 * sin(t * 0.9 + a * 20))
      c.fillStyle = 'rgba(255,255,255,.38)'
      c.fillRect(a * W - w / 2, 755 + b * 140, w, 2.2)
    })
    const sway = sin(t * 0.6) * 5
    c.save()
    c.translate(W, sway)
    c.scale(-1, 1)
    c.strokeStyle = '#6d4654'
    c.lineCap = 'round'
    const br = [
      [W + 20, 40, W - 170, 60, W * 0.72, 150, 17],
      [W * 0.86, 82, W * 0.8, 170, W * 0.76, 250, 9],
      [W * 0.79, 122, W * 0.7, 92, W * 0.64, 118, 8],
    ]
    br.forEach(([a, b, p, q, x, y, w]) => {
      c.lineWidth = w
      c.beginPath()
      c.moveTo(a, b)
      c.quadraticCurveTo(p, q, x, y)
      c.stroke()
    })
    data('bl', () => many(88, 37, (r) => [(r() * 3) | 0, r(), r(), r(), r()])).forEach(
      ([k, p, ox, oy, d]) => {
        if (!k) p = 0.42 + p * 0.58
        const [a, b, m, n, x, y] = br[k],
          u = 1 - p,
          X = u * u * a + 2 * u * p * m + p * p * x + (ox - 0.5) * 84,
          Y = u * u * b + 2 * u * p * n + p * p * y + (oy - 0.5) * 72,
          s = 8 + d * 9
        c.fillStyle = ['#ffd3e2', '#ffb9d1', '#fff0f5'][(d * 3) | 0]
        for (let i = 0; i < 5; i++) {
          const e = (i * TAU) / 5 + d * 6
          c.beginPath()
          c.ellipse(X + cos(e) * s * 0.72, Y + sin(e) * s * 0.72, s * 0.72, s * 0.52, e, 0, TAU)
          c.fill()
        }
        disc(c, X, Y, s * 0.26, '#e8688f')
      },
    )
    c.restore()
    data('pet', () => many(74, 29, (r) => [r(), r(), r(), r()])).forEach(([a, b, d, e]) => {
      const x = wrap(a * W - t * (16 + d * 26) + sin(t * 0.8 + e * 20) * 34, W + 40) - 20,
        y = wrap(b * 940 + t * (26 + d * 34), 940) - 20,
        s = 5 + d * 7
      c.save()
      c.translate(x, y)
      c.rotate(t * (0.5 + d) + e * 9)
      c.scale(1, 0.45 + 0.5 * Math.abs(sin(t * 1.2 + a * 20)))
      c.fillStyle = d > 0.5 ? '#ffa9c6' : '#ffd0de'
      c.beginPath()
      c.moveTo(0, -s)
      c.bezierCurveTo(s, -s * 0.8, s * 0.9, s * 0.6, 0, s)
      c.bezierCurveTo(-s * 0.9, s * 0.6, -s, -s * 0.8, 0, -s)
      c.fill()
      c.restore()
    })
  },
}
