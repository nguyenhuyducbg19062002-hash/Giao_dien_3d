/* Chữ của một lệnh: [{ loi, chu, veDau }]. Chia khúc để in thêm chỉ phải vẽ lại khúc cuối. */
const KHUC = 4000
const GIU_LAI = 300000

/** Nối chữ vào cuối. "\r" đứng một mình nghĩa là viết đè dòng đang có (thanh tiến độ của npm, winget). */
export function noiChu(doan, chu, loi = false) {
  if (!doan.length) chu = chu.replace(/^[\r\n]+/, '')
  if (!chu) return
  let cuoi = doan.at(-1)
  if (!cuoi || cuoi.loi !== loi || (cuoi.chu.length > KHUC && cuoi.chu.endsWith('\n'))) {
    doan.push({ loi, chu: '', veDau: false })
    cuoi = doan.at(-1)
  }
  let { chu: co, veDau } = cuoi
  for (const p of chu.split(/(\r?\n|\r)/)) {
    if (!p) continue
    if (p === '\r') veDau = true
    else {
      const xuongDong = p.endsWith('\n')
      if (veDau && !xuongDong) co = co.slice(0, co.lastIndexOf('\n') + 1)
      co += xuongDong ? '\n' : p
      veDau = false
    }
  }
  cuoi.chu = co
  cuoi.veDau = veDau
}

/** Bỏ dòng trống PowerShell để lại ở cuối bảng. */
export function gonCuoi(doan) {
  while (doan.length && !doan.at(-1).chu.trim()) doan.pop()
  if (doan.length) doan.at(-1).chu = doan.at(-1).chu.trimEnd()
}

/** Bỏ bớt phần cũ nhất để cửa sổ không nặng dần. */
export function catBot(cacMuc, giuLai = GIU_LAI) {
  let du = cacMuc.reduce((t, m) => t + m.doan.reduce((n, d) => n + d.chu.length, 0), 0) - giuLai
  while (du > 0) {
    const m = cacMuc[0]
    if (m.doan.length > 1) {
      du -= m.doan.shift().chu.length
      m.daCat = true
    } else if (cacMuc.length > 1) du -= cacMuc.shift().doan[0]?.chu.length ?? 0
    else {
      m.doan[0].chu = m.doan[0].chu.slice(du)
      m.daCat = true
      return
    }
  }
}
