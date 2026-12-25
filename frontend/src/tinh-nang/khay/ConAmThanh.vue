<script setup>
import { onUnmounted, ref } from 'vue'
import { doc, gui, nghe } from '@/api.js'
import { hinhCua } from './chay-ngam.js'
import { guiGom } from './gui-gom.js'
import { lam, may } from './trang-thai.js'
import ThanhTruot from './ThanhTruot.vue'
import TrangCon from './TrangCon.vue'

defineEmits(['ve'])
const ds = ref(null)
const cua = new Map()

const tai = () =>
  lam(async () => {
    ds.value = await doc('am-luong/ung-dung')
  })
tai()
onUnmounted(nghe('hien', tai))

function doi(a, muc) {
  a.muc = muc
  if (muc) a.tatTieng = false
  if (!cua.has(a.id))
    cua.set(
      a.id,
      guiGom((v) => gui('am-luong/ung-dung', { id: a.id, muc: v })),
    )
  lam(() => cua.get(a.id)(muc)).then((duoc) => duoc || tai())
}
const doiTatTieng = (a) => lam(() => gui('am-luong/ung-dung', { id: a.id, tatTieng: !a.tatTieng })).then(tai)
const hinh = (a) => (a.tatTieng || !a.muc ? 'volume-x' : a.id === 'am-bao' ? 'bell' : hinhCua(a))
</script>

<template>
  <TrangCon ten="Âm thanh" trang="sound" @ve="$emit('ve')">
    <h4>Phát ra</h4>
    <p>{{ may?.thietBiAm ?? 'Máy chưa có loa hay tai nghe nào' }}</p>
    <h4>Âm lượng từng ứng dụng</h4>
    <template v-if="ds">
      <ThanhTruot
        v-for="a in ds"
        :key="a.id"
        nhat
        :hinh="hinh(a)"
        :ten="a.ten"
        :muc="a.muc"
        :nut="(a.tatTieng ? 'Bật tiếng ' : 'Tắt tiếng ') + a.ten"
        @doi="doi(a, $event)"
        @bam="doiTatTieng(a)"
      />
      <p v-if="!ds.length">Chưa có ứng dụng nào phát tiếng.</p>
    </template>
  </TrangCon>
</template>

<style scoped src="./khay.css"></style>
