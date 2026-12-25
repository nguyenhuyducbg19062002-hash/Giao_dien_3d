import { expect, it } from 'vitest'
import { cauLichKeTiep } from './lich-ke-tiep.js'

const lich = [{ ngay: '2026-12-26', bd: 1050, kt: 1125, ten: 'Tập thân trên', lap: 'khong' }]
const luc = (gio, phut = 0) => new Date(2026, 11, 26, gio, phut)

it.each([
  [lich, luc(8), 'Tập thân trên lúc 17:30'],
  [lich, luc(17, 30), 'Tập thân trên đang diễn ra'],
  [lich, luc(18, 45), 'Hôm nay đã xong hết lịch'],
  [[], luc(8), 'Hôm nay chưa có lịch'],
])('câu lịch kế tiếp %#', (ds, d, cau) => expect(cauLichKeTiep(ds, d)).toBe(cau))
