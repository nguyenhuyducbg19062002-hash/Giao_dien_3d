import { computed, ref, shallowRef, watch } from 'vue'
import { doc, gui } from '@/api.js'
import { cauHinh } from '@/chung/cau-hinh.js'
import { KHAY, KHAY_TAM, chaCua, cungCho, dacBiet, loc, sapXep } from './duong-dan.js'

const CHO_GO_XONG = 350

/** Đang ở thư mục nào, có gì trong đó, đi tới, quay lại, tìm. */
export function dungDuyet({ noi: bao }) {
  const goc = ref([])
  const noi = ref('')
  const cha = ref(null)
  const muc = shallowRef([])
  const catBot = ref(false)
  const dangTai = ref(false)
  const daLui = ref([])
  const daTien = ref([])
  const chu = ref('')
  const kieuSap = ref('moi')
  const timSau = shallowRef(null)
  const dangTim = ref(false)
  let luot = 0
  let luotTim = 0
  let dangDi = 0
  let hen

  const ds = computed(() => sapXep(timSau.value?.muc ?? loc(muc.value, chu.value), kieuSap.value))
  const dsGoc = computed(() => [...goc.value, KHAY_TAM])

  async function docNoi(d) {
    if (d !== KHAY) return gui('tep/xem', { duong: d })
    const ds = cauHinh.khayTep
    return { duong: KHAY, cha: null, muc: ds.length ? (await gui('tep/thong-tin', { duong: ds })).muc : [] }
  }

  async function tai(d) {
    const l = ++luot
    dangTai.value = true
    try {
      const k = await docNoi(d)
      if (l !== luot) return false
      noi.value = k.duong
      cha.value = k.cha ?? null
      muc.value = k.muc
      catBot.value = !!k.catBot
      return true
    } catch (e) {
      if (l === luot) bao(e.message)
      return false
    } finally {
      if (l === luot) dangTai.value = false
    }
  }

  async function di(d) {
    dangDi++
    try {
      return await tai(d)
    } finally {
      dangDi--
    }
  }

  /** Không mở được thì vẫn ở chỗ cũ. */
  async function mo(d) {
    const cu = noi.value
    if (!(await di(d))) return
    chu.value = ''
    if (cu && !cungCho(cu, noi.value)) {
      daLui.value = [...daLui.value, cu]
      daTien.value = []
    }
  }
  async function buoc(tu, sang) {
    const d = tu.value.at(-1)
    const cu = noi.value
    if (!d || !(await di(d))) return
    chu.value = ''
    tu.value = tu.value.slice(0, -1)
    sang.value = [...sang.value, cu]
  }
  const lui = () => buoc(daLui, daTien)
  const tien = () => buoc(daTien, daLui)
  const len = () => (cha.value ? mo(cha.value) : lui())

  async function taiLai() {
    // đang đi sang thư mục khác mà đọc lại chỗ cũ thì lần đi đó bị bỏ
    if (noi.value && !dangDi) await tai(noi.value)
    if (timSau.value) await tim()
  }

  async function tim() {
    const l = ++luotTim
    const d = noi.value
    dangTim.value = true
    try {
      const k = await gui('tep/tim', { duong: d, chu: chu.value })
      if (l !== luotTim) return
      const kem = k.muc.map((m) => (cungCho(chaCua(m.duong), d) ? m : { ...m, noi: chaCua(m.duong) }))
      timSau.value = { ...k, muc: kem }
    } catch (e) {
      if (l === luotTim) bao(e.message)
    } finally {
      if (l === luotTim) dangTim.value = false
    }
  }
  watch(chu, (c) => {
    clearTimeout(hen)
    luotTim++
    timSau.value = null
    dangTim.value = false
    if (c.trim().length > 1 && !dacBiet(noi.value)) hen = setTimeout(tim, CHO_GO_XONG)
  })
  watch(
    () => cauHinh.khayTep,
    () => noi.value === KHAY && tai(KHAY),
  )

  const taiGoc = async () => (goc.value = await doc('tep/goc'))

  return {
    ...{ goc, dsGoc, noi, cha, muc, ds, catBot, dangTai, daLui, daTien, chu, kieuSap, timSau, dangTim },
    ...{ mo, lui, tien, len, taiLai, taiGoc },
  }
}
