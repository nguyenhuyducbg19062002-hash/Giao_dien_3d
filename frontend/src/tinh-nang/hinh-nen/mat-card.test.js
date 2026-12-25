import { afterEach, expect, it, vi } from 'vitest'
import { effectScope } from 'vue'
import { khiCardHoiLai } from './mat-card.js'

afterEach(() => vi.unstubAllGlobals())

it('card đồ họa khởi động lại thì dựng lại hình nền, mỗi lần một lượt', () => {
  const chuong = new EventTarget()
  chuong.getContext = () => ({ getExtension: () => null })
  vi.stubGlobal('document', { createElement: () => chuong })
  const dungLai = vi.fn()
  const vung = effectScope()
  vung.run(() => khiCardHoiLai(dungLai))

  const mat = new Event('webglcontextlost', { cancelable: true })
  chuong.dispatchEvent(mat)
  expect(mat.defaultPrevented).toBe(true)
  expect(dungLai).not.toHaveBeenCalled()
  chuong.dispatchEvent(new Event('webglcontextrestored'))
  chuong.dispatchEvent(new Event('webglcontextrestored'))
  expect(dungLai).toHaveBeenCalledTimes(2)

  vung.stop()
  chuong.dispatchEvent(new Event('webglcontextrestored'))
  expect(dungLai).toHaveBeenCalledTimes(2)
})
