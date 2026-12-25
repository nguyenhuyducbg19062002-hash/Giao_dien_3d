/** Lệnh đã chạy, lật bằng mũi tên. Chữ đang gõ dở được giữ và trả lại khi đi hết về cuối. */
export function taoLichSu(toiDa = 200) {
  const ds = []
  let viTri = 0
  let dangGo = ''
  return {
    them(lenh) {
      if (ds.at(-1) !== lenh) ds.push(lenh)
      if (ds.length > toiDa) ds.shift()
      viTri = ds.length
    },
    len(chu) {
      if (viTri === ds.length) dangGo = chu
      if (viTri > 0) viTri--
      return ds[viTri] ?? chu
    },
    xuong(chu) {
      if (viTri === ds.length) return chu
      viTri++
      return ds[viTri] ?? dangGo
    },
  }
}
