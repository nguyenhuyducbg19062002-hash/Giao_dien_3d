import { CO_MAU, mauTuDiem } from './mau-tu-anh.js'

const [RONG, CAO] = [1600, 900]

const doi = (el, xong) =>
  new Promise((ok, loi) => {
    el.addEventListener(xong, ok, { once: true })
    el.addEventListener('error', () => loi(new Error('Không mở được ' + el.src)), { once: true })
  })

async function moAnh(duong) {
  const el = new Image()
  el.src = duong
  await el.decode()
  // tệp SVG không ghi kích thước thì trình duyệt trả 0
  return { el, rong: el.naturalWidth || 1920, cao: el.naturalHeight || 1080 }
}

async function moVideo(duong) {
  const el = Object.assign(document.createElement('video'), { muted: true, preload: 'auto', src: duong })
  await doi(el, 'loadeddata')
  const tua = doi(el, 'seeked')
  el.currentTime = Number.isFinite(el.duration) ? Math.min(el.duration / 3, 8) : 1
  await Promise.race([tua, new Promise((xong) => setTimeout(xong, 4000))])
  return { el, rong: el.videoWidth, cao: el.videoHeight }
}

function nenTrong() {
  const el = Object.assign(document.createElement('canvas'), { width: RONG, height: CAO })
  const c = el.getContext('2d')
  const g = c.createLinearGradient(0, 0, RONG, CAO)
  g.addColorStop(0, '#4a3f8f')
  g.addColorStop(1, '#d65a92')
  c.fillStyle = g
  c.fillRect(0, 0, RONG, CAO)
  return { el, rong: RONG, cao: CAO }
}

function chup({ el, rong, cao }) {
  const to = Object.assign(document.createElement('canvas'), { width: RONG, height: CAO })
  const c = to.getContext('2d')
  c.imageSmoothingQuality = 'high'
  // ảnh có chỗ trong suốt: hinh-nen hiện nền #111 phía sau
  c.fillStyle = '#111'
  c.fillRect(0, 0, RONG, CAO)
  const s = Math.max(RONG / rong, CAO / cao)
  c.drawImage(el, (RONG - rong * s) / 2, (CAO - cao * s) / 2, rong * s, cao * s)
  const nho = Object.assign(document.createElement('canvas'), { width: CO_MAU, height: CO_MAU })
  const n = nho.getContext('2d')
  n.drawImage(to, 0, 0, CO_MAU, CO_MAU)
  const mau = mauTuDiem(n.getImageData(0, 0, CO_MAU, CO_MAU).data)
  return new Promise((xong) => to.toBlob((thuNho) => xong({ thuNho, mau }), 'image/jpeg', 0.84))
}

const noi = (id, tep) => '/tai-len/' + id + '/' + tep.split('/').map(encodeURIComponent).join('/')

/** Mở thử tệp Java vừa lưu: ra kích thước, hình thu nhỏ và bộ màu. Không mở được thì báo lỗi. */
export async function xemTep(muc) {
  let hinh
  if (muc.kieu === 'video') hinh = await moVideo(noi(muc.id, muc.tep))
  else if (muc.kieu === 'anh') hinh = await moAnh(noi(muc.id, muc.tep))
  else hinh = muc.anhMau ? await moAnh(noi(muc.id, muc.anhMau)).catch(nenTrong) : nenTrong()
  try {
    return { rong: hinh.rong, cao: hinh.cao, ...(await chup(hinh)) }
  } finally {
    if (muc.kieu === 'video') {
      hinh.el.removeAttribute('src')
      hinh.el.load()
    }
  }
}
