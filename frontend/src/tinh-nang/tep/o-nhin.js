/* Chỉ vẽ những hàng đang nhìn thấy, nên thư mục vài nghìn tệp vẫn mượt. */
export const soCotVua = (rong, oNhoNhat, khe) => Math.max(1, Math.floor((rong + khe) / (oNhoNhat + khe)))

export function oNhin({ tong, cot, caoHang, cuon, cao, du = 3 }) {
  const hang = Math.ceil(tong / cot)
  const dau = Math.min(Math.max(0, Math.floor(cuon / caoHang) - du), Math.max(0, hang - 1))
  const cuoi = Math.min(hang, Math.ceil((cuon + cao) / caoHang) + du)
  return { tu: dau * cot, den: Math.min(tong, cuoi * cot), dem: dau * caoHang, caoTong: hang * caoHang }
}

/** Chỗ cuộn mới để hàng chứa mục i nằm gọn trong khung. */
export function cuonToi(i, { cot, caoHang, cuon, cao }) {
  const tren = Math.floor(i / cot) * caoHang
  if (tren < cuon) return tren
  return tren + caoHang > cuon + cao ? tren + caoHang - cao : cuon
}
