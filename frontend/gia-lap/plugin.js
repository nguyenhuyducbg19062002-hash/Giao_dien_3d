import { existsSync, readFileSync } from 'node:fs'

/* Java giả để thử giao diện bằng trình duyệt: npm run gia-lap, mở http://localhost:<cổng>/#/lich
   Dữ liệu GET lấy ở gia-lap/<tên lệnh, / thành _>.json; cấu hình giữ trong bộ nhớ, mọi POST ghi vào window.daGui qua GET da-gui. */
export function giaLapJava() {
  const cauHinh = {}
  const daGui = []
  const tra = (res, d, so = 200) => {
    res.statusCode = so
    res.setHeader('Content-Type', 'application/json')
    res.end(JSON.stringify(d))
  }
  return {
    name: 'gia-lap-java',
    configureServer(may) {
      may.middlewares.use('/api', async (req, res) => {
        const ten = decodeURIComponent(req.url.slice(1).split('?')[0])
        const phan = []
        for await (const p of req) phan.push(p)
        const chu = Buffer.concat(phan).toString()
        const than = chu.startsWith('{') ? JSON.parse(chu) : chu.length
        if (req.method === 'PUT') {
          cauHinh[than.khoa] = than.giaTri
          return tra(res, null)
        }
        if (req.method === 'POST') daGui.push({ ten, than })
        if (ten === 'cau-hinh') return tra(res, cauHinh)
        if (ten === 'da-gui') return tra(res, daGui)
        const tep = new URL('./' + ten.replaceAll('/', '_') + '.json', import.meta.url)
        tra(res, existsSync(tep) ? JSON.parse(readFileSync(tep, 'utf8')) : null)
      })
    },
  }
}
