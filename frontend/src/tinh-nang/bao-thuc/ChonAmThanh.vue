<script setup>
import { computed, onUnmounted, ref, useTemplateRef, watch } from 'vue'
import Icon from '@/chung/Icon.vue'
import { CHUONG, dungTieng, keu, phatNhac } from './am-thanh.js'
import { LOAI_TEP, nhacCuaBan, themNhac, xoaNhac } from './nhac.js'

const am = defineModel({ type: String, required: true })
const emit = defineEmits(['nhan-tin'])
const oTep = useTemplateRef('oTep')
const dangNghe = ref(false)
const dangThem = ref(false)
const laNhac = computed(() => nhacCuaBan.value.some((n) => n.id === am.value))

function dung() {
  if (dangNghe.value) dungTieng()
  dangNghe.value = false
}
watch(am, dung)
onUnmounted(dung)

async function nghe() {
  if (dangNghe.value) return dung()
  if (!laNhac.value) return keu(am.value)
  dangNghe.value = true
  if ((await phatNhac(am.value, 0.7, dung)) !== false) return
  dangNghe.value = false
  emit('nhan-tin', 'Không phát được bản nhạc này')
}

async function them(v) {
  const tep = [...v.target.files]
  v.target.value = ''
  if (!tep.length) return
  dangThem.value = true
  const { them: xong, loi } = await themNhac(tep)
  dangThem.value = false
  if (xong.length) am.value = xong.at(-1).id
  const daThem = xong.length ? 'Đã thêm nhạc ' + xong.map((n) => n.ten).join(', ') : ''
  emit('nhan-tin', [daThem, ...loi].filter(Boolean).join('. '))
}

async function xoa() {
  const { id, ten } = nhacCuaBan.value.find((n) => n.id === am.value)
  dung()
  try {
    const n = await xoaNhac(id)
    am.value = 'nhe'
    emit('nhan-tin', `Đã xóa ${ten}${n ? `. ${n} báo thức chuyển sang Chuông nhẹ` : ''}`)
  } catch (e) {
    emit('nhan-tin', e.message)
  }
}
</script>

<template>
  <div class="r2">
    <span>Âm thanh</span>
    <div class="hang">
      <select v-model="am" aria-label="Âm thanh">
        <optgroup label="Chuông có sẵn">
          <option v-for="(c, id) in CHUONG" :key="id" :value="id">{{ c.ten }}</option>
        </optgroup>
        <optgroup v-if="nhacCuaBan.length" label="Nhạc của bạn">
          <option v-for="n in nhacCuaBan" :key="n.id" :value="n.id">{{ n.ten }}</option>
        </optgroup>
      </select>
      <button type="button" class="sec" @click="nghe">{{ dangNghe ? 'Dừng' : 'Nghe thử' }}</button>
      <button type="button" class="sec" :disabled="dangThem" @click="oTep.click()">
        {{ dangThem ? 'Đang thêm...' : 'Thêm nhạc' }}
      </button>
      <button
        v-if="laNhac"
        type="button"
        class="wb"
        aria-label="Xóa bản nhạc này"
        title="Xóa bản nhạc này"
        @click="xoa"
      >
        <Icon ten="trash-2" />
      </button>
      <input ref="oTep" type="file" :accept="LOAI_TEP" multiple hidden @change="them" />
    </div>
  </div>
</template>

<style scoped>
.hang {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 10px;
  min-width: 0;
}
select {
  max-width: 190px;
  text-overflow: ellipsis;
}
</style>
