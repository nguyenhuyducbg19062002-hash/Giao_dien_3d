<script setup>
import { cauHinh } from '@/chung/cau-hinh.js'

const phan = defineModel({ type: Object, required: true })
defineEmits(['tuDoi'])

const TEN = { nen: 'Hình nền', cho: 'Màn hình chờ', ui: 'Biểu tượng và dock', term: 'Terminal' }
</script>

<template>
  <div class="opt">
    <label v-for="(ten, p) in TEN" :key="p"><input v-model="phan[p]" type="checkbox" />{{ ten }}</label>
    <label class="r">
      Tự đổi
      <select :value="cauHinh.giaoDien.tuDoi" @change="$emit('tuDoi', Number($event.target.value))">
        <option :value="0">Không</option>
        <option :value="3600">Mỗi giờ</option>
        <option :value="86400">Mỗi ngày</option>
      </select>
    </label>
  </div>
</template>
