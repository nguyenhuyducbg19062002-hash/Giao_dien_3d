import { rnd, many, TAU, sin, cos, sky, glow, disc, ridge, wrap } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#0a0a26', 0.5, '#1b1548', 1, '#3a1f5e')
    glow(c, W * 0.2, 260, 560, '90,110,255', 0.38)
    glow(c, W * 0.5, 560, 620, '235,90,190', 0.34)
    glow(c, W * 0.8, 180, 460, '70,200,220', 0.24)
    glow(c, W * 0.33, 760, 420, '255,150,100', 0.2)
    many(520, 3, (r) => [r() * W, r() * 900, r()]).forEach(([x, y, d]) =>
      disc(c, x, y, 0.4 + d * d * 1.5, 'rgba(255,255,255,' + (0.25 + d * 0.6) + ')'),
    )
    const x = W * 0.4,
      y = 430,
      R = 175
    glow(c, x, y, R * 2.1, '255,175,130', 0.42)
    const ring = (a, b) => {
      c.save()
      c.translate(x, y)
      c.rotate(-0.35)
      ;[
        [330, '#ffd9a8', 20],
        [296, '#f0a58e', 26],
        [262, '#c77fae', 16],
      ].forEach(([q, col, lw]) => {
        c.strokeStyle = col + 'cc'
        c.lineWidth = lw
        c.beginPath()
        c.ellipse(0, 0, q, q * 0.25, 0, a, b)
        c.stroke()
      })
      c.restore()
    }
    ring(Math.PI, TAU)
    c.save()
    c.beginPath()
    c.arc(x, y, R, 0, TAU)
    c.clip()
    c.translate(x, y)
    c.rotate(-0.35)
    ;[
      '#ffcf9a',
      '#ffb488',
      '#ffc79a',
      '#f3977f',
      '#ffbd90',
      '#e58482',
      '#f7a886',
      '#cf6f86',
      '#b95d86',
    ].forEach((q, i) => {
      c.fillStyle = q
      c.beginPath()
      c.moveTo(-R, -R + i * 39)
      for (let k = -R; k <= R; k += 12) c.lineTo(k, -R + i * 39 + sin(k / 38 + i) * 5)
      c.lineTo(R, R)
      c.lineTo(-R, R)
      c.fill()
    })
    c.restore()
    const g = c.createRadialGradient(x - 70, y - 80, 40, x, y, R * 1.02)
    g.addColorStop(0, 'rgba(255,255,255,.28)')
    g.addColorStop(0.55, 'rgba(40,10,70,0)')
    g.addColorStop(1, 'rgba(25,8,60,.82)')
    disc(c, x, y, R, g)
    ring(0, Math.PI)
    ridge(c, W, 840, 42, 1.5, '#241547')
    ridge(c, W, 872, 26, 4, '#160d33')
  },
  fg(c, W, t) {
    many(60, 7, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const p = 0.5 + 0.5 * sin(t * (1 + d * 2) + a * 50),
        x = a * W,
        y = b * 700
      if (d > 0.8) {
        c.strokeStyle = 'rgba(255,255,255,' + p * 0.8 + ')'
        c.lineWidth = 1
        const q = 7 + p * 7
        c.beginPath()
        c.moveTo(x - q, y)
        c.lineTo(x + q, y)
        c.moveTo(x, y - q)
        c.lineTo(x, y + q)
        c.stroke()
      }
      disc(c, x, y, 1 + d * 1.2 * p, 'rgba(255,255,255,' + p + ')')
    })
    const a = t * 0.16,
      mx = W * 0.4 + cos(a) * 400,
      my = 430 + sin(a) * 120 - cos(a) * 140
    if (!(sin(a) < 0 && Math.hypot(mx - W * 0.4, my - 430) < 190)) {
      glow(c, mx, my, 75, '170,215,255', 0.45)
      const g = c.createRadialGradient(mx - 9, my - 9, 3, mx, my, 27)
      g.addColorStop(0, '#f1f8ff')
      g.addColorStop(1, '#6d8dc0')
      disc(c, mx, my, 26, g)
    }
    for (let i = 0; i < 3; i++) {
      const T = 6 + i * 2.6,
        p = wrap(t + i * 3.1, T) / 1.25,
        n = Math.floor((t + i * 3.1) / T)
      if (p < 1) {
        const r = rnd(n * 17 + i * 91),
          x0 = (0.15 + r() * 0.8) * W,
          y0 = 40 + r() * 260,
          x = x0 - p * 430,
          y = y0 + p * 210,
          f = sin(p * Math.PI)
        const g = c.createLinearGradient(x, y, x + 150, y - 73)
        g.addColorStop(0, 'rgba(255,255,255,' + f + ')')
        g.addColorStop(1, 'rgba(255,255,255,0)')
        c.strokeStyle = g
        c.lineWidth = 2.6
        c.beginPath()
        c.moveTo(x, y)
        c.lineTo(x + 150, y - 73)
        c.stroke()
      }
    }
  },
}
