import { mergeConfig } from 'vite'
import chinh from '../vite.config.js'
import { giaLapJava } from './plugin.js'

export default mergeConfig(chinh, { root: new URL('..', import.meta.url).pathname.slice(1), plugins: [giaLapJava()] })
