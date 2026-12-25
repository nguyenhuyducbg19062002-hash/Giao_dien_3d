import { expect, it } from 'vitest'
import { donDuong, laTepCai, soBan } from './cap-nhat.js'

it('dán đường dẫn có dấu ngoặc kép của Explorer vẫn nhận', () => {
  expect(donDuong(' "D:\\Tải xuống\\NhipNgay-Setup-0.2.0.exe" ')).toBe(
    'D:\\Tải xuống\\NhipNgay-Setup-0.2.0.exe',
  )
})

it('chỉ nhận tệp cài của Nhịp Ngày', () => {
  expect(laTepCai('C:\\Downloads\\NhipNgay-Setup-0.1.1.exe')).toBe(true)
  expect(laTepCai('C:\\NhipNgay-Setup-1\\virus.exe')).toBe(false)
  expect(laTepCai('C:\\XNhipNgay-Setup-1.exe')).toBe(false)
  expect(laTepCai('')).toBe(false)
})

it('so phiên bản theo số, không theo chữ', () => {
  expect(soBan('0.10.0', '0.9.0')).toBe('moi')
  expect(soBan('0.1', '0.1.0')).toBe('nay')
  expect(soBan('0.1.0', '0.1.1')).toBe('cu')
  expect(soBan('0.1.0', 'đang phát triển')).toBe(null)
})
