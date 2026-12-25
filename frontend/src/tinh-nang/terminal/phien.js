import { computed, onUnmounted, reactive, ref } from 'vue'
import { doc, dongCuaSo, gui, nghe } from '@/api.js'
import { catBot, gonCuoi, noiChu } from './dau-ra.js'

const DON_MAN_HINH = /^(cls|clear|clear-host)$/i

/**
 * Phiên PowerShell phía giao diện. Một mục là một lệnh:
 * { khoa, id, lenh, ten, noi: { thuMuc, nhanh }, doan, xong, daDung, dongPhien }.
 */
export function dungPhien() {
  const cacMuc = ref([])
  const noi = reactive({ thuMuc: '', nhanh: null })
  const hoiLai = ref(null)
  const loi = ref('')
  const dangChay = computed(() => cacMuc.value.some((m) => m.xong === null))
  let khoa = 0

  const them = (lenh, ten, id = null) => {
    cacMuc.value.push({ khoa: ++khoa, id, lenh, ten, noi: { ...noi }, doan: [], xong: null })
    return cacMuc.value.at(-1)
  }

  /* tin đầu tiên có thể tới trước khi lời gọi chạy lệnh kịp trả mã */
  const timMuc = (id) => {
    const m = cacMuc.value.findLast((x) => x.id === id || (x.id === null && x.xong === null))
    if (m) m.id = id
    return m
  }

  const boNghe = nghe('terminal', (t) => {
    const m = timMuc(t.id)
    if (t.chu !== undefined) {
      if (!m) return
      noiChu(m.doan, t.chu, !!t.loi)
      catBot(cacMuc.value)
      return
    }
    Object.assign(noi, { thuMuc: t.thuMuc, nhanh: t.nhanh })
    if (!m) return
    gonCuoi(m.doan)
    Object.assign(m, { xong: t.xong, daDung: !!t.daDung, dongPhien: !!t.dongPhien })
  })
  onUnmounted(boNghe)

  doc('terminal').then((d) => {
    Object.assign(noi, { thuMuc: d.thuMuc, nhanh: d.nhanh })
    // cửa sổ đóng rồi mở lại trong lúc lệnh vẫn chạy
    if (d.dangChay && !dangChay.value) them(d.lenh, null, d.id)
  })

  async function thu(viec) {
    loi.value = ''
    try {
      return await viec()
    } catch (e) {
      loi.value = e.message
    }
  }

  async function chay(lenh, { ten = null, dongY = false } = {}) {
    lenh = lenh.trim()
    hoiLai.value = null
    if (!lenh || dangChay.value) return
    if (DON_MAN_HINH.test(lenh)) return void (cacMuc.value = [])
    if (/^exit$/i.test(lenh)) return dongCuaSo('terminal')
    const m = them(lenh, ten)
    const boMuc = () => (cacMuc.value = cacMuc.value.filter((x) => x.khoa !== m.khoa))
    const r = await thu(() => gui('terminal/chay', { lenh, dongY }))
    if (r?.id) m.id = r.id
    else boMuc()
    if (r?.hoiLai) hoiLai.value = { lenh, ten, lyDo: r.hoiLai }
  }

  function traLoi(chu) {
    noiChu(cacMuc.value.findLast((m) => m.xong === null).doan, chu + '\n')
    return thu(() => gui('terminal/nhap', { chu }))
  }

  const dung = () => dangChay.value && thu(() => gui('terminal/dung'))
  const don = () => (cacMuc.value = cacMuc.value.filter((m) => m.xong === null))

  return { cacMuc, noi, hoiLai, loi, dangChay, chay, traLoi, dung, don }
}
