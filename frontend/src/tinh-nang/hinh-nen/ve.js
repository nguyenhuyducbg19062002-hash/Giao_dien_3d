/* Hàm vẽ dùng chung cho các cảnh. Hệ tọa độ: cao 900, rộng W. */
export const rnd = (s) => () => {
  s = (s + 0x6d2b79f5) | 0
  let t = Math.imul(s ^ (s >>> 15), 1 | s)
  t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
  return ((t ^ (t >>> 14)) >>> 0) / 4294967296
}

export const many = (n, s, f) => {
  const r = rnd(s)
  return Array.from({ length: n }, (_, i) => f(r, i))
}

export const TAU = Math.PI * 2,
  sin = Math.sin,
  cos = Math.cos

export function sky(c, W, ...s) {
  const g = c.createLinearGradient(0, 0, 0, 900)
  for (let i = 0; i < s.length; i += 2) g.addColorStop(s[i], s[i + 1])
  c.fillStyle = g
  c.fillRect(0, 0, W, 900)
}

export function glow(c, x, y, r, rgb, a) {
  const g = c.createRadialGradient(x, y, 0, x, y, r)
  g.addColorStop(0, 'rgba(' + rgb + ',' + a + ')')
  g.addColorStop(0.4, 'rgba(' + rgb + ',' + a * 0.35 + ')')
  g.addColorStop(1, 'rgba(' + rgb + ',0)')
  c.fillStyle = g
  c.fillRect(x - r, y - r, r * 2, r * 2)
}

export function disc(c, x, y, r, f) {
  c.fillStyle = f
  c.beginPath()
  c.arc(x, y, r, 0, TAU)
  c.fill()
}

export function ell(c, x, y, a, b, f, rot = 0) {
  c.fillStyle = f
  c.beginPath()
  c.ellipse(x, y, a, b, rot, 0, TAU)
  c.fill()
}

export const hy = (x, y, a, s) => y - sin(x / 260 + s) * a - sin(x / 97 + s * 2.3) * a * 0.3

export function ridge(c, W, y, a, s, f, k = 1) {
  c.fillStyle = f
  c.beginPath()
  c.moveTo(0, 900)
  for (let x = 0; x <= W + 8; x += 8) c.lineTo(x, hy(x * k, y, a, s))
  c.lineTo(W, 900)
  c.fill()
}

export function pine(c, x, y, h, f, snow) {
  for (let i = 0; i < 4; i++) {
    const w = h * (0.13 + 0.075 * i),
      t = y - h + h * 0.2 * i,
      b = t + h * 0.36
    c.fillStyle = f
    c.beginPath()
    c.moveTo(x, t)
    c.quadraticCurveTo(x + w * 0.45, b - h * 0.08, x + w, b)
    c.quadraticCurveTo(x, b + h * 0.05, x - w, b)
    c.quadraticCurveTo(x - w * 0.45, b - h * 0.08, x, t)
    c.fill()
    if (snow) {
      c.fillStyle = snow
      c.beginPath()
      c.moveTo(x, t)
      c.quadraticCurveTo(x + w * 0.25, t + h * 0.1, x + w * 0.5, t + h * 0.2)
      c.quadraticCurveTo(x + w * 0.15, t + h * 0.15, x, t + h * 0.19)
      c.quadraticCurveTo(x - w * 0.2, t + h * 0.13, x - w * 0.5, t + h * 0.2)
      c.quadraticCurveTo(x - w * 0.25, t + h * 0.1, x, t)
      c.fill()
    }
  }
  c.fillStyle = f
  c.fillRect(x - h * 0.025, y - h * 0.06, h * 0.05, h * 0.08)
}

export function rr(c, x, y, w, h, r, f) {
  c.fillStyle = f
  c.beginPath()
  c.roundRect(x, y, w, h, r)
  c.fill()
}

export const wrap = (v, m) => ((v % m) + m) % m

export const D = {}

export const data = (k, f) => D[k] || (D[k] = f())
