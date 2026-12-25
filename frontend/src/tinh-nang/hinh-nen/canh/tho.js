import { TAU, sin, disc, ell, wrap } from '../ve.js'

export default {
  bg(c, W) {
    c.fillStyle = '#a6eee6'
    c.fillRect(0, 0, W, 900)
  },
  fg(c, W, t) {
    const K = '#38406f',
      car = (x, y, s, rot, a, line) => {
        c.save()
        c.translate(x, y)
        c.rotate(rot)
        c.scale(s, s)
        c.globalAlpha = a
        c.lineWidth = 6
        c.lineJoin = 'round'
        c.lineCap = 'round'
        c.strokeStyle = K
        c.fillStyle = '#5fc67f'
        ;[-0.5, 0, 0.5].forEach((q) => {
          c.save()
          c.rotate(q)
          c.beginPath()
          c.ellipse(0, -50, 9, 25, 0, 0, TAU)
          c.fill()
          if (line) c.stroke()
          c.restore()
        })
        c.fillStyle = '#ff9950'
        c.beginPath()
        c.moveTo(-25, -22)
        c.quadraticCurveTo(0, -41, 25, -22)
        c.quadraticCurveTo(23, 30, 0, 66)
        c.quadraticCurveTo(-23, 30, -25, -22)
        c.fill()
        if (line) {
          c.stroke()
          c.lineWidth = 4
          c.beginPath()
          c.moveTo(-20, 2)
          c.lineTo(-6, 4)
          c.moveTo(17, 18)
          c.lineTo(5, 20)
          c.stroke()
        }
        c.restore()
      }
    for (let i = -1; i < W / 170 + 1; i++)
      for (let j = -1; j < 7; j++)
        car(
          wrap(i * 170 + (j % 2 ? 85 : 0) + t * 7, W + 340) - 170,
          wrap(j * 160 + t * 7, 1120) - 110,
          0.52,
          0.6 + sin(t + i + j) * 0.12,
          0.26,
        )
    c.fillStyle = '#fff'
    c.beginPath()
    c.moveTo(0, 900)
    for (let x = 0; x <= W + 40; x += 4) c.lineTo(x, 800 - Math.abs(sin(x / 105)) * 34)
    c.lineTo(W, 900)
    c.fill()
    c.fillStyle = '#8adf9c'
    c.beginPath()
    c.moveTo(0, 900)
    for (let x = 0; x <= W + 40; x += 4) c.lineTo(x, 840 - Math.abs(sin(x / 80 + 1)) * 24)
    c.lineTo(W, 900)
    c.fill()
    const x = W * 0.44,
      b = sin(t * 2) * 7,
      y = 560 + b
    c.lineWidth = 9
    c.strokeStyle = K
    c.lineJoin = 'round'
    c.lineCap = 'round'
    ell(c, x, 846, 185, 20, '#38406f2b')
    const E = (X, Y, a, q, f, r = 0) => {
      c.fillStyle = f
      c.beginPath()
      c.ellipse(X, Y, a, q, r, 0, TAU)
      c.fill()
      c.stroke()
    }
    E(x + 122, y + 200, 34, 32, '#fff')
    E(x, y + 182, 124, 112 - b * 0.5, '#fff')
    ell(c, x, y + 205, 72, 72, '#fff1df')
    E(x - 66, 846, 50, 24, '#fff')
    E(x + 66, 846, 50, 24, '#fff')
    ;[
      [-1, -0.16],
      [1, 0.2],
    ].forEach(([s, r]) => {
      c.save()
      c.translate(x + s * 58, y - 108)
      c.rotate(r + sin(t * 1.7 + s) * 0.09 + (s > 0 ? Math.max(0, sin(t * 0.7) - 0.6) * 0.9 : 0))
      E(0, -108, 39, 122, '#fff')
      ell(c, 0, -100, 19, 86, '#ffb7c8')
      c.restore()
    })
    E(x, y, 172, 140, '#fff')
    const bl = wrap(t, 3.7) < 0.14
    ;[-1, 1].forEach((s) => {
      if (bl) {
        c.beginPath()
        c.moveTo(x + s * 68 - 15, y + 4)
        c.lineTo(x + s * 68 + 15, y + 4)
        c.stroke()
      } else {
        ell(c, x + s * 68, y + 2, 17, 23, K)
        disc(c, x + s * 68 + 6, y - 7, 7, '#fff')
        disc(c, x + s * 68 - 5, y + 10, 3.5, '#fff')
      }
      ell(c, x + s * 113, y + 46, 25, 16, '#ffb0c4')
    })
    c.fillStyle = '#ff8fab'
    c.beginPath()
    c.ellipse(x, y + 34, 12, 8, 0, 0, TAU)
    c.fill()
    c.lineWidth = 7
    c.beginPath()
    c.moveTo(x - 20, y + 55)
    c.quadraticCurveTo(x - 9, y + 67, x, y + 53)
    c.quadraticCurveTo(x + 9, y + 67, x + 20, y + 55)
    c.stroke()
    car(x + 8, y + 186, 1.55, 0.35 + sin(t * 2) * 0.05, 1, true)
    c.lineWidth = 9
    E(x - 52, y + 176, 37, 27, '#fff', 0.35)
    E(x + 66, y + 192, 37, 27, '#fff', -0.35)
    for (let i = 0; i < 4; i++) {
      const p = wrap(t * 0.24 + i / 4, 1),
        hx = x + 195 + sin(p * 6 + i * 2) * 24 + i * 13,
        Y = 430 - p * 220,
        s = (11 + i * 3) * (1 - p * 0.25)
      c.globalAlpha = sin(p * Math.PI)
      c.fillStyle = '#ff86a6'
      c.beginPath()
      c.moveTo(hx, Y + s)
      c.bezierCurveTo(hx - s * 2, Y - s * 0.4, hx - s * 0.8, Y - s * 1.6, hx, Y - s * 0.5)
      c.bezierCurveTo(hx + s * 0.8, Y - s * 1.6, hx + s * 2, Y - s * 0.4, hx, Y + s)
      c.fill()
      c.globalAlpha = 1
    }
  },
}
