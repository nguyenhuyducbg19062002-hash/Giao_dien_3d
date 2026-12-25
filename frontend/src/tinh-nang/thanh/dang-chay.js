/** Khóa gộp các cửa sổ của cùng một ứng dụng. */
export const khoaCua = (c) => c.ungDung ?? c.nhom

/** Cửa sổ của một ứng dụng, thứ tự cố định để bấm nhiều lần thì chuyển vòng qua đủ các cửa sổ. */
export const cuaSoCua = (dangMo, khoa) =>
  dangMo
    .filter((c) => khoaCua(c) === khoa)
    .sort((a, b) => String(a.tay).localeCompare(String(b.tay), 'en', { numeric: true }))

/**
 * Ứng dụng đang mở mà chưa ghim. Windows trả danh sách theo cửa sổ nào ở trên,
 * nên giữ thứ tự cũ, ứng dụng mới mở đứng cuối, để biểu tượng không nhảy chỗ.
 */
export function gopDangChay(dangMo, daGhim, cu, tim) {
  const co = new Map()
  for (const c of dangMo) {
    const khoa = khoaCua(c)
    if (daGhim.includes(khoa) || co.has(khoa)) continue
    const a = tim(c.ungDung)
    const anh = a?.anh ?? '/api/anh/cua-so?tay=' + c.tay
    co.set(khoa, { id: khoa, ten: a?.ten ?? c.ten, anh, ghimDuoc: !!a })
  }
  const truoc = cu.map((a) => a.id).filter((id) => co.has(id))
  return [...new Set([...truoc, ...co.keys()])].map((id) => co.get(id))
}
