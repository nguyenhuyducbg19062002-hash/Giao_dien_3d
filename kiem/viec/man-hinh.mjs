import { choToi, dung, ngu, windows } from '../app.mjs'

const CUA_SO = ['lich', 'giao-dien', 'tep', 'cai-dat', 'bao-thuc', 'nhac', 'terminal', 'cai-ung-dung', 'menu', 'khay', 'bang-thong-bao', 'chia', 'kho']
const cuaApp = (app) => windows().cuaSo.filter((c) => c.lop.startsWith('SunAwt') && Math.abs(c.cho[2] - c.cho[0]) > 1)

export default {
  async 'mở được mọi cửa sổ, có nội dung, không báo lỗi'(app) {
    await app.mo()
    await ngu(3000)
    const loi = []
    for (const ten of CUA_SO) {
      await app.goi('cua-so/mo', { ten })
      const p = await app.trang(ten)
      p.on('pageerror', (e) => loi.push(ten + ': ' + e.message))
      await choToi(() => p.evaluate(() => document.body.innerText.trim().length > 20), ten + ' có nội dung')
      await ngu(600)
      await app.goi('cua-so/dong', { ten })
    }
    const nhatKy = app.nhatKy.split('\n').filter((d) => d.startsWith('Giao diện:') || d.startsWith('Lỗi ở luồng'))
    dung(!loi.length && !nhatKy.length, [...loi, ...nhatKy].join('\n      '))
  },

  async 'lớp nền nằm dưới mọi ứng dụng, mỗi màn hình một lớp, thanh ở trên'(app) {
    const manHinh = 2
    await app.mo()
    await app.trang('dock')
    await ngu(2500)
    const tat = windows().cuaSo
    const nen = tat.map((c, i) => ({ ...c, i })).filter((c) => c.lop.startsWith('SunAwt') && c.cho[2] - c.cho[0] >= 1900 && c.cho[3] - c.cho[1] >= 1000)
    dung(nen.length >= 1 && nen.length <= manHinh, 'số lớp nền: ' + nen.length)
    const progman = tat.findIndex((c) => c.lop === 'Progman')
    for (const n of nen) {
      dung(n.i < progman, 'lớp nền nằm dưới biểu tượng của Windows')
      dung(!tat.slice(n.i + 1, progman).some((c) => !c.lop.startsWith('SunAwt') && c.cho[2] - c.cho[0] > 200 && c.cho[3] - c.cho[1] > 200), 'có ứng dụng nằm dưới lớp nền')
    }
  },

  async 'mở lại cửa sổ sau khi đóng 5 lần vẫn lên'(app) {
    await app.mo()
    for (let i = 0; i < 5; i++) {
      await app.goi('cua-so/mo', { ten: 'lich' })
      const p = await app.trang('lich')
      await choToi(() => p.evaluate(() => document.body.innerText.includes('tháng')), 'lịch lần ' + (i + 1))
      await app.goi('cua-so/dong', { ten: 'lich' })
      await ngu(700)
    }
    dung(cuaApp(app).every((c) => c.pid === cuaApp(app)[0].pid), 'cửa sổ lạ')
  },
}
