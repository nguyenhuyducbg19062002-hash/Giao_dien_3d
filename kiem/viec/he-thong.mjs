import { existsSync, mkdirSync, mkdtempSync, readdirSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { App, choToi, dung, ngu } from '../app.mjs'

const NHOM = 'cai-dat-ung-dung/'
const luu = async (app, khoa, giaTri) =>
  (await app.trang('nen')).evaluate(
    ([k, g]) => fetch('/api/cau-hinh', { method: 'PUT', body: JSON.stringify({ khoa: k, giaTri: g }) }).then((r) => r.ok),
    [khoa, giaTri],
  )

/** Đổi thử một giá trị của máy rồi luôn trả lại, kể cả khi bài kiểm hỏng. */
async function doiRoiTra(doc, ghi, cu, moi, ten) {
  try {
    await ghi(moi)
    await choToi(async () => Math.abs((await doc()) - moi) <= 2, ten + ' đổi thành ' + moi, 8000)
  } finally {
    await ghi(cu)
  }
  await choToi(async () => Math.abs((await doc()) - cu) <= 2, ten + ' trở lại ' + cu, 8000)
}

export default {
  async 'âm lượng, tắt tiếng, độ sáng đổi được và trả lại đúng mức cũ'(app) {
    await app.mo()
    const may = await app.goi('trang-thai-may')
    dung(typeof may.amLuong === 'number', 'không đọc được âm lượng')
    const am = async () => (await app.goi('trang-thai-may')).amLuong
    await doiRoiTra(am, (muc) => app.goi('am-luong', { muc }), may.amLuong, may.amLuong > 50 ? may.amLuong - 7 : may.amLuong + 7, 'âm lượng')
    await app.goi('am-luong', { tatTieng: !may.tatTieng })
    await choToi(async () => (await app.goi('trang-thai-may')).tatTieng === !may.tatTieng, 'tắt tiếng đổi', 8000).finally(() => app.goi('am-luong', { tatTieng: may.tatTieng }))
    const manHinh = await app.goi('do-sang')
    console.log('        độ sáng: ' + manHinh.map((m) => m.ten + ' ' + m.muc).join(', '))
    for (const m of manHinh) {
      const doc = async () => (await app.goi('do-sang')).find((x) => x.id === m.id).muc
      await doiRoiTra(doc, (muc) => app.goi('do-sang', { id: m.id, muc }), m.muc, m.muc > 50 ? m.muc - 6 : m.muc + 6, 'độ sáng ' + m.ten)
    }
  },

  async 'báo thức reo đúng giờ, báo lại được, tắt được'(app) {
    await app.mo()
    const { tatTieng } = await app.goi('trang-thai-may')
    await app.goi('am-luong', { tatTieng: true })
    try {
      const luc = Date.now() + 6000
      dung(await luu(app, 'baoThuc', [{ id: 'thu-1', k: 'bt', ten: 'Bài kiểm', bat: true, am: 'nhe', lai: 5, luc }]), 'không lưu được báo thức')
      const chuong = await choToi(() => app.trang('chuong'), 'cửa sổ chuông', 25000)
      await choToi(() => chuong.evaluate(() => document.body.innerText.includes('Bài kiểm') && document.visibilityState === 'visible'), 'chuông hiện tên báo thức', 20000)
      const tre = Date.now() - luc
      console.log('        chuông hiện sau giờ hẹn ' + tre + ' ms')
      dung(tre > -500 && tre < 8000, 'chuông reo lệch ' + tre + ' ms')
      await ngu(1000)
      await chuong.getByRole('button', { name: /lại/i }).click()
      const tam = await choToi(async () => (await app.goi('cau-hinh')).baoThuc.find((x) => x.tam), 'bản báo lại', 8000)
      dung(Math.abs(tam.luc - Date.now() - 5 * 60000) < 5000, 'báo lại sai giờ: sau ' + (tam.luc - Date.now()) / 1000 + ' giây')
      await luu(app, 'baoThuc', [{ id: 'thu-2', k: 'bt', ten: 'Lần hai', bat: true, am: 'nhe', lai: 5, luc: Date.now() + 4000 }])
      const c2 = await app.trang('chuong')
      await choToi(() => c2.evaluate(() => document.body.innerText.includes('Lần hai')), 'chuông thứ hai', 20000)
      await ngu(1000)
      await c2.getByRole('button', { name: /^tắt/i }).click()
      await ngu(1500)
      dung(!(await app.goi('cau-hinh')).baoThuc.some((x) => x.tam), 'tắt rồi mà vẫn hẹn báo lại')
    } finally {
      await app.goi('am-luong', { tatTieng })
    }
  },

  async 'tắt mở lại vẫn còn lịch và giao diện đã chọn'(app) {
    await app.mo()
    const lich = [{ id: 'l1', ten: 'Họp thử', ngay: '2027-01-05', tu: 540, den: 600 }]
    await luu(app, 'lich', lich)
    await luu(app, 'giaoDien', { nen: 'giangsinh', cho: 'giangsinh', ui: 'giangsinh', term: 'giangsinh', tuDoi: 0, lanDoi: 0 })
    await app.tat()
    const sau = new App(app.thuMuc)
    try {
      await sau.mo()
      const c = await sau.goi('cau-hinh')
      dung(JSON.stringify(c.lich) === JSON.stringify(lich), 'mất lịch')
      dung(c.giaoDien.nen === 'giangsinh', 'mất giao diện')
      await sau.tat()
    } finally {
      if (sau.tienTrinh?.exitCode === null) await sau.don()
    }
  },

  async 'quản lý tệp: tạo, đổi tên, chép, chuyển'(app) {
    await app.mo()
    const noi = mkdtempSync(join(tmpdir(), 'nhip-tep-'))
    try {
      writeFileSync(join(noi, 'a.txt'), 'xin chào')
      mkdirSync(join(noi, 'kho'))
      const moi = await app.goi('tep/thu-muc-moi', { duong: noi, ten: 'Ảnh mới' })
      dung(existsSync(moi.duong), 'chưa tạo thư mục')
      const doi = await app.goi('tep/doi-ten', { duong: join(noi, 'a.txt'), ten: 'b.txt' })
      dung(existsSync(doi.duong) && !existsSync(join(noi, 'a.txt')), 'chưa đổi tên')
      await app.goi('tep/chep', { tu: [doi.duong], den: join(noi, 'kho') })
      await app.goi('tep/chep', { tu: [doi.duong], den: join(noi, 'kho') })
      await choToi(() => readdirSync(join(noi, 'kho')).length === 2, 'chép hai lần ra hai tệp')
      await app.goi('tep/chuyen', { tu: [doi.duong], den: moi.duong })
      await choToi(() => existsSync(join(moi.duong, 'b.txt')) && !existsSync(doi.duong), 'chuyển tệp')
      const xem = await app.goi('tep/xem', { duong: noi })
      dung(xem.muc.length === 2, 'danh sách tệp sai')
    } finally {
      rmSync(noi, { recursive: true, force: true })
    }
  },

  async 'liệt kê ứng dụng đã cài, tìm trên winget, không tự cài khi chưa đồng ý'(app) {
    await app.mo()
    const daCai = await app.goi(NHOM + 'da-cai')
    dung(daCai.length > 10, 'danh sách đã cài quá ngắn: ' + daCai.length)
    const wg = await app.goi(NHOM + 'winget')
    console.log('        winget: ' + (wg.phienBan ?? wg.lyDo))
    if (!wg.co) return
    const kq = await app.goi(NHOM + 'tim', { chu: '7zip', dongY: true })
    const ds = kq.goi
    dung(Array.isArray(ds) && ds.length > 0, 'tìm 7zip không ra: ' + JSON.stringify(kq).slice(0, 200))
    const tuChoi = await app.goi(NHOM + 'cai', { id: ds[0].id })
    dung(tuChoi.loi, 'cài khi chưa đồng ý')
  },

  async 'khay, ứng dụng đang mở, nhạc, cập nhật trả lời đúng dạng'(app) {
    await app.mo()
    const loi = []
    for (const t of ['dang-mo', 'ung-dung', 'am-luong/ung-dung', 'chay-ngam', 'tep/goc', 'tep/gan-day', 'man-hinh/tep', 'nhac', 'cap-nhat/tim']) {
      const d = await app.goi(t)
      if (!Array.isArray(d)) loi.push(t + ': ' + JSON.stringify(d).slice(0, 120))
    }
    for (const t of ['phuong-tien', 'terminal', 'che-do']) {
      const d = await app.goi(t)
      if (!d || d.loi) loi.push(t + ': ' + JSON.stringify(d))
    }
    dung(!loi.length, loi.join('\n      '))
  },

  async 'terminal chạy lệnh thật và trả kết quả'(app) {
    await app.mo()
    await app.goi('cua-so/mo', { ten: 'terminal' })
    const p = await app.trang('terminal')
    await ngu(1500)
    await p.locator('input, textarea').last().fill('echo nhip-ngay-123')
    await p.keyboard.press('Enter')
    await choToi(() => p.evaluate(() => (document.body.innerText.match(/nhip-ngay-123/g) ?? []).length >= 2), 'kết quả lệnh echo', 20000)
  },
}
