import { expect, it } from 'vitest'
import { xepThe } from './the-noi.js'

const ids = (ds) => ds.map((t) => t.id).join('')
const the = (s) => [...s].map((id) => ({ id }))

it('thẻ mới lên đầu, trùng thì bỏ, tối đa 3', () => {
  const daHien = new Set()
  let ds = xepThe([], daHien, the('a'))
  ds = xepThe(ds, daHien, the('ab'))
  expect(ids(ds)).toBe('ba')
  ds = xepThe(ds, daHien, the('abcd'))
  expect(ids(ds)).toBe('dcb')
  expect(ids(xepThe([], daHien, the('abcd')))).toBe('')
})
