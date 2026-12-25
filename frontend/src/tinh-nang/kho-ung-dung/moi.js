import { ref, watch } from 'vue'
import { nghe } from '@/api.js'
import { taiUngDung, tatCaUngDung } from '@/chung/ung-dung.js'

/** Danh sách đầu tiên là mốc; mã nào thấy sau đó là ứng dụng mới cài. */
export function xetMoi({ biet, moi }, ids) {
  if (!ids.length) return { biet, moi }
  if (!biet) return { biet: new Set(ids), moi }
  const them = ids.filter((id) => !biet.has(id))
  if (!them.length) return { biet, moi }
  return { biet: new Set([...biet, ...them]), moi: new Set([...moi, ...them]) }
}

export const cuaWindows = (a) => a.id.startsWith('w:')

/** Tự nạp lại khi cài hoặc gỡ ứng dụng; laMoi: ứng dụng mới cài, chưa mở lần nào từ cửa sổ này. */
export function dungUngDungMoi() {
  const so = ref({ biet: null, moi: new Set() })
  nghe('ung-dung', () => taiUngDung().catch(() => {}))
  watch(
    tatCaUngDung,
    (ds) =>
      (so.value = xetMoi(
        so.value,
        ds.filter(cuaWindows).map((a) => a.id),
      )),
    { immediate: true },
  )
  const daMo = (id) => (so.value = { ...so.value, moi: new Set([...so.value.moi].filter((x) => x !== id)) })
  return { laMoi: (id) => so.value.moi.has(id), daMo }
}
