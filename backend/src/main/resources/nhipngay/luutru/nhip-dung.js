/* Nhịp Ngày gắn vào trang đầu của gói hình nền web người dùng tải lên. */
;(() => {
  /* dừng và chạy lại theo tin của HinhNen.vue */
  let chay = true
  let daDung = []
  const cho = []
  const raf = window.requestAnimationFrame.bind(window)
  window.requestAnimationFrame = (f) => (chay ? raf(f) : (cho.push(f), 0))
  addEventListener('message', (e) => {
    if (e.data === 'dung' && chay) {
      chay = false
      const phim = [...document.querySelectorAll('video, audio')].filter((x) => !x.paused)
      const css = document.getAnimations().filter((x) => x.playState === 'running')
      daDung = [...phim, ...css]
      for (const x of daDung) x.pause()
    }
    if (e.data === 'chay' && !chay) {
      chay = true
      for (const x of daDung) x.play()?.catch?.(() => {})
      for (const f of cho.splice(0)) raf(f)
    }
  })

  /* khung cách ly coi tệp của chính gói là từ nơi khác: xin quyền đọc để WebGL và canvas dùng được ảnh */
  for (const L of [HTMLImageElement, HTMLMediaElement]) {
    const goc = Object.getOwnPropertyDescriptor(L.prototype, 'src')
    Object.defineProperty(L.prototype, 'src', {
      ...goc,
      set(v) {
        if (this.crossOrigin === null) this.crossOrigin = 'anonymous'
        goc.set.call(this, v)
      },
    })
  }
  new MutationObserver((ds) => {
    for (const d of ds)
      for (const n of d.addedNodes)
        if ((n instanceof HTMLImageElement || n instanceof HTMLMediaElement) && n.crossOrigin === null) n.crossOrigin = 'anonymous'
  }).observe(document, { childList: true, subtree: true })

  /* CSP không chặn được WebRTC, đường duy nhất còn lại để gói gọi ra mạng */
  for (const ten of ['RTCPeerConnection', 'webkitRTCPeerConnection', 'WebTransport']) delete window[ten]

  /* khung cách ly không có kho lưu, gói nào đọc tới sẽ hỏng ngay từ đầu */
  for (const ten of ['localStorage', 'sessionStorage']) {
    try {
      window[ten].getItem('')
    } catch {
      const m = new Map()
      const kho = {
        getItem: (k) => m.get(String(k)) ?? null,
        setItem: (k, v) => void m.set(String(k), String(v)),
        removeItem: (k) => void m.delete(String(k)),
        clear: () => m.clear(),
        key: (i) => [...m.keys()][i] ?? null,
        get length() {
          return m.size
        },
      }
      Object.defineProperty(window, ten, { value: kho })
    }
  }

  /* giấu đồng hồ và nút chỉnh có sẵn trong gói, Nhịp Ngày đã có đồng hồ */
  const tat = {}
  for (const k of ['clock', 'date', 'showclock', 'showvdate', 'showseal', 'showprogress']) tat[k] = { value: false }
  tat.quality = { value: 'high' } // không tự hạ nét khi máy bận
  addEventListener('DOMContentLoaded', () => {
    const kieu = document.createElement('style')
    kieu.textContent = '#gear,#hint,#ki-gear{display:none!important}'
    document.head.append(kieu)
  })
  addEventListener('load', () =>
    setTimeout(() => {
      try {
        window.wallpaperPropertyListener?.applyUserProperties?.(tat)
      } catch {
        /* gói không nhận thì thôi */
      }
    }, 60),
  )
})()
