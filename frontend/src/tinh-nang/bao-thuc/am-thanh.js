/* Chuông tạo bằng mã và nhạc của người dùng. Mỗi cửa sổ chỉ phát một thứ một lúc. */
export const CHUONG = {
  nhe: {
    ten: 'Chuông nhẹ',
    not: [
      [523, 0],
      [659, 0.28],
      [784, 0.56],
    ],
    lapSau: 2.6,
    song: 'sine',
  },
  sang: {
    ten: 'Buổi sáng',
    not: [
      [392, 0],
      [523, 0.18],
      [659, 0.36],
      [784, 0.54],
      [1047, 0.8],
    ],
    lapSau: 2.4,
    song: 'triangle',
  },
  gap: {
    ten: 'Chuông gấp',
    not: [
      [880, 0],
      [880, 0.16],
      [880, 0.32],
      [880, 0.48],
    ],
    lapSau: 1.1,
    song: 'square',
  },
}

const CHO_NHAC = 3000
export const toChuong = (lan) => Math.min(0.4, 0.08 + 0.03 * lan)
export const toNhac = (giay) => Math.min(1, 0.12 + 0.04 * giay)

let ngu
let dauRa
let nhac
let nhip
let luot = 0

export function dungTieng() {
  luot++
  clearInterval(nhip)
  dauRa?.disconnect()
  dauRa = null
  if (!nhac) return
  nhac.onerror = null
  nhac.pause()
  nhac.removeAttribute('src')
  nhac.load()
  nhac = null
}

/** Phát một hồi chuông. */
export function keu(id, to = 0.25) {
  const c = CHUONG[id] ?? CHUONG.nhe
  ngu ??= new AudioContext()
  ngu.resume()
  if (!dauRa) {
    dauRa = ngu.createGain()
    dauRa.connect(ngu.destination)
  }
  const vuong = c.song === 'square'
  for (const [tanSo, sau] of c.not) {
    const o = ngu.createOscillator()
    const g = ngu.createGain()
    const t = ngu.currentTime + sau
    o.type = c.song
    o.frequency.value = tanSo
    g.gain.setValueAtTime(0.0001, t)
    g.gain.exponentialRampToValueAtTime(to * (vuong ? 0.35 : 1), t + 0.02)
    g.gain.exponentialRampToValueAtTime(0.0001, t + (vuong ? 0.12 : 0.9))
    o.connect(g).connect(dauRa)
    o.start(t)
    o.stop(t + 1)
  }
}

/** Phát nhạc lặp lại. Trả về false khi không phát được, null khi đã bị dừng trong lúc chờ. */
export async function phatNhac(id, to, khiHong) {
  dungTieng()
  const cua = luot
  const a = (nhac = new Audio('/api/nhac/nghe?id=' + encodeURIComponent(id)))
  a.loop = true
  a.volume = to
  let hen
  try {
    await Promise.race([a.play(), new Promise((_, hong) => (hen = setTimeout(hong, CHO_NHAC)))])
  } catch {
    if (cua !== luot) return null
    dungTieng()
    return false
  } finally {
    clearTimeout(hen)
  }
  if (cua !== luot) return null
  a.onerror = khiHong
  return true
}

function reoChuong(id) {
  dungTieng()
  let lan = 0
  const mot = () => keu(id, toChuong(lan++))
  mot()
  nhip = setInterval(mot, (CHUONG[id] ?? CHUONG.nhe).lapSau * 1000)
}

/** Báo thức reo, to dần tới khi dungTieng(). Nhạc hỏng hay đã xóa thì dùng chuông nhẹ. */
export async function reo(id) {
  if (CHUONG[id]) return reoChuong(id)
  const duoc = await phatNhac(id, toNhac(0), () => reoChuong('nhe'))
  if (duoc === false) reoChuong('nhe')
  if (!duoc) return
  let giay = 0
  nhip = setInterval(() => (nhac.volume = toNhac(++giay)), 1000)
}
