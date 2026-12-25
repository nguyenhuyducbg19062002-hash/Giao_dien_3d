import { choToi, dung, ngu, windows } from '../app.mjs'

export default {
  async 'bật rồi thoát 5 lần liền, lần nào cũng thoát hẳn'(app) {
    for (let i = 1; i <= 5; i++) {
      await app.mo()
      await app.trang('dock')
      dung(!windows().thanhTacVu, 'thanh tác vụ gốc chưa ẩn')
      const ms = await app.tat()
      dung(ms < 12000, `lần ${i} thoát mất ${ms} ms`)
      dung(windows().thanhTacVu, `lần ${i} thanh tác vụ chưa trở lại`)
    }
  },

  async 'app bị tắt nóng thì tệp Khoi-phuc-Windows trả lại hết'(app) {
    const truoc = windows()
    await app.mo()
    await app.trang('nen')
    await choToi(() => windows().hinhNen !== truoc.hinhNen, 'hình nền đổi')
    await app.gietNong()
    dung(app.khoiPhucNgoai() === 0, 'tệp khôi phục báo lỗi')
    await ngu(500)
    dung(windows().hinhNen === truoc.hinhNen, 'hình nền chưa trở lại')
  },

  async 'đổi về giao diện Windows rồi quay lại, không cần tắt app'(app) {
    const truoc = windows()
    await app.mo()
    await app.trang('nen')
    // cửa sổ đang gọi bị đóng ngay, nên lời đáp có thể không về
    await app.goi('che-do', { nhipNgay: false }).catch(() => {})
    await choToi(() => windows().thanhTacVu && windows().hinhNen === truoc.hinhNen, 'giao diện Windows trở lại')
    dung(!windows().cuaSo.some((c) => c.pid === app.tienTrinh.pid && c.lop.startsWith('SunAwt')), 'còn cửa sổ Nhịp Ngày trên màn hình')
    app.gui('--mo')
    await choToi(() => !windows().thanhTacVu, 'Nhịp Ngày trở lại')
  },
}
