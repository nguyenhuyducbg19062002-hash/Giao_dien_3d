/* Việc cần làm, bài tập và phần đã đánh dấu của từng ngày. Mọi hàm trả bản mới. */
export const TRONG = { viec: [], hiep: [] }
export const xongCua = (l, ngay) => ({ ...TRONG, ...l.xong?.[ngay] })
const maHiep = (bai, hiep) => bai + ',' + hiep
const bat = (ds, x) => (ds.includes(x) ? ds.filter((y) => y !== x) : [...ds, x])
const boO = (ds, i) => ds.filter((_, k) => k !== i)
const thayO = (ds, i, v) => ds.map((x, k) => (k === i ? v : x))

const doiXong = (l, ngay, phan, x) => {
  const cu = xongCua(l, ngay)
  return { ...l, xong: { ...l.xong, [ngay]: { ...cu, [phan]: bat(cu[phan], x) } } }
}
export const batViec = (l, ngay, i) => doiXong(l, ngay, 'viec', i)
export const batHiep = (l, ngay, bai, hiep) => doiXong(l, ngay, 'hiep', maHiep(bai, hiep))
export const hiepDaXong = (l, ngay, bai, hiep) => xongCua(l, ngay).hiep.includes(maHiep(bai, hiep))

/* Phần đã xong ghi theo chỉ số, nên xóa một mục phải dời chỉ số của mọi ngày. */
const doiMoiNgay = (xong, phan, ham) =>
  Object.fromEntries(
    Object.entries(xong ?? {}).map(([n, x]) => [
      n,
      { ...TRONG, ...x, [phan]: (x[phan] ?? []).map(ham).filter((v) => v !== null) },
    ]),
  )
const lui = (so, bo) => (so === bo ? null : so > bo ? so - 1 : so)

export const themViec = (l, ten) => ({ ...l, viec: [...(l.viec ?? []), ten] })
export const suaViec = (l, i, ten) => ({ ...l, viec: thayO(l.viec, i, ten) })
export const xoaViec = (l, i) => ({
  ...l,
  viec: boO(l.viec, i),
  xong: doiMoiNgay(l.xong, 'viec', (v) => lui(v, i)),
})

export const themBai = (l, ten) => ({
  ...l,
  baiTap: [...(l.baiTap ?? []), { ten, nghi: 60, hiep: ['10 lần', '10 lần', '10 lần'] }],
})
export const suaBai = (l, i, phan) => ({ ...l, baiTap: thayO(l.baiTap, i, { ...l.baiTap[i], ...phan }) })
export const themHiep = (l, i) =>
  suaBai(l, i, { hiep: [...l.baiTap[i].hiep, l.baiTap[i].hiep.at(-1) ?? '10 lần'] })
export const suaHiep = (l, i, j, chu) => suaBai(l, i, { hiep: thayO(l.baiTap[i].hiep, j, chu) })
export const xoaBai = (l, i) => ({
  ...l,
  baiTap: boO(l.baiTap, i),
  xong: doiMoiNgay(l.xong, 'hiep', (v) => {
    const [bai, hiep] = v.split(',').map(Number)
    const moi = lui(bai, i)
    return moi === null ? null : maHiep(moi, hiep)
  }),
})
export function xoaHiep(l, i, j) {
  if (l.baiTap[i].hiep.length === 1) return xoaBai(l, i)
  return {
    ...suaBai(l, i, { hiep: boO(l.baiTap[i].hiep, j) }),
    xong: doiMoiNgay(l.xong, 'hiep', (v) => {
      const [bai, hiep] = v.split(',').map(Number)
      if (bai !== i) return v
      const moi = lui(hiep, j)
      return moi === null ? null : maHiep(i, moi)
    }),
  }
}

export const coBaiTap = (l) => l.loai === 'gym' && !!l.baiTap?.length
export function demHiep(l, ngay) {
  const tong = l.baiTap.reduce((n, b) => n + b.hiep.length, 0)
  const xong = l.baiTap.reduce((n, b, i) => n + b.hiep.filter((_, j) => hiepDaXong(l, ngay, i, j)).length, 0)
  return { xong, tong, phan: tong ? xong / tong : 0 }
}

/* '10 × 14 kg' ↔ { so: 10, donVi: 'lần', kg: 14 }; '45 giây' ↔ { so: 45, donVi: 'giây', kg: null } */
export const DON_VI = ['lần', 'giây', 'phút']
const MAU_HIEP = /^(\d+)(?:\s*(lần|giây|phút))?(?:\s*×\s*(\d+(?:[.,]\d+)?)\s*kg)?$/
export function tachHiep(chu) {
  const k = MAU_HIEP.exec(chu.trim())
  if (!k) return null
  return { so: Number(k[1]), donVi: k[2] ?? 'lần', kg: k[3] ? Number(k[3].replace(',', '.')) : null }
}
export function ghepHiep({ so, donVi, kg }) {
  if (!kg) return so + ' ' + donVi
  return so + (donVi === 'lần' ? '' : ' ' + donVi) + ' × ' + String(kg).replace('.', ',') + ' kg'
}
export const tomTatBai = (b) => {
  const khac = [...new Set(b.hiep)]
  return khac.join(', ') + (b.nghi ? '; nghỉ ' + b.nghi + ' giây' : '')
}
