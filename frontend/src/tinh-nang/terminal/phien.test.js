import { beforeEach, describe, expect, it, vi } from 'vitest'
import { effectScope } from 'vue'

const goi = vi.hoisted(() => ({ gui: null, tin: null, doc: null, dong: null }))
vi.mock('@/api.js', () => ({
  doc: () => Promise.resolve(goi.doc),
  gui: (...a) => goi.gui(...a),
  dongCuaSo: (t) => goi.dong(t),
  nghe: (viec, ham) => {
    goi.tin = ham
    return () => {}
  },
}))
const { dungPhien } = await import('./phien.js')

const mo = async () => {
  const p = effectScope().run(dungPhien)
  await Promise.resolve()
  return p
}

beforeEach(() => {
  goi.doc = { thuMuc: 'C:\\Users\\PC', nhanh: null, dangChay: false }
  goi.gui = vi.fn(async () => ({ id: 1 }))
  goi.dong = vi.fn()
})

describe('phiên terminal', () => {
  it('tin tới trước khi lời gọi trả mã vẫn vào đúng lệnh', async () => {
    let tra
    goi.gui = () => new Promise((r) => (tra = r))
    const p = await mo()
    const xong = p.chay('echo a')
    goi.tin({ id: 7, chu: 'a\r\n' })
    goi.tin({ id: 7, xong: 0, thuMuc: 'D:\\x', nhanh: 'main' })
    tra({ id: 7 })
    await xong
    expect(p.cacMuc.value[0]).toMatchObject({ id: 7, xong: 0, doan: [{ chu: 'a' }] })
    expect(p.noi).toEqual({ thuMuc: 'D:\\x', nhanh: 'main' })
    expect(p.dangChay.value).toBe(false)
  })
  it('lệnh mất dữ liệu phải hỏi lại, đồng ý mới chạy', async () => {
    goi.gui = vi.fn(async (ten, v) => (v.dongY ? { id: 1 } : { hoiLai: 'Xóa hẳn' }))
    const p = await mo()
    await p.chay('rm x')
    expect(p.cacMuc.value).toEqual([])
    expect(p.hoiLai.value).toEqual({ lenh: 'rm x', ten: null, lyDo: 'Xóa hẳn' })
    await p.chay('rm x', { dongY: true })
    expect(p.hoiLai.value).toBe(null)
    expect(p.dangChay.value).toBe(true)
  })
  it('đang chạy thì không gửi thêm lệnh; cls và exit không gửi sang PowerShell', async () => {
    const p = await mo()
    await p.chay('npm start')
    await p.chay('ls')
    expect(goi.gui).toHaveBeenCalledTimes(1)
    goi.tin({ id: 1, xong: 0, thuMuc: 'C:', nhanh: null })
    await p.chay('CLS')
    await p.chay('exit')
    expect(p.cacMuc.value).toEqual([])
    expect(goi.dong).toHaveBeenCalledWith('terminal')
    expect(goi.gui).toHaveBeenCalledTimes(1)
  })
  it('Java báo lỗi thì hiện câu lỗi, không treo ở đang chạy', async () => {
    goi.gui = async () => {
      throw new Error('Không mở được PowerShell')
    }
    const p = await mo()
    await p.chay('ls')
    expect(p.loi.value).toBe('Không mở được PowerShell')
    expect(p.dangChay.value).toBe(false)
  })
  it('mở lại cửa sổ khi lệnh còn chạy thì nối tiếp', async () => {
    goi.doc = { thuMuc: 'C:', nhanh: null, dangChay: true, id: 4, lenh: 'npm start' }
    const p = await mo()
    await Promise.resolve()
    goi.tin({ id: 4, chu: 'tiếp' })
    expect(p.cacMuc.value[0]).toMatchObject({ lenh: 'npm start', doan: [{ chu: 'tiếp' }] })
  })
})
