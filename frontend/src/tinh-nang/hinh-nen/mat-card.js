import { onScopeDispose } from 'vue'

/** Card đồ họa khởi động lại (cập nhật driver, máy ngủ dậy, driver lỗi) thì mọi hình đang vẽ bị xóa trắng mà gói web không tự
    vẽ lại. Giữ một canvas nhỏ làm chuông báo: nó hồi lại là card đã sẵn sàng, gọi ham để dựng lại hình nền. */
export function khiCardHoiLai(ham) {
  const chuong = Object.assign(document.createElement('canvas'), { width: 1, height: 1 })
  const gl = chuong.getContext('webgl', { powerPreference: 'low-power' })
  if (!gl) return
  // không chặn mặc định thì trình duyệt sẽ không khôi phục canvas này
  const mat = (e) => e.preventDefault()
  chuong.addEventListener('webglcontextlost', mat)
  chuong.addEventListener('webglcontextrestored', ham)
  onScopeDispose(() => {
    chuong.removeEventListener('webglcontextlost', mat)
    chuong.removeEventListener('webglcontextrestored', ham)
    gl.getExtension('WEBGL_lose_context')?.loseContext()
  })
}
