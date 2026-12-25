import { createApp } from 'vue'
import { gui, nghe } from './api.js'
import './chung/kieu/nen-tang.css'
import { taiCauHinh } from './chung/cau-hinh.js'
import { theoDoiGiaoDien } from './tinh-nang/giao-dien/ap-dung.js'
import { TRANG } from './trang/index.js'

const ten = location.hash.slice(2)
document.documentElement.dataset.trang = ten
await Promise.all([taiCauHinh(), document.fonts.load('800 30px Nunito', 'PHỞz')])
theoDoiGiaoDien()
const trang = await TRANG[ten]()
createApp(trang.default).mount('#app')
nghe('hoi-tham', (so) => gui('cua-so/san-sang', { so }))
