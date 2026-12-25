import { execFileSync } from 'node:child_process'
import { join } from 'node:path'
import { choToi, dung, goc, ngu } from '../app.mjs'

const WIN = 91
const ESC = '27'
function bam(phim, nghi = 0) {
  const ra = execFileSync('powershell', ['-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', join(goc, 'kiem/phim.ps1'), '-Bai', phim, '-Nghi', String(nghi)], { encoding: 'utf8' })
  const d = JSON.parse(ra.slice(ra.indexOf('{')))
  dung(!/LockApp|Lock Screen/i.test(d.truoc?.tienTrinh + ' ' + d.truoc?.ten), 'máy đang khóa màn hình, chưa thử phím tắt được')
  dung(d.ban === undefined, `có người đang dùng máy (${d.ban} giây trước), chưa thử phím tắt được`)
  return d
}

/* Mỗi phím phải làm cửa sổ khác lên trước, đúng của Windows. Đóng lại bằng Escape. */
const MO_BANG = {
  'Windows (Start)': [[WIN], /StartMenu|SearchHost|ShellExperienceHost/i],
  'Windows + S (tìm)': [[WIN, 83], /Search|StartMenu/i],
  'Windows + A (nút nhanh)': [[WIN, 65], /ShellExperienceHost|ShellHost|explorer/i],
  'Windows + N (thông báo)': [[WIN, 78], /ShellExperienceHost|ShellHost|explorer/i],
  'Windows + R (chạy lệnh)': [[WIN, 82], /explorer/i],
  'Windows + X': [[WIN, 88], /explorer/i],
  'Windows + V (bộ nhớ tạm)': [[WIN, 86], null],
  'Windows + Tab (màn hình ảo)': [[WIN, 9], /explorer/i],
  'Windows + P (chiếu màn hình)': [[WIN, 80], null],
}

export default {
  async 'phím tắt mở bảng của Windows vẫn chạy'(app) {
    bam('', 45)
    await app.mo()
    await app.trang('dock')
    await ngu(2500)
    const hong = []
    for (const [ten, [phim, mau]] of Object.entries(MO_BANG)) {
      const d = bam(phim.join(','))
      const doi = d.sau.tay !== d.truoc.tay
      console.log(`        ${ten}: ${d.sau.tienTrinh} / ${d.sau.lop}`)
      if (mau && !(doi && mau.test(d.sau.tienTrinh))) hong.push(`${ten}: ${d.truoc.lop} -> ${d.sau.tienTrinh}/${d.sau.lop}`)
      bam(ESC)
    }
    dung(!hong.length, hong.join('\n      '))
  },

  async 'Windows + mũi tên chia màn hình được với cửa sổ Nhịp Ngày'(app) {
    bam('', 0)
    await app.mo()
    await app.goi('cua-so/mo', { ten: 'lich' })
    await app.trang('lich')
    await ngu(2000)
    const d = bam([WIN, 37].join(','))
    const cho = d.goc.cho
    const rong = cho[2] - cho[0]
    dung(Math.abs(rong - 960) < 40 && cho[0] < 20, `chưa chia nửa trái: ${d.truoc.cho} -> ${cho}`)
    dung(cho[1] >= 25 && cho[3] <= 1000, 'cửa sổ chia bị thanh che: ' + cho)
    bam(ESC)
  },

  async 'Windows + D hiện màn hình Nhịp Ngày, bấm lần nữa cửa sổ trở lại'(app) {
    await app.mo()
    await app.goi('cua-so/mo', { ten: 'lich' })
    await app.trang('lich')
    await ngu(1500)
    const d = bam([WIN, 68].join(','))
    dung(d.sau.tay !== d.truoc.tay, 'cửa sổ chưa thu xuống')
    await ngu(800)
    bam([WIN, 68].join(','))
    await choToi(async () => (await app.trang('dock')).evaluate(() => document.visibilityState === 'visible'), 'thanh ứng dụng còn hiện')
  },
}
