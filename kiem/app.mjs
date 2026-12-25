// Mở app thật với thư mục dữ liệu tạm, nối vào từng cửa sổ, đọc trạng thái Windows. Không đụng dữ liệu thật của người dùng.
import { execFileSync, spawn, spawnSync } from 'node:child_process'
import { existsSync, mkdtempSync, readFileSync, rmSync } from 'node:fs'
import { homedir, tmpdir } from 'node:os'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'
import { chromium } from 'playwright-core'

export const goc = join(dirname(fileURLToPath(import.meta.url)), '..')
const daCai = join(homedir(), 'AppData/Local/Programs/NhipNgay/NhipNgay.exe')
const daGhep = join(goc, 'dong-goi/tam/NhipNgay/NhipNgay.exe')
/** --nguon: chạy thẳng từ target/classes, khỏi đóng gói lại. */
const nguon = process.argv.includes('--nguon')
const java = join(process.env.JAVA_HOME ?? 'D:/IT/JDK 17', 'bin/java.exe')
const thamSoNguon = ['-Dnhipngay.nhan=' + join(goc, 'dong-goi/tam/jcef'), '-cp', join(goc, 'backend/target/classes') + ';' + join(goc, 'backend/target/lib/*'), 'nhipngay.App']
export const exe = nguon ? java : process.env.NHIPNGAY_EXE ?? (process.argv.includes('--da-cai') ? daCai : daGhep)
export const ngu = (ms) => new Promise((r) => setTimeout(r, ms))

export function windows() {
  const ra = execFileSync('powershell', ['-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', join(goc, 'kiem/windows.ps1')], { encoding: 'utf8' })
  return JSON.parse(ra.slice(ra.indexOf('{')))
}

export function dung(dieuKien, chu) {
  if (!dieuKien) throw new Error(chu)
}

export async function choToi(ham, chu, ms = 15000) {
  const het = Date.now() + ms
  let loi
  while (Date.now() < het) {
    try {
      const v = await ham()
      if (v) return v
    } catch (e) {
      loi = e
    }
    await ngu(200)
  }
  throw new Error('Chờ mãi không thấy: ' + chu + (loi ? ' (' + loi.message.split('\n')[0] + ')' : ''))
}

export class App {
  constructor(thuMuc = mkdtempSync(join(tmpdir(), 'nhipngay-kiem-'))) {
    this.thuMuc = thuMuc
    this.nhatKy = ''
  }

  moiTruong() {
    return { ...process.env, JAVA_TOOL_OPTIONS: `-Dnhipngay.thu-muc=${this.thuMuc} -Dfile.encoding=UTF-8`, NHIPNGAY_TRA_LAI: join(this.thuMuc, 'tra-lai-windows.json') }
  }

  async mo(...lenh) {
    dung(existsSync(exe), 'không thấy app: ' + exe)
    this.tienTrinh = spawn(exe, [...(nguon ? thamSoNguon : []), '--kiem-thu', ...lenh], { env: this.moiTruong() })
    this.daThoat = new Promise((r) => this.tienTrinh.on('exit', r))
    for (const luong of [this.tienTrinh.stdout, this.tienTrinh.stderr]) luong.on('data', (d) => (this.nhatKy += d))
    this.trinhDuyet = await choToi(() => chromium.connectOverCDP('http://127.0.0.1:9333', { timeout: 2000 }), 'app mở', 25000)
    return this
  }

  /** Cửa sổ tạo sau khi nối thì CEF không báo cho kết nối cũ: chưa thấy thì nối lại. */
  trang(ten) {
    return choToi(async () => {
      const tim = () => this.trinhDuyet.contexts().flatMap((c) => c.pages()).find((p) => p.url().endsWith('#/' + ten))
      if (!tim()) {
        await this.trinhDuyet.close()
        this.trinhDuyet = await chromium.connectOverCDP('http://127.0.0.1:9333', { timeout: 2000 })
      }
      return tim()
    }, 'cửa sổ ' + ten)
  }

  async goi(ten, than) {
    const p = await this.trang('nen')
    return p.evaluate(([t, d]) => fetch('/api/' + t, d === undefined ? {} : { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(d) }).then((r) => r.json()), [ten, than])
  }

  gui(lenh) {
    return spawnSync(exe, [...(nguon ? thamSoNguon : []), lenh], { env: this.moiTruong(), timeout: 40000 }).status
  }

  async tat() {
    const batDau = Date.now()
    const ma = this.gui('--tat')
    const xong = await Promise.race([this.daThoat.then(() => true), ngu(8000).then(() => false)])
    dung(ma === 0 && xong, 'app không thoát hẳn sau lệnh --tat')
    return Date.now() - batDau
  }

  gietNong() {
    spawnSync('taskkill', ['/pid', String(this.tienTrinh.pid), '/t', '/f'])
    return this.daThoat
  }

  khoiPhucNgoai() {
    const tep = exe.startsWith(daCai) ? join(dirname(exe), 'Khoi-phuc-Windows.bat') : join(goc, 'dong-goi/Khoi-phuc-Windows.bat')
    return spawnSync('cmd', ['/c', tep, 'im-lang'], { env: this.moiTruong() }).status
  }

  doc(tep) {
    return JSON.parse(readFileSync(join(this.thuMuc, tep), 'utf8'))
  }

  async don() {
    if (this.tienTrinh && this.tienTrinh.exitCode === null) {
      await this.gietNong()
      this.khoiPhucNgoai()
    }
    await ngu(1000)
    try {
      rmSync(this.thuMuc, { recursive: true, force: true, maxRetries: 10, retryDelay: 300 })
    } catch (e) {
      console.warn('      chưa xóa được thư mục tạm ' + this.thuMuc + ': ' + e.code)
    }
  }
}
