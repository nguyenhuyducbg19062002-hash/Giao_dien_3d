import { ref, watch } from 'vue'
import { doc, gui, nghe } from '@/api.js'
import { dangLam, ghepViec } from './loc.js'

const N = 'cai-dat-ung-dung/'

/** Việc cài, gỡ trong hàng, theo thứ tự xếp. */
export const viec = ref([])
export const loi = ref('')
/** Tăng mỗi khi một việc kết thúc, để các danh sách tự tải lại. */
export const lanDoi = ref(0)

function nhan(v) {
  viec.value = ghepViec(viec.value, v)
  if (!dangLam(v)) lanDoi.value++
}

export function theoDoiViec() {
  nghe('cai-ung-dung', nhan)
  thu(async () => {
    // tin tới trong lúc đang hỏi thì mới hơn câu trả lời
    const moi = viec.value
    viec.value = moi.reduce(ghepViec, (await doc(N + 'viec')) ?? [])
  })
}

export const khiXongViec = (ham) => watch(lanDoi, ham)

/** Chạy một lệnh, lỗi thì hiện câu của Java lên đầu trang. Trả về undefined khi lỗi. */
export async function thu(ham) {
  try {
    loi.value = ''
    return await ham()
  } catch (e) {
    loi.value = e.message
  }
}

export const docCai = (ten) => doc(N + ten)
export const hoiCai = (ten, than) => gui(N + ten, than)

/** Gửi lệnh tạo việc rồi ghi việc vào hàng ngay, không đợi tin báo. */
export const taoViec = (ten, than) =>
  thu(async () => {
    const v = await gui(N + ten, than)
    for (const x of [v].flat()) if (x && !viec.value.some((y) => y.viec === x.viec)) nhan(x)
  })

export const dungViec = (v) => thu(() => gui(N + 'dung', { viec: v.viec }))
export const boKhoiBang = (v) => (viec.value = viec.value.filter((x) => x.viec !== v.viec))
