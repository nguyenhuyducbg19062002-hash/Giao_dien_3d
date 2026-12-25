const LE_NGOAI = 24
const LE_TRONG = 24
const VACH = 1.5
const TI_LE_NUT_THEM = 0.62
const CO_NHO_NHAT = 16

/** Cỡ biểu tượng và khe để cả thanh vừa chỗ. dai: bề dài cửa sổ; soO: ô biểu tượng, chưa kể nút thêm. */
export function coVua({ muon, dai, soO, soVach }) {
  const vua = (khe) => {
    const cho = dai - LE_NGOAI - LE_TRONG - soVach * VACH - khe * (soO + soVach)
    return Math.floor(cho / (soO + TI_LE_NUT_THEM))
  }
  if (vua(10) >= muon) return { co: muon, khe: 10 }
  if (vua(10) >= 36) return { co: vua(10), khe: 10 }
  return { co: Math.max(CO_NHO_NHAT, Math.min(muon, vua(5))), khe: 5 }
}
