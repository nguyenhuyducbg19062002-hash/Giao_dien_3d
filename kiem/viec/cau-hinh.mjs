import { choToi, dung } from '../app.mjs'

export default {
  async 'tắt máy bật lại vẫn đúng cấu hình'(app) {
    await app.mo()
    const nen = await app.trang('nen')
    await nen.evaluate(() => fetch('/api/cau-hinh', { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ khoa: 'giaoDien', giaTri: { nen: 'anhdao', cho: 'anhdao', ui: 'anhdao', term: 'anhdao' } }) }))
    await choToi(() => app.doc('cau-hinh.json').giaoDien?.nen === 'anhdao', 'cấu hình ghi xuống đĩa')
    await app.gietNong()
    await app.mo('--tu-chay')
    const ch = await app.goi('cau-hinh')
    dung(ch.giaoDien.nen === 'anhdao', 'mất cấu hình sau khi bật lại')
  },
}
