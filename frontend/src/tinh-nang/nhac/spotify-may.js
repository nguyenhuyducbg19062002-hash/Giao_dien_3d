import { onUnmounted, reactive, ref } from 'vue'
import { doc, gui, nghe } from '@/api.js'

/** Ứng dụng Spotify trên máy: { dangMo, dangPhat, baiHat, ngheSi } và các nút điều khiển. */
export function dungSpotify() {
  const spotify = reactive({ dangMo: false, dangPhat: false, baiHat: null, ngheSi: null })
  const loi = ref('')
  const nhan = (v) => v && Object.assign(spotify, v)
  onUnmounted(nghe('phuong-tien', nhan))
  const tai = () => doc('phuong-tien').then(nhan)
  tai()

  async function goi(than) {
    loi.value = ''
    try {
      await gui('phuong-tien', than)
    } catch (e) {
      loi.value = e.message
    }
  }
  return {
    spotify,
    loi,
    lam: (viec) => goi({ viec }),
    moLienKet: (lienKet) => goi({ lienKet }),
  }
}
