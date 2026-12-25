import { expect, it } from 'vitest'
import { taoLichSu } from './lich-su.js'

it('mũi tên lên xuống lật lệnh cũ, giữ chữ đang gõ dở', () => {
  const l = taoLichSu(3)
  expect(l.len('dở')).toBe('dở')
  for (const x of ['a', 'b', 'b', 'c', 'd']) l.them(x)
  expect([l.len('dở'), l.len('d'), l.len('c'), l.len('b')]).toEqual(['d', 'c', 'b', 'b'])
  expect([l.xuong('b'), l.xuong('c'), l.xuong('d'), l.xuong('dở')]).toEqual(['c', 'd', 'dở', 'dở'])
})
