import { ref } from 'vue'
import { LoiJava } from '@/api.js'

/** Chạy một việc gọi Java, giữ câu báo lỗi để hiện ngay tại chỗ. lam() trả true khi xong. */
export function dungLam() {
  const loi = ref('')
  const dangLam = ref(false)
  async function lam(viec) {
    loi.value = ''
    dangLam.value = true
    try {
      await viec()
      return true
    } catch (e) {
      loi.value = e instanceof LoiJava ? e.message : 'Nhịp Ngày chưa phản hồi. Bạn thử lại sau vài giây nhé.'
      return false
    } finally {
      dangLam.value = false
    }
  }
  return { loi, dangLam, lam }
}
