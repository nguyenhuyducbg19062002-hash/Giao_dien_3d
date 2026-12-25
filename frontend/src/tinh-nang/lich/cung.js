/* Vòng cung mặt trời từ 5 giờ sáng đến 23 giờ. */
const DAU = 300
const DAI = 1080
function viTri(phut) {
  const f = Math.max(0, Math.min(1, (phut - DAU) / DAI))
  return [f * 100, 88 - 76 * Math.sin(Math.PI * f)]
}
export const DUONG_CUNG = 'M' + Array.from({ length: 61 }, (_, i) => viTri(DAU + i * 18).join(' ')).join('L')
export function cho(phut) {
  const [x, y] = viTri(phut)
  return { left: x + '%', top: y + '%' }
}
