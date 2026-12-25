/* Phím tắt của cửa sổ Tệp. Trả tên việc cần làm, hoặc null. */
const CTRL = { a: 'chon-het', c: 'chep', x: 'cat', v: 'dan', f: 'tim' }
const ALT = { ArrowLeft: 'lui', ArrowRight: 'tien', ArrowUp: 'len' }
const TRON = {
  F2: 'doi-ten',
  F5: 'tai-lai',
  Delete: 'xoa',
  Enter: 'mo',
  ' ': 'xem',
  Backspace: 'len',
  Escape: 'bo-chon',
  ContextMenu: 'menu',
}

export function viecCuaPhim({ key, ctrlKey, altKey, shiftKey }) {
  if (ctrlKey && altKey) return null
  if (ctrlKey && shiftKey) return key.toLowerCase() === 'n' ? 'thu-muc-moi' : null
  if (ctrlKey) return CTRL[key.toLowerCase()] ?? null
  if (altKey) return ALT[key] ?? null
  if (shiftKey) return key === 'F10' ? 'menu' : null
  return TRON[key] ?? null
}
