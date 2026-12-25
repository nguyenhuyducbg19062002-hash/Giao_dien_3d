/** Dọn đường dẫn dán từ Explorer (Sao chép dưới dạng đường dẫn có dấu ngoặc kép). */
export const donDuong = (chu) =>
  chu
    .trim()
    .replace(/^"+|"+$/g, '')
    .trim()

export const laTepCai = (duong) => /(^|[\\/])NhipNgay-Setup-[^\\/]+\.exe$/i.test(duong)

const so = (ban) => (/^\d+(\.\d+)*$/.test(ban ?? '') ? ban.split('.').map(Number) : null)

/** So bản tìm thấy với bản đang dùng: 'moi' | 'nay' | 'cu', hoặc null khi không so được. */
export function soBan(ban, dangDung) {
  const [a, b] = [so(ban), so(dangDung)]
  if (!a || !b) return null
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    const lech = (a[i] ?? 0) - (b[i] ?? 0)
    if (lech) return lech > 0 ? 'moi' : 'cu'
  }
  return 'nay'
}
