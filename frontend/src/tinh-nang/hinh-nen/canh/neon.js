import { rnd, many, TAU, sin, sky, glow, disc, rr, wrap, data } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#0c0a2a', 0.4, '#3a1d66', 0.66, '#b03a8f', 0.76, '#ff7ea8', 1, '#ff7ea8')
    glow(c, W * 0.45, 640, 560, '255,110,180', 0.55)
    const row = (seed, base, hm, col, win, p) => {
      const r = rnd(seed)
      let x = -20
      while (x < W) {
        const w = 50 + r() * 85,
          h = hm * (0.45 + r() * 0.75),
          y = base - h
        c.fillStyle = col
        c.fillRect(x, y, w + 1, h + 300)
        if (r() > 0.55) {
          c.fillRect(x + w * 0.45, y - 46, 4, 46)
          disc(c, x + w * 0.45 + 2, y - 46, 3, '#ff5577')
        }
        for (let wy = y + 14; wy < base - 8; wy += 17)
          for (let wx = x + 9; wx < x + w - 10; wx += 14)
            if (r() < p) {
              c.fillStyle = win[(r() * win.length) | 0]
              c.fillRect(wx, wy, 7, 9)
            }
        x += w + (r() > 0.75 ? 18 : 0)
      }
    }
    row(3, 720, 330, '#54307f', ['#ff9ed266', '#8ad8ff55'], 0.25)
    row(9, 735, 430, '#2c1b57', ['#ffd08a', '#7fe3ff', '#ff8fd0'], 0.27)
    row(14, 750, 300, '#150f36', ['#ffe0a0', '#6fe0ff', '#ff79c6'], 0.24)
    const g = c.createLinearGradient(0, 740, 0, 900)
    g.addColorStop(0, '#1a1040')
    g.addColorStop(1, '#090718')
    c.fillStyle = g
    c.fillRect(0, 742, W, 158)
  },
  fg(c, W, t) {
    const sg = [
      [0.13, 440, 'PHỞ', '255,95,120'],
      [0.31, 390, 'CÀ PHÊ', '90,225,255'],
      [0.5, 470, '24H', '255,205,90'],
      [0.66, 400, 'TRÀ ĐÁ', '190,120,255'],
    ]
    sg.forEach(([x, y, s, rgb], i) => {
      const f = sin(t * (1.1 + i * 0.3) + i * 5) > -0.96 ? 1 : 0.35,
        X = x * W,
        ch = s.replace(' ', '').split('')
      glow(c, X, y + ch.length * 18, 150, rgb, 0.42 * f)
      rr(c, X - 25, y - 12, 50, ch.length * 37 + 20, 9, '#0e0a26e8')
      c.strokeStyle = 'rgba(' + rgb + ',' + f + ')'
      c.lineWidth = 3
      c.beginPath()
      c.roundRect(X - 25, y - 12, 50, ch.length * 37 + 20, 9)
      c.stroke()
      c.font = '800 30px Nunito,sans-serif'
      c.textAlign = 'center'
      c.fillStyle = 'rgba(' + rgb + ',' + f + ')'
      ch.forEach((q, j) => c.fillText(q, X, y + 27 + j * 37))
      for (let k = 0; k < 13; k++) {
        const w = 46 + sin(t * 2.3 + k * 1.7 + i) * 20
        c.fillStyle = 'rgba(' + rgb + ',' + 0.3 * f * (1 - k / 13) + ')'
        c.fillRect(X - w / 2, 756 + k * 10, w, 5)
      }
    })
    many(9, 31, (r) => [r(), r(), r()]).forEach(([a, b, d], i) => {
      const dir = i % 2 ? 1 : -1,
        x = wrap(a * W + dir * t * (70 + d * 90), W + 300) - 150,
        y = 230 + b * 250
      const g = c.createLinearGradient(x, 0, x - dir * 110, 0),
        q = dir > 0 ? '255,235,190' : '255,80,110'
      g.addColorStop(0, 'rgba(' + q + ',.8)')
      g.addColorStop(1, 'rgba(' + q + ',0)')
      c.fillStyle = g
      c.fillRect(Math.min(x, x - dir * 110), y, 110, 2.5)
      disc(c, x, y + 1, 3.6, 'rgb(' + q + ')')
    })
    c.strokeStyle = 'rgba(190,215,255,.34)'
    c.lineWidth = 1.3
    c.beginPath()
    data('rain', () => many(190, 41, (r) => [r(), r(), r()])).forEach(([a, b, d]) => {
      const l = 16 + d * 28,
        y = wrap(b * 900 + t * (620 + d * 420), 960) - 40,
        x = wrap(a * W - t * 50, W)
      c.moveTo(x, y)
      c.lineTo(x - l * 0.09, y + l)
    })
    c.stroke()
    c.lineWidth = 1.2
    many(22, 43, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const p = wrap(t * 1.1 + d * 7, 1)
      c.strokeStyle = 'rgba(200,215,255,' + 0.4 * (1 - p) + ')'
      c.beginPath()
      c.ellipse(a * W, 770 + b * 120, p * 26, p * 7, 0, 0, TAU)
      c.stroke()
    })
  },
}
