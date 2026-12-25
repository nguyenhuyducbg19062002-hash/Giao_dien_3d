// Thử bộ cài thật: node kiem/bo-cai.mjs <NhipNgay-Setup-x.y.z.exe>. Cài mới, cài đè, gỡ. Dữ liệu người dùng phải còn nguyên.
import { spawnSync } from 'node:child_process'
import { existsSync, mkdirSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { homedir } from 'node:os'
import { join } from 'node:path'
import { dung, ngu, windows } from './app.mjs'

const setup = process.argv[2]
const app = join(homedir(), 'AppData/Local/Programs/NhipNgay')
const duLieu = join(homedir(), 'AppData/Roaming/NhipNgay')
const danhDau = join(duLieu, 'bai-kiem.txt')
const im = ['/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', '/KHONGMO=1']
const chay = (tep, thamSo) => spawnSync(tep, thamSo, { timeout: 300000 }).status
const batDau = windows()
const nhuCu = (luc) => {
  const w = windows()
  dung(w.thanhTacVu && w.hinhNen === batDau.hinhNen && String(w.vungLamViec) === String(batDau.vungLamViec), luc + ': Windows chưa trở lại như cũ ' + JSON.stringify(w))
}
const dat = (ten) => console.log('Đạt   bo-cai: ' + ten)

dung(!existsSync(app), 'máy đang có sẵn bản cài, không thử đè lên')
mkdirSync(duLieu, { recursive: true })
writeFileSync(danhDau, 'giữ')
try {
  dung(chay(setup, im) === 0 && existsSync(join(app, 'NhipNgay.exe')), 'cài mới không thành công')
  dat('cài mới')

  writeFileSync(join(app, 'tep-ban-cu.txt'), 'rác')
  mkdirSync(join(app, 'app/thu-muc-cu'), { recursive: true })
  dung(chay(setup, im) === 0, 'cài đè không thành công')
  dung(!existsSync(join(app, 'tep-ban-cu.txt')) && !existsSync(join(app, 'app/thu-muc-cu')), 'cài đè còn sót tệp bản cũ')
  dung(readFileSync(danhDau, 'utf8') === 'giữ', 'cài đè làm mất dữ liệu người dùng')
  dat('cài đè xóa sạch bản cũ, giữ dữ liệu')

  dung(chay(join(app, 'unins000.exe'), ['/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART']) === 0, 'gỡ không thành công')
  for (let i = 0; i < 40 && existsSync(app); i++) await ngu(500)
  dung(!existsSync(app), 'gỡ rồi còn sót: ' + (existsSync(app) ? readdirSync(app) : ''))
  dung(existsSync(danhDau), 'gỡ im lặng mà xóa dữ liệu người dùng')
  nhuCu('sau khi gỡ')
  dat('gỡ sạch, giữ dữ liệu, Windows như cũ')
} finally {
  rmSync(danhDau, { force: true })
}
