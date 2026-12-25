import { moCuaSo } from '@/api.js'

/* Mọi việc cài, gỡ, cập nhật ứng dụng làm ở cửa sổ cai-ung-dung. */
export const moTimVaCai = () => moCuaSo('cai-ung-dung', { the: 'tim' })
export const moDaCai = () => moCuaSo('cai-ung-dung')
export const moGo = (a) => moCuaSo('cai-ung-dung', { go: a.ten })
