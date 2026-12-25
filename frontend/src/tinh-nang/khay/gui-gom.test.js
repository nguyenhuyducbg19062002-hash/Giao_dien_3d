import { expect, test } from 'vitest'
import { guiGom } from './gui-gom.js'

const cham = () => {
  const daGui = []
  const xong = []
  const ham = (v) => {
    daGui.push(v)
    return new Promise((dong, tuChoi) => xong.push({ dong, tuChoi }))
  }
  return { daGui, xong, ham }
}
const nghi = () => new Promise((r) => setTimeout(r))

test('đang gửi thì chỉ giữ giá trị mới nhất', async () => {
  const { daGui, xong, ham } = cham()
  const gui = guiGom(ham)
  const dau = gui(1)
  gui(2)
  gui(3)
  expect(daGui).toEqual([1])
  xong[0].dong()
  await nghi()
  expect(daGui).toEqual([1, 3])
  xong[1].dong()
  await dau
})

test('lệnh giữa chừng lỗi vẫn gửi giá trị cuối, lệnh cuối lỗi thì báo', async () => {
  const { daGui, xong, ham } = cham()
  const gui = guiGom(ham)
  const dau = gui(1)
  gui(2)
  xong[0].tuChoi(new Error('nhiễu'))
  await nghi()
  expect(daGui).toEqual([1, 2])
  xong[1].tuChoi(new Error('hỏng'))
  await expect(dau).rejects.toThrow('hỏng')
  gui(5)
  expect(daGui).toEqual([1, 2, 5])
})
