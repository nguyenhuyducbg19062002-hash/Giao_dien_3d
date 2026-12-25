import { beforeEach, expect, it, vi } from 'vitest'

const daLuu = []
let luuCham
vi.mock('@/api.js', () => ({
  doc: vi.fn(),
  nghe: vi.fn(),
  luu: vi.fn((khoa, v) => {
    daLuu.push(structuredClone(JSON.parse(JSON.stringify(v))))
    return luuCham ?? Promise.resolve()
  }),
}))
const { cauHinh } = await import('@/chung/cau-hinh.js')
const { dsLich, ghiNgay, go, khiLoiLuu, sua, them } = await import('./kho-lich.js')

const ten = () => dsLich.value.map((l) => l.ten)
const datTen = (t) => (l) => ({ ...l, ten: t })
const xongHet = () => vi.advanceTimersByTimeAsync(0)

beforeEach(async () => {
  vi.useFakeTimers()
  await xongHet()
  daLuu.length = 0
  luuCham = undefined
  cauHinh.lich = [
    { id: 'a', ten: 'A' },
    { id: 'b', ten: 'B' },
  ]
})

it('gõ chữ hiện ngay nhưng chỉ ghi một lần khi ngừng gõ', async () => {
  for (const t of ['H', 'Họ', 'Học']) go('a', 'ten', datTen(t))
  expect(ten()).toEqual(['Học', 'B'])
  expect(daLuu).toHaveLength(0)
  await vi.advanceTimersByTimeAsync(600)
  expect(daLuu.map((d) => d[0].ten)).toEqual(['Học'])
})
it('đang gõ dở mà tạo lịch khác thì tên vẫn được lưu', async () => {
  go('a', 'ten', datTen('Tên dở'))
  them({ id: 'c', ten: 'C' })
  await xongHet()
  expect(daLuu.at(-1).map((l) => l.ten)).toEqual(['Tên dở', 'B', 'C'])
})
it('cửa sổ khác đổi lịch trong lúc gõ: giữ cả hai', async () => {
  go('a', 'ten', datTen('Gõ'))
  cauHinh.lich = [
    { id: 'a', ten: 'A' },
    { id: 'b', ten: 'B2' },
  ]
  ghiNgay()
  await xongHet()
  expect(daLuu.at(-1).map((l) => l.ten)).toEqual(['Gõ', 'B2'])
})
it('Java báo lại bản cũ khi đang ghi thì không mất thay đổi mới', async () => {
  let xong
  luuCham = new Promise((r) => (xong = r))
  sua('a', datTen('1'))
  sua('a', datTen('2'))
  cauHinh.lich = daLuu[0]
  sua('b', datTen('3'))
  expect(ten()).toEqual(['2', '3'])
  luuCham = undefined
  xong()
  await xongHet()
  expect(ten()).toEqual(['2', '3'])
  expect(daLuu.at(-1).map((l) => l.ten)).toEqual(['2', '3'])
})
it('không lưu được thì báo và giữ thay đổi trên màn hình', async () => {
  const bao = vi.fn()
  khiLoiLuu(bao)
  luuCham = Promise.reject(new Error('x'))
  sua('a', datTen('Mới'))
  await xongHet()
  expect(bao).toHaveBeenCalledOnce()
  expect(ten()[0]).toBe('Mới')
})
