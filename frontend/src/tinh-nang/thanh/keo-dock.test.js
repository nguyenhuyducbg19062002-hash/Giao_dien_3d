import { expect, it } from 'vitest'
import { ghepThuTu } from './keo-dock.js'

it('kéo đổi chỗ không làm mất ứng dụng ghim đang chưa hiện', () => {
  expect(ghepThuTu(['a', 'w:chuaTai', 'b'], ['b', 'a'], 'a')).toEqual(['b', 'a', 'w:chuaTai'])
})

it('kéo ra ngoài thì chỉ bỏ đúng ứng dụng đó', () => {
  expect(ghepThuTu(['a', 'w:chuaTai', 'b'], ['b'], 'a')).toEqual(['b', 'w:chuaTai'])
})
