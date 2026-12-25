// Tác giả duy nhất là chủ dự án: chặn tên công cụ viết code lọt vào lời commit hoặc tệp được commit.
// .githooks/commit-msg truyền tệp lời commit; .githooks/pre-commit gọi không tham số.
import { execFileSync } from 'node:child_process'
import { readFileSync } from 'node:fs'

// ghép chữ để chính tệp này không vi phạm
const CAM = [['cl', 'aude'], ['anth', 'ropic'], ['co-auth', 'ored-by']].map((p) => p.join(''))

function viPham(chu) {
  const thuong = chu.toLowerCase()
  return CAM.filter((c) => thuong.includes(c))
}

const loi = []
if (process.argv[2]) {
  const v = viPham(readFileSync(process.argv[2], 'utf8'))
  if (v.length) loi.push('lời commit có: ' + v.join(', '))
} else {
  const git = (...t) => execFileSync('git', t, { encoding: 'utf8', maxBuffer: 1 << 28 })
  for (const tep of git('diff', '--cached', '--name-only', '--diff-filter=d', '-z').split('\0').filter(Boolean)) {
    const v = viPham(tep + '\n' + git('show', ':' + tep))
    if (v.length) loi.push(tep + ' có: ' + v.join(', '))
  }
}
if (loi.length) {
  console.error('Không commit được, tác giả chỉ là chủ dự án:\n' + loi.join('\n'))
  process.exit(1)
}
