import { rnd, many, TAU, sin, cos, sky, glow, disc, ell, rr, wrap } from '../ve.js'

export default {
  bg(c, W) {
    sky(c, W, 0, '#3a2a4f', 1, '#5a3950')
    const x = W * 0.16,
      w = W * 0.5
    rr(c, x - 20, 86, w + 40, 560, 22, '#7b4f4c')
    c.save()
    c.beginPath()
    c.roundRect(x, 106, w, 520, 10)
    c.clip()
    const g = c.createLinearGradient(0, 106, 0, 626)
    g.addColorStop(0, '#15214f')
    g.addColorStop(1, '#7a5a9b')
    c.fillStyle = g
    c.fillRect(x, 106, w, 520)
    disc(c, x + w * 0.78, 210, 38, '#fff0cc')
    glow(c, x + w * 0.78, 210, 190, '255,240,204', 0.35)
    const r = rnd(8)
    let q = x
    while (q < x + w) {
      const bw = 46 + r() * 60,
        bh = 120 + r() * 200
      c.fillStyle = '#1b1a44'
      c.fillRect(q, 626 - bh, bw, bh)
      for (let yy = 640 - bh; yy < 610; yy += 20)
        for (let xx = q + 8; xx < q + bw - 10; xx += 16)
          if (r() < 0.35) {
            c.fillStyle = r() > 0.4 ? '#ffd48a' : '#ff9fb8'
            c.fillRect(xx, yy, 8, 10)
          }
      q += bw + 5
    }
    many(26, 4, (r) => [x + r() * w, 430 + r() * 190, r()]).forEach(([a, b, d]) =>
      disc(
        c,
        a,
        b,
        9 + d * 20,
        ['rgba(255,200,120,.16)', 'rgba(255,140,190,.15)', 'rgba(140,210,255,.15)'][(d * 3) | 0],
      ),
    )
    c.restore()
    c.fillStyle = '#7b4f4c'
    c.fillRect(x + w / 2 - 7, 106, 14, 520)
    c.fillRect(x, 360, w, 12)
    ;[
      [0, 1],
      [1, -1],
    ].forEach(([p, s]) => {
      const X = p ? x + w + 26 : x - 26
      c.fillStyle = '#d9808c'
      c.beginPath()
      c.moveTo(X - s * 36, 64)
      c.lineTo(X + s * 122, 64)
      c.quadraticCurveTo(X + s * 92, 360, X + s * 8, 650)
      c.lineTo(X - s * 46, 650)
      c.fill()
      c.strokeStyle = '#b9606f'
      c.lineWidth = 5
      ;[14, 48, 80].forEach((k) => {
        c.beginPath()
        c.moveTo(X + s * k, 66)
        c.quadraticCurveTo(X + s * k * 0.75, 360, X + s * (k * 0.1 - 16), 648)
        c.stroke()
      })
    })
    rr(c, x - 110, 52, w + 220, 18, 9, '#e8b98a')
    c.fillStyle = '#a56a4b'
    c.fillRect(0, 738, W, 162)
    c.fillStyle = '#c98a5f'
    c.fillRect(0, 722, W, 24)
    const bx = x + w * 0.73
    ;[
      ['#e87d6c', 34],
      ['#6fb3a8', 27],
      ['#f0c067', 32],
    ].forEach(([f, h], i) => rr(c, bx - 88 + i * 9, 722 - [34, 61, 93][i], 176 - i * 20, h - 2, 5, f))
    const px = x - 10
    rr(c, px - 52, 640, 104, 84, 14, '#e9d9c4')
    c.strokeStyle = '#4f9a72'
    c.lineCap = 'round'
    for (let i = -3; i <= 3; i++) {
      c.lineWidth = 17
      c.beginPath()
      c.moveTo(px, 645)
      c.quadraticCurveTo(px + i * 16, 560, px + i * 37, 540 + Math.abs(i) * 22)
      c.stroke()
    }
    glow(c, W * 0.74, 560, 480, '255,196,110', 0.62)
  },
  fg(c, W, t) {
    const x = W * 0.16,
      w = W * 0.5
    c.save()
    c.beginPath()
    c.rect(x, 106, w, 520)
    c.clip()
    c.beginPath()
    c.moveTo(x + 96, 64)
    c.quadraticCurveTo(x + 66, 360, x - 18, 650)
    c.lineTo(x + w + 18, 650)
    c.quadraticCurveTo(x + w - 66, 360, x + w - 96, 64)
    c.clip()
    c.strokeStyle = 'rgba(205,225,255,.45)'
    c.lineWidth = 1.7
    c.beginPath()
    many(80, 51, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const Y = 100 + wrap(b * 560 + t * (260 + d * 220), 560),
        l = 11 + d * 17
      c.moveTo(x + a * w, Y)
      c.lineTo(x + a * w - 2, Y + l)
    })
    c.stroke()
    many(20, 53, (r) => [r(), r(), r()]).forEach(([a, b, d]) => {
      const Y = 106 + wrap(b * 520 + t * (5 + d * 15), 520)
      ell(c, x + a * w, Y, 3 + d * 2, 4 + d * 3, 'rgba(225,238,255,.55)')
    })
    c.restore()
    const lx = W * 0.74
    c.strokeStyle = '#3b2b45'
    c.lineWidth = 9
    c.beginPath()
    c.moveTo(lx, 722)
    c.lineTo(lx, 560)
    c.stroke()
    rr(c, lx - 48, 711, 96, 14, 7, '#3b2b45')
    c.fillStyle = '#ffdf9c'
    c.beginPath()
    c.moveTo(lx - 44, 478)
    c.lineTo(lx + 44, 478)
    c.quadraticCurveTo(lx + 60, 540, lx + 78, 572)
    c.lineTo(lx - 78, 572)
    c.quadraticCurveTo(lx - 60, 540, lx - 44, 478)
    c.fill()
    const X = x + w * 0.36,
      br = sin(t * 1.5) * 4,
      F = '#f3a65c'
    c.lineCap = 'round'
    c.strokeStyle = F
    c.lineWidth = 30
    c.beginPath()
    c.moveTo(X + 120, 704)
    c.bezierCurveTo(
      X + 205,
      712,
      X + 218,
      668 + sin(t * 1.1) * 22,
      X + 190 + sin(t * 1.1) * 18,
      628 + cos(t * 1.1) * 12,
    )
    c.stroke()
    c.fillStyle = F
    c.beginPath()
    c.moveTo(X - 150, 722)
    c.bezierCurveTo(X - 150, 600 - br, X + 140, 578 - br * 1.6, X + 158, 722)
    c.fill()
    c.strokeStyle = '#d98439'
    c.lineWidth = 9
    ;[
      [20, 0],
      [58, 7],
      [95, 24],
    ].forEach(([a, b]) => {
      c.beginPath()
      c.moveTo(X + a, 628 + b - br)
      c.quadraticCurveTo(X + a + 12, 650 + b, X + a + 5, 672 + b)
      c.stroke()
    })
    const hx = X - 108,
      H = 664 - br * 0.5
    ;[-1, 1].forEach((s) => {
      const e = s > 0 && sin(t * 0.9) > 0.93 ? -6 : 0
      c.fillStyle = F
      c.beginPath()
      c.moveTo(hx + s * 20, H - 46)
      c.lineTo(hx + s * 58, H - 86 + e)
      c.lineTo(hx + s * 66, H - 18)
      c.fill()
      c.fillStyle = '#ffc9b8'
      c.beginPath()
      c.moveTo(hx + s * 32, H - 46)
      c.lineTo(hx + s * 53, H - 70 + e)
      c.lineTo(hx + s * 57, H - 28)
      c.fill()
    })
    ell(c, hx, H, 73, 57, F)
    ell(c, hx, H + 23, 37, 25, '#fff0dd')
    c.strokeStyle = '#5c3b3f'
    c.lineWidth = 5
    ;[-1, 1].forEach((s) => {
      c.beginPath()
      c.arc(hx + s * 33, H - 3, 12, 0.25, Math.PI - 0.25)
      c.stroke()
    })
    c.fillStyle = '#e8727c'
    c.beginPath()
    c.ellipse(hx, H + 13, 7, 5, 0, 0, TAU)
    c.fill()
    c.lineWidth = 3.5
    c.beginPath()
    c.moveTo(hx - 11, H + 25)
    c.quadraticCurveTo(hx - 5, H + 31, hx, H + 22)
    c.quadraticCurveTo(hx + 5, H + 31, hx + 11, H + 25)
    c.stroke()
    ;[-1, 1].forEach((s) => ell(c, hx + s * 49, H + 19, 10, 6, 'rgba(240,110,110,.45)'))
    ell(c, hx + 14, 717, 32, 13, '#fff0dd')
    for (let i = 0; i < 3; i++) {
      const p = wrap(t * 0.17 + i / 3, 1)
      c.globalAlpha = sin(p * Math.PI)
      c.fillStyle = '#fff3da'
      c.font = '800 ' + (20 + p * 20) + 'px Nunito'
      c.fillText('z', hx - 62 - p * 36 + sin(p * 7) * 8, 585 - p * 95)
    }
    c.globalAlpha = 1
    const mx = x + w + 8
    rr(c, mx - 34, 662, 68, 62, 12, '#f2f2ec')
    c.strokeStyle = '#f2f2ec'
    c.lineWidth = 9
    c.beginPath()
    c.arc(mx + 38, 692, 16, -1.4, 1.4)
    c.stroke()
    c.fillStyle = '#e8727c'
    c.beginPath()
    c.arc(mx - 5, 690, 6, 0, TAU)
    c.arc(mx + 5, 690, 6, 0, TAU)
    c.fill()
    c.beginPath()
    c.moveTo(mx - 11, 692)
    c.lineTo(mx, 706)
    c.lineTo(mx + 11, 692)
    c.fill()
    c.lineWidth = 5
    for (let i = 0; i < 3; i++) {
      c.strokeStyle = 'rgba(255,255,255,.28)'
      c.beginPath()
      for (let k = 0; k < 9; k++) {
        const Y = 650 - k * 8
        c.lineTo(mx - 14 + i * 14 + sin(t * 1.7 + k * 0.6 + i) * 5, Y)
      }
      c.stroke()
    }
  },
}
