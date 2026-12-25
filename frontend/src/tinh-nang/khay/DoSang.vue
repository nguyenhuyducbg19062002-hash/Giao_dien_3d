<script setup>
import { onUnmounted, ref } from 'vue'
import { doc, gui, nghe } from '@/api.js'
import Icon from '@/chung/Icon.vue'
import { guiGom } from './gui-gom.js'
import { lam } from './trang-thai.js'
import ThanhTruot from './ThanhTruot.vue'

/* null khi chưa đọc xong; rỗng khi máy không có màn hình nào chỉnh được */
const man = ref(null)
const cungLuc = ref(false)
const cuaMan = new Map()

const tai = () =>
  lam(async () => {
    man.value = await doc('do-sang')
  })
tai()
onUnmounted(nghe('hien', tai))

function ghi(m, muc) {
  m.muc = muc
  if (!cuaMan.has(m.id))
    cuaMan.set(
      m.id,
      guiGom((v) => gui('do-sang', { id: m.id, muc: v })),
    )
  lam(() => cuaMan.get(m.id)(muc)).then((duoc) => duoc || tai())
}
function doi(m, muc) {
  for (const x of cungLuc.value ? man.value : [m]) ghi(x, muc)
}
function doiCungLuc() {
  cungLuc.value = !cungLuc.value
  if (cungLuc.value) doi(man.value[0], man.value[0].muc)
}
</script>

<template>
  <section v-if="man" class="ks">
    <div class="kd">
      <b>Độ sáng</b>
      <button
        v-if="man.length > 1"
        class="kl"
        :class="{ on: cungLuc }"
        :aria-pressed="cungLuc"
        @click="doiCungLuc"
      >
        <Icon ten="link-2" />Chỉnh cùng lúc
      </button>
    </div>
    <ThanhTruot
      v-for="m in man"
      :key="m.id"
      hinh="sun-medium"
      :ten="m.ten"
      :muc="m.muc"
      @doi="doi(m, $event)"
    />
    <p v-if="!man.length">Màn hình này chỉ chỉnh được bằng nút trên màn hình.</p>
  </section>
</template>

<style scoped src="./khay.css"></style>
