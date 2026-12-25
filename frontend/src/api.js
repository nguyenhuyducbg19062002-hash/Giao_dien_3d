/* Cửa duy nhất sang Java. */
const nguoiNghe = new Map()

export class LoiJava extends Error {}

async function goi(kieu, ten, than) {
  const r = await fetch('/api/' + ten, {
    method: kieu,
    body: than === undefined ? undefined : JSON.stringify(than),
  })
  const d = await r.json()
  if (!r.ok) throw new LoiJava(d?.loi || 'Không gọi được ' + ten)
  return d
}

export const doc = (ten) => goi('GET', ten)
export const gui = (ten, than = {}) => goi('POST', ten, than)
export const luu = (khoa, giaTri) => goi('PUT', 'cau-hinh', { khoa, giaTri })

/** Gửi nguyên tệp theo dòng, không dồn vào bộ nhớ. */
export async function guiTep(ten, thamSo, tep) {
  const r = await fetch(`/api/${ten}?${new URLSearchParams(thamSo)}`, { method: 'POST', body: tep })
  const d = await r.json()
  if (!r.ok) throw new LoiJava(d?.loi || 'Không gửi được tệp')
  return d
}

export const moCuaSo = (ten, thamSo = null) => gui('cua-so/mo', { ten, thamSo })
export const dongCuaSo = (ten) => gui('cua-so/dong', { ten })
export const moLienKet = (url) => gui('mo-lien-ket', { url })

/** Nghe tin Java báo sang (xem NhanChromium.bao). Trả về hàm thôi nghe. */
export function nghe(viec, ham) {
  if (!nguoiNghe.has(viec)) nguoiNghe.set(viec, new Set())
  nguoiNghe.get(viec).add(ham)
  return () => nguoiNghe.get(viec).delete(ham)
}

globalThis.nhanTuJava = (viec, duLieu) => {
  for (const h of nguoiNghe.get(viec) ?? []) h(duLieu)
}

// Java sắp đóng cửa sổ: cho mọi nơi đang gom chữ lưu nốt, như khi trình duyệt rời trang
if (globalThis.window) nghe('sap-dong', () => window.dispatchEvent(new Event('pagehide')))
