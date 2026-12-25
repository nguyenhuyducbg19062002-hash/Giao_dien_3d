import { describe, expect, it } from 'vitest'
import { chiaLanGui, quaLon, tenDep, tuKeoTha } from './chon-tep.js'

const x = (duong, size = 1) => ({ duong, tep: { size } })

describe('chia tệp thành từng lần gửi', () => {
  it('thư mục có trang html là một gói, giữ mọi tệp đi kèm', () => {
    const { lan } = chiaLanGui([
      x('Bo/anh/a.png'),
      x('Bo/index.html'),
      x('Bo/a.js'),
      x('Bo/.git/x'),
      x('Bo/rong.txt', 0),
    ])
    expect(lan).toHaveLength(1)
    expect(lan[0].ten).toBe('Bo')
    expect(lan[0].tep.map((t) => t.duong)).toEqual(['Bo/anh/a.png', 'Bo/index.html', 'Bo/a.js'])
  })
  it('nhiều ảnh, video, zip thì mỗi tệp một lần; tệp lạ báo tên', () => {
    const { lan, bo } = chiaLanGui([x('a.PNG'), x('b.mp4'), x('c.zip'), x('d.exe')])
    expect(lan.map((l) => l.kieu)).toEqual(['goi', 'goi', 'zip'])
    expect(bo).toEqual(['d.exe'])
  })
  it('chặn trước gói trên 2 GB', () => {
    expect(quaLon({ tep: [x('a.png', 1.5e9), x('b.png', 1.5e9)] })).toBe(true)
    expect(quaLon({ tep: [x('a.mp4', 5e8)] })).toBe(false)
  })
})

describe('kéo thả', () => {
  it('đọc hết thư mục hơn 100 tệp dù mỗi lần trình duyệt chỉ trả một phần', async () => {
    const tep = (name) => ({ isFile: true, name, file: (xong) => xong({ size: 1, name }) })
    const phan = [Array.from({ length: 100 }, (_, i) => tep(i + '.png')), [tep('cuoi.png')], []]
    const thuMuc = {
      isFile: false,
      name: 'bo',
      createReader: () => ({ readEntries: (xong) => xong(phan.shift()) }),
    }
    const ds = await tuKeoTha({ items: [{ webkitGetAsEntry: () => thuMuc }], files: [] })
    expect(ds).toHaveLength(101)
    expect(ds.at(-1).duong).toBe('bo/cuoi.png')
  })
})

describe('tên đẹp', () => {
  it.each([
    ['AbCd123456-katana-ink_live-wallpaper.zip', 'Katana ink'],
    ['bo/biển đêm.JPG', 'Biển đêm'],
    ['Bản 1.5', 'Bản 1.5'],
    ['.png', 'Giao diện mới'],
  ])('%s thành %s', (vao, ra) => expect(tenDep(vao)).toBe(ra))
})
