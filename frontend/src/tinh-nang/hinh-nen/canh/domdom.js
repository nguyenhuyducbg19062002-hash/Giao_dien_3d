import { many, TAU, sin, cos, sky, glow, disc, ell, hy, ridge, wrap, data } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#0c2b2b', 0.4, '#1c5548', 0.7, '#3f8063', 1, '#12362f')
    glow(c, W * 0.46, 300, 520, '205,255,190', 0.42)
    const trunk = (x, w, col) => {
      c.fillStyle = col
      c.beginPath()
      c.moveTo(x - w * 0.45, -5)
      c.bezierCurveTo(x - w * 0.3, 300, x - w * 0.55, 600, x - w * 1.25, 905)
      c.lineTo(x + w * 1.25, 905)
      c.bezierCurveTo(x + w * 0.5, 600, x + w * 0.35, 300, x + w * 0.5, -5)
      c.fill()
    }
    many(15, 4, (r) => [r() * W, 13 + r() * 18]).forEach(([x, w]) => trunk(x, w, '#2f6b57'))
    c.fillStyle = '#8fd1a01c'
    c.fillRect(0, 0, W, 900)
    many(9, 7, (r) => [r() * W, 26 + r() * 22]).forEach(([x, w]) => trunk(x, w, '#1b4a40'))
    ridge(c, W, 755, 26, 2, '#17433a')
    for (let i = 0; i < 5; i++) {
      const x = W * (0.3 + i * 0.085)
      const g = c.createLinearGradient(0, 0, 0, 760)
      g.addColorStop(0, 'rgba(225,255,205,.20)')
      g.addColorStop(1, 'rgba(225,255,205,0)')
      c.fillStyle = g
      c.beginPath()
      c.moveTo(x, 0)
      c.lineTo(x + 46, 0)
      c.lineTo(x + 20 - i * 24 + 80, 780)
      c.lineTo(x - 90 - i * 24, 780)
      c.fill()
    }
    many(70, 13, (r) => [r() * W, r(), r()]).forEach(([x, q, z]) =>
      disc(c, x, -20 + q * 85, 46 + z * 52, z > 0.5 ? '#0c2d28' : '#113a31'),
    )
    trunk(W * 0.035, 62, '#0a2622')
    trunk(W * 0.7, 48, '#0c2d28')
    ridge(c, W, 815, 24, 5, '#0d302a')
  },
  fg(c, W, t) {
    many(13, 19, (r) => [r(), r(), r()]).forEach(([a, , d]) => {
      const x = a * W,
        h = 16 + d * 30,
        y = hy(x, 815, 24, 5) + 4,
        p = 0.6 + 0.4 * sin(t * 0.9 + a * 20)
      glow(c, x, y - h, h * 2.7, '120,240,225', 0.36 * p)
      c.fillStyle = '#bfeee0'
      c.fillRect(x - h * 0.09, y - h, h * 0.18, h)
      c.fillStyle = 'rgb(105,' + ((205 + 35 * p) | 0) + ',205)'
      c.beginPath()
      c.ellipse(x, y - h, h * 0.55, h * 0.45, 0, Math.PI, TAU)
      c.quadraticCurveTo(x, y - h + h * 0.16, x - h * 0.55, y - h)
      c.fill()
      disc(c, x - h * 0.2, y - h * 1.2, h * 0.07, '#eafff8')
      disc(c, x + h * 0.16, y - h * 1.12, h * 0.05, '#eafff8')
    })
    for (let i = 0; i < 4; i++) {
      const x = wrap((i * W) / 3 + t * 9, W + 700) - 350
      ell(c, x, 730 + i * 26, 370, 34, 'rgba(190,235,205,.07)')
    }
    for (let x = 0; x < W + 20; x += 15) {
      const y = hy(x, 825, 24, 5),
        h = 36 + 22 * sin(x * 2.1),
        q = sin(t * 0.9 + x * 0.013) * 9
      c.fillStyle = '#0a2621'
      c.beginPath()
      c.moveTo(x - 5, y + 30)
      c.quadraticCurveTo(x - 1, y - h * 0.5, x + q + sin(x) * 9, y - h)
      c.quadraticCurveTo(x + 5, y - h * 0.4, x + 5, y + 30)
      c.fill()
    }
    data('fly', () => many(62, 23, (r) => [r(), r(), r(), r()])).forEach(([a, b, d, e]) => {
      const x = a * W + sin(t * 0.35 + e * 30) * 70 + sin(t * 0.8 + d * 20) * 18,
        y = 280 + b * 540 + cos(t * 0.42 + d * 30) * 45,
        p = Math.max(0, sin(t * (0.9 + d) + e * 40))
      glow(c, x, y, 16 + d * 30, '235,255,130', 0.75 * p)
      disc(c, x, y, 1.6 + d * 1.8, 'rgba(250,255,205,' + (0.25 + p * 0.75) + ')')
    })
  },
}
