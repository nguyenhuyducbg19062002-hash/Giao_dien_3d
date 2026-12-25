// Đóng gói thành bộ cài: node dong-goi.mjs   (kết quả ở dist/)
// Kiểm đỏ thì dừng, không ra bộ cài. --bo-qua-kiem chỉ dùng khi đang thử việc đóng gói.
import { execFileSync } from 'node:child_process'
import { cpSync, existsSync, mkdirSync, readFileSync, rmSync, statSync } from 'node:fs'
import { homedir } from 'node:os'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const goc = dirname(fileURLToPath(import.meta.url))
const jdk = process.env.JAVA_HOME ?? 'D:/IT/JDK 17'
const iscc = process.env.ISCC ?? join(homedir(), 'AppData/Local/Programs/Inno Setup 6/ISCC.exe')
const tam = join(goc, 'dong-goi/tam')
const dist = join(goc, 'dist')
const backend = join(goc, 'backend')
const phienBan = readFileSync(join(backend, 'pom.xml'), 'utf8').match(/<version>([\d.]+)<\/version>/)[1]

function chay(ten, lenh, thamSo, cho = goc) {
  console.log('» ' + ten)
  execFileSync(lenh, thamSo, { cwd: cho, stdio: 'inherit', env: { ...process.env, JAVA_HOME: jdk } })
}
const mvn = (...t) => chay('Maven ' + t.join(' '), 'cmd', ['/c', '.\\mvnw.cmd', '-q', ...t], backend)

if (!process.argv.includes('--bo-qua-kiem')) chay('Kiểm nhanh', 'node', ['kiem/kiem.mjs', 'nhanh'])
chay('Giao diện', 'cmd', ['/c', 'npx', 'vite', 'build'], join(goc, 'frontend'))
mvn('clean', 'package', '-DskipTests')

const nhan = join(tam, 'jcef')
if (!existsSync(join(nhan, 'install.lock'))) {
  mkdirSync(nhan, { recursive: true })
  chay('Tải nhân Chromium', join(jdk, 'bin/java.exe'), ['-cp', join(backend, 'target/lib/*'), 'dong-goi/TaiNhan.java', nhan])
}

const vao = join(tam, 'vao')
rmSync(vao, { recursive: true, force: true })
rmSync(join(tam, 'NhipNgay'), { recursive: true, force: true })
cpSync(join(backend, 'target/lib'), vao, { recursive: true })
cpSync(join(backend, 'target/nhip-ngay.jar'), join(vao, 'nhip-ngay.jar'))
chay('Ghép Java', join(jdk, 'bin/jpackage.exe'), [
  ...['--type', 'app-image', '--name', 'NhipNgay', '--dest', tam, '--input', vao],
  ...['--main-jar', 'nhip-ngay.jar', '--main-class', 'nhipngay.App', '--app-version', phienBan],
  ...['--icon', 'dong-goi/bieu-tuong.ico', '--description', 'Nhip Ngay', '--vendor', 'Nhip Ngay'],
  ...['--add-modules', 'java.desktop,java.logging,java.management,java.naming,jdk.httpserver,jdk.unsupported,jdk.crypto.ec,jdk.charsets'],
  ...['--java-options', '-Dfile.encoding=UTF-8', '--java-options', '-Dnhipngay.nhan=$APPDIR/jcef'],
  ...['--java-options', '-Dnhipngay.phien-ban=' + phienBan, '--java-options', '-Xmx384m'],
])
cpSync(nhan, join(tam, 'NhipNgay/app/jcef'), { recursive: true })

mkdirSync(dist, { recursive: true })
chay('Bộ cài', iscc, ['/Qp', '/DPhienBan=' + phienBan, '/DNguonApp=' + join(tam, 'NhipNgay'), '/DThuMucRa=' + dist, 'dong-goi/NhipNgay.iss'])
const ra = join(dist, `NhipNgay-Setup-${phienBan}.exe`)
console.log(`Xong: ${ra} (${Math.round(statSync(ra).size / 1048576)} MB)`)
