// Vẽ lại sơ đồ code bằng graphify. Chạy tay: node cong-cu/so-do.mjs
// .githooks/pre-commit gọi tệp này với --commit ở mỗi lần commit.
import { spawnSync } from 'node:child_process'
import { existsSync, statSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const PHIEN_BAN = '0.9.133'
const goc = join(dirname(fileURLToPath(import.meta.url)), '..')
const kho = join(goc, '..', 'cong-cu', 'graphify')
const graphify = join(kho, '.venv', 'Scripts', 'graphify.exe')
const KET_QUA = ['GRAPH_REPORT.md', 'graph.json', 'graph.html'].map((t) => join('graphify-out', t))

function chay(lenh, thamSo) {
  const r = spawnSync(lenh, thamSo, { cwd: goc, encoding: 'utf8', env: { ...process.env, PYTHONUTF8: '1' } })
  if (r.status !== 0) dung(`${r.stdout ?? ''}${r.stderr ?? r.error ?? ''}`)
  return r.stdout
}

function dung(lyDo) {
  console.error('Chưa vẽ được sơ đồ code: ' + lyDo)
  process.exit(1)
}

if (!existsSync(graphify)) {
  dung(`thiếu graphify. Cài: python -m venv "${join(kho, '.venv')}" rồi "${join(kho, '.venv', 'Scripts', 'python.exe')}" -m pip install graphifyy==${PHIEN_BAN}`)
}
const batDau = Date.now()
// --force: sơ đồ phải nhỏ lại được khi code bị xóa
chay(graphify, ['update', '.', '--force'])
for (const tep of KET_QUA) {
  if (!existsSync(join(goc, tep))) dung('không thấy ' + tep)
}
if (process.argv.includes('--commit')) chay('git', ['add', '--', ...KET_QUA])
console.log(`Đã vẽ sơ đồ code (${((Date.now() - batDau) / 1000).toFixed(1)} giây, ${Math.round(statSync(join(goc, KET_QUA[1])).size / 1024)} KB)`)
