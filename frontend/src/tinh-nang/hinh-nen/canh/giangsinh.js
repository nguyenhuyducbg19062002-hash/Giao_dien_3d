import { many, TAU, sin, cos, sky, glow, disc, ridge, pine, rr, wrap, data } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#0d1b45', 0.45, '#28457f', 0.75, '#6f86b8', 1, '#dbe6f7')
    many(130, 2, (r) => [r() * W, r() * 420, r() * 1.7 + 0.4]).forEach(([x, y, r]) =>
      disc(c, x, y, r, 'rgba(255,255,255,.75)'),
    )
    glow(c, W * 0.24, 170, 260, '255,246,214', 0.5)
    disc(c, W * 0.24, 170, 46, '#fff6da')
    ridge(c, W, 570, 80, 0.7, '#4c669f', 1.3)
    ridge(c, W, 625, 50, 2.6, '#5d78ae')
    many(46, 11, (r) => [r() * W, r()]).forEach(([x, q]) =>
      pine(c, x, 680 + q * 26, 90 + q * 60, '#1c3b63', '#9fb7da'),
    )
    ridge(c, W, 700, 28, 4, '#c9d8f0')
    many(18, 17, (r) => [r() * W, r()])
      .filter((a) => a[0] < W * 0.2 || a[0] > W * 0.72)
      .sort((a, b) => a[1] - b[1])
      .forEach(([x, q]) => pine(c, x, 770 + q * 40, 190 + q * 110, '#123150', '#eaf2ff'))
    ridge(c, W, 780, 22, 1.4, '#eaf1fc')
    const x = W * 0.57,
      y = 770
    glow(c, x, y - 40, 250, '255,190,90', 0.5)
    rr(c, x - 95, y - 95, 190, 115, 6, '#6b3a2c')
    for (let i = 0; i < 6; i++) {
      c.fillStyle = '#00000022'
      c.fillRect(x - 95, y - 80 + i * 18, 190, 3)
    }
    c.fillStyle = '#4a2a26'
    c.fillRect(x + 42, y - 190, 26, 60)
    c.fillStyle = '#fff'
    c.beginPath()
    c.moveTo(x - 128, y - 86)
    c.quadraticCurveTo(x - 20, y - 190, x, y - 186)
    c.quadraticCurveTo(x + 20, y - 190, x + 128, y - 86)
    c.quadraticCurveTo(x + 60, y - 98, x, y - 94)
    c.quadraticCurveTo(x - 60, y - 98, x - 128, y - 86)
    c.fill()
    rr(c, x + 38, y - 196, 34, 12, 6, '#fff')
    ;[
      [-72, -66],
      [28, -66],
    ].forEach(([a, b]) => {
      rr(c, x + a, y + b, 44, 42, 5, '#ffd36b')
      c.fillStyle = '#6b3a2c'
      c.fillRect(x + a + 20, y + b, 4, 42)
      c.fillRect(x + a, y + b + 19, 44, 4)
    })
    rr(c, x - 18, y - 60, 36, 80, 8, '#a63d3d')
    disc(c, x + 9, y - 20, 3, '#ffd36b')
    c.strokeStyle = '#2f7a4f'
    c.lineWidth = 6
    c.beginPath()
    c.arc(x, y - 40, 9, 0, TAU)
    c.stroke()
    pine(c, W * 0.36, 835, 410, '#17573f', '#e9f3ff')
    ridge(c, W, 846, 16, 3, '#ffffff')
  },
  fg(c, W, t) {
    const tx = W * 0.36,
      cols = ['255,90,90', '255,205,90', '110,200,255', '255,140,220']
    for (let i = 0; i < 34; i++) {
      const q = (i + 1) / 35,
        y = 455 + q * 340,
        w = 30 + q * 105,
        x = tx + sin(i * 2.4) * w * 0.8,
        a = 0.55 + 0.45 * sin(t * 2.4 + i * 1.9)
      glow(c, x, y, 22, cols[i % 4], a * 0.9)
      disc(c, x, y, 4.6, 'rgba(' + cols[i % 4] + ',' + (0.55 + a * 0.45) + ')')
    }
    const s = 1 + 0.06 * sin(t * 2)
    glow(c, tx, 425, 90 * s, '255,225,120', 0.9)
    c.fillStyle = '#ffe58a'
    c.beginPath()
    for (let i = 0; i < 10; i++) {
      const r = (i % 2 ? 9 : 22) * s,
        a = (i * Math.PI) / 5 - Math.PI / 2
      c.lineTo(tx + cos(a) * r, 425 + sin(a) * r)
    }
    c.fill()
    for (let i = 0; i < 7; i++) {
      const p = wrap(t * 0.09 + i / 7, 1)
      disc(
        c,
        W * 0.57 + 55 + sin(p * 6 + i) * 13 + p * 36,
        574 - p * 170,
        9 + p * 24,
        'rgba(225,232,248,' + 0.32 * (1 - p) + ')',
      )
    }
    data('snow', () => many(230, 21, (r) => [r(), r(), r(), r()])).forEach(([a, b, d, e]) => {
      const r = 1.2 + d * d * 5.5
      disc(
        c,
        wrap(a * W + sin(t * 0.5 + e * 9) * 26 + t * (4 + d * 9), W),
        wrap(b * 900 + t * (22 + d * 60), 920) - 10,
        r,
        'rgba(255,255,255,' + (0.5 + d * 0.45) + ')',
      )
    })
  },
}
