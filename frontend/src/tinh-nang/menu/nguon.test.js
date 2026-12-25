import { beforeEach, expect, it, vi } from 'vitest'
import { gui } from '@/api.js'
import { VIEC_NGUON, VIEC_NHIP_NGAY } from './nguon.js'

vi.mock('@/api.js', () => ({ gui: vi.fn() }))
beforeEach(() => gui.mockClear())

it('việc làm mất ứng dụng đang mở đều phải hỏi lại', () => {
  const canHoi = VIEC_NGUON.filter((v) => v.hoi).map((v) => v.ten)
  expect(canHoi).toEqual(['Ngủ đông', 'Đăng xuất', 'Khởi động lại', 'Tắt máy'])
})

it('mỗi dòng gọi đúng một lệnh', () => {
  for (const v of [...VIEC_NGUON, ...VIEC_NHIP_NGAY]) v.lam()
  expect(gui.mock.calls).toEqual([
    ['nguon', { viec: 'khoa' }],
    ['nguon', { viec: 'ngu' }],
    ['nguon', { viec: 'ngu-dong' }],
    ['nguon', { viec: 'dang-xuat' }],
    ['nguon', { viec: 'khoi-dong-lai' }],
    ['nguon', { viec: 'tat' }],
    ['che-do', { nhipNgay: false }],
    ['thoat'],
  ])
})
