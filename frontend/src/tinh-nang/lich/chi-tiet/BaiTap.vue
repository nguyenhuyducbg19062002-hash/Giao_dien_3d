<script setup>
import { computed } from 'vue'
import { sua } from '../kho-lich.js'
import { hiepDaXong, themBai } from '../viec-va-bai.js'
import BaiMot from './BaiMot.vue'

const props = defineProps({ l: { type: Object, required: true }, ngay: { type: String, required: true } })
const dangTap = computed(() =>
  (props.l.baiTap ?? []).findIndex((b, i) => b.hiep.some((_, j) => !hiepDaXong(props.l, props.ngay, i, j))),
)
function them(v) {
  const ten = v.target.value.trim()
  if (!ten) return
  sua(props.l.id, (x) => themBai(x, ten))
  v.target.value = ''
}
</script>

<template>
  <h3>Bài tập</h3>
  <BaiMot v-for="(b, i) in l.baiTap ?? []" :key="i" :l="l" :ngay="ngay" :so="i" :nay="i === dangTap" />
  <input
    class="o-nhap"
    aria-label="Thêm bài tập"
    placeholder="Thêm bài tập, bấm Enter"
    @keydown.enter="them"
  />
</template>

<style scoped>
h3 {
  font-size: 16px;
  font-weight: 800;
  margin: 20px 0 6px;
}
</style>
