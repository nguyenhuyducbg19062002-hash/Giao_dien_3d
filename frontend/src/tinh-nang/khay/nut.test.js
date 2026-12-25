import { expect, test } from 'vitest'
import { nutNhanh } from './nut.js'

const cauHinh = { anhSangDem: false, thongBao: { imLang: true } }
const may = { mang: 'day', tenMang: 'Mạng dây', boGo: 'VIE' }

test('đủ 14 nút, chỉ hai nút có trạng thái bật tắt', () => {
  const ds = nutNhanh(may, cauHinh)
  expect(ds).toHaveLength(14)
  expect(ds.filter((n) => 'bat' in n).map((n) => [n.id, n.bat])).toEqual([
    ['dem', false],
    ['im-lang', true],
  ])
  for (const n of ds) expect('bat' in n || n.con || n.lienKet, n.id).toBeTruthy()
})

test('không đọc được bộ gõ thì không hiện nút', () => {
  expect(nutNhanh({ ...may, boGo: null }, cauHinh).some((n) => n.id === 'bo-go')).toBe(false)
  expect(nutNhanh(null, cauHinh)).toHaveLength(13)
})

test('mất mạng thì nút mạng không sáng', () => {
  expect(nutNhanh({ mang: 'khong', tenMang: null }, cauHinh)[0]).toMatchObject({
    ten: 'Không có mạng',
    sang: false,
  })
})
