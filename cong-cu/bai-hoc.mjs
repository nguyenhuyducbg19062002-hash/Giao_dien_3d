// Mỗi lỗi từng gặp phải có bài kiểm thật. Chạy tay: node cong-cu/bai-hoc.mjs
// .githooks/commit-msg gọi kèm tệp lời nhắn: commit "fix" phải đụng cả BAI-HOC.md lẫn một bài kiểm.
import { execFileSync } from 'node:child_process'
import { existsSync, readFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const goc = join(dirname(fileURLToPath(import.meta.url)), '..')
const loi = []
const dong = readFileSync(join(goc, 'docs/BAI-HOC.md'), 'utf8')
  .split('\n')
  .filter((d) => d.startsWith('| ') && !d.startsWith('| Lỗi |'))

for (const d of dong) {
  const m = d.match(/`([^`]+?) > ([^`]+)` \|\s*$/)
  const ten = d.split('|')[1].trim()
  if (!m) loi.push(`"${ten}": chưa ghi bài kiểm`)
  else if (!existsSync(join(goc, m[1]))) loi.push(`"${ten}": không có tệp ${m[1]}`)
  else if (!readFileSync(join(goc, m[1]), 'utf8').includes(m[2])) loi.push(`"${ten}": ${m[1]} không có bài "${m[2]}"`)
}

const loiNhan = process.argv[2] ? readFileSync(process.argv[2], 'utf8') : ''
if (/^fix(\(.+\))?!?:/.test(loiNhan)) {
  const tep = execFileSync('git', ['diff', '--cached', '--name-only'], { cwd: goc, encoding: 'utf8' }).split('\n')
  if (!tep.includes('docs/BAI-HOC.md')) loi.push('commit sửa lỗi phải thêm một dòng vào docs/BAI-HOC.md')
  if (!tep.some((t) => /(\.test\.js|Test\.java)$|^kiem\//.test(t))) loi.push('commit sửa lỗi phải kèm bài kiểm bắt được lỗi đó')
}

if (loi.length) {
  console.error('Bài học chưa đủ:\n- ' + loi.join('\n- '))
  process.exit(1)
}
