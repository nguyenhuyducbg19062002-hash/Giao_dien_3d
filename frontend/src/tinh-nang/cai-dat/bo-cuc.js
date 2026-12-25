/* Các kiểu bố cục chọn nhanh, chỉ gồm phần nhìn thấy; cỡ biểu tượng giữ nguyên. */
export const KIEU_SAN = [
  { ten: 'Kiểu Mac', bo: { dock: 'duoi', wid: 'phai', icon: 'trai', anTren: false, anDock: false } },
  { ten: 'Kiểu Windows', bo: { dock: 'thanh', wid: 'phai', icon: 'trai', anTren: false, anDock: false } },
  { ten: 'Thanh dọc', bo: { dock: 'trai', wid: 'phai', icon: 'trai', anTren: false, anDock: false } },
  { ten: 'Tối giản', bo: { dock: 'duoi', wid: 'giua', icon: 'an', anTren: true, anDock: true } },
]

export const dangDung = (kieu, boCuc) => Object.keys(kieu.bo).every((k) => boCuc[k] === kieu.bo[k])

const doiBen = (ben) => (ben === 'trai' ? 'phai' : 'trai')

/** Phần thay đổi cần lưu. Giờ và biểu tượng không cùng một bên: thứ không vừa chọn tự sang bên kia. */
export function doiBoCuc(boCuc, doi) {
  const moi = { ...boCuc, ...doi }
  if (moi.wid !== moi.icon) return doi
  return 'icon' in doi ? { ...doi, wid: doiBen(moi.icon) } : { ...doi, icon: doiBen(moi.wid) }
}
