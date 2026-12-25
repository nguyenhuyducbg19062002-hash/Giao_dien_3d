// Người kiểm: node kiem/kiem.mjs <việc> [--da-cai]
// nhanh: lint và bài kiểm Vue, Java. tat-ca: mọi việc dưới đây trên app thật. Tên khác: một tệp trong kiem/viec/.
import { spawnSync } from 'node:child_process'
import { readdirSync } from 'node:fs'
import { join } from 'node:path'
import { App, dung, goc, windows } from './app.mjs'

const viec = process.argv[2] ?? 'nhanh'
const cacViec = readdirSync(join(goc, 'kiem/viec')).map((t) => t.replace('.mjs', ''))

function nhanh() {
  const jdk = process.env.JAVA_HOME ?? 'D:/IT/JDK 17'
  const lenh = [
    ['Lint', 'npx eslint . --max-warnings 0', 'frontend'],
    ['Bài kiểm Vue', 'npx vitest run', 'frontend'],
    ['Bài kiểm Java', '.\\mvnw.cmd -q test', 'backend'],
    ['Bài học', 'node cong-cu/bai-hoc.mjs', '.'],
  ]
  for (const [ten, l, cho] of lenh) {
    const r = spawnSync(l, { cwd: join(goc, cho), shell: true, encoding: 'utf8', env: { ...process.env, JAVA_HOME: jdk } })
    console.log((r.status === 0 ? 'Đạt   ' : 'Hỏng  ') + ten)
    if (r.status !== 0) {
      console.error(r.stdout + r.stderr)
      process.exit(1)
    }
  }
}

async function chayViec(ten) {
  const { default: bai } = await import(`./viec/${ten}.mjs`)
  let hong = 0
  for (const [tenBai, ham] of Object.entries(bai)) {
    const app = new App()
    const truoc = windows()
    try {
      await ham(app)
      if (app.tienTrinh?.exitCode === null) await app.tat()
      const sau = windows()
      dung(sau.thanhTacVu, 'sau khi thoát, thanh tác vụ chưa trở lại')
      dung(sau.hinhNen === truoc.hinhNen && sau.kieu === truoc.kieu, 'sau khi thoát, hình nền chưa trở lại: ' + sau.hinhNen)
      dung(String(sau.vungLamViec) === String(truoc.vungLamViec), 'sau khi thoát, vùng làm việc sai: ' + sau.vungLamViec)
      console.log(`Đạt   ${ten}: ${tenBai}`)
    } catch (e) {
      hong++
      console.error(`Hỏng  ${ten}: ${tenBai}\n      ${e.message}\n${app.nhatKy.split('\n').slice(-8).join('\n')}`)
    } finally {
      await app.don()
    }
  }
  return hong
}

if (viec === 'nhanh') nhanh()
else {
  const ds = viec === 'tat-ca' ? cacViec : [viec]
  if (!ds.every((v) => cacViec.includes(v))) {
    console.error('Các việc: nhanh, tat-ca, ' + cacViec.join(', '))
    process.exit(2)
  }
  let hong = 0
  for (const v of ds) hong += await chayViec(v)
  process.exit(hong ? 1 : 0)
}
