import { expect, it } from 'vitest'
import { cuaSoCua, gopDangChay } from './dang-chay.js'

const cua = (tay, ungDung, nhom = ungDung) => ({ tay, ungDung, nhom, ten: 'Cửa ' + tay })
const tim = (id) => (id === 'w:A' ? { ten: 'A', anh: 'a.png' } : undefined)

it('đổi cửa sổ đang dùng không làm biểu tượng nhảy chỗ', () => {
  const [a, b, c] = [cua('1', 'w:A'), cua('2', 'w:B'), cua('3', 'w:C')]
  const dau = gopDangChay([a, b], [], [], tim)
  const sau = gopDangChay([c, b, a], [], dau, tim)
  expect(sau.map((x) => x.id)).toEqual(['w:A', 'w:B', 'w:C'])
})

it('gộp cửa sổ cùng ứng dụng, bỏ ứng dụng đã ghim, đóng thì biến mất', () => {
  const ds = [cua('1', 'w:A'), cua('2', 'w:A'), cua('3', 'w:B'), cua('4', null, 'game.exe')]
  const ra = gopDangChay(ds, ['w:B'], [{ id: 'w:Cu' }], tim)
  expect(ra.map((x) => [x.id, x.ten, x.ghimDuoc])).toEqual([
    ['w:A', 'A', true],
    ['game.exe', 'Cửa 4', false],
  ])
})

it('cửa sổ của một ứng dụng giữ thứ tự cố định', () => {
  const ds = [cua('100', 'w:A'), cua('9', 'w:A'), cua('20', 'w:A')]
  expect(cuaSoCua(ds, 'w:A').map((c) => c.tay)).toEqual(['9', '20', '100'])
})
