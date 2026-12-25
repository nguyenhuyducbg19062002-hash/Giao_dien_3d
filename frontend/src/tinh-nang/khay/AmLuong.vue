<script setup>
import { computed } from 'vue'
import { gui } from '@/api.js'
import Icon from '@/chung/Icon.vue'
import { guiGom } from './gui-gom.js'
import { lam, may, taiMay } from './trang-thai.js'
import ThanhTruot from './ThanhTruot.vue'

defineEmits(['tung-ung-dung'])
const im = computed(() => may.value.tatTieng || !may.value.amLuong)
const guiMuc = guiGom((muc) => gui('am-luong', { muc }))

async function doi(muc) {
  may.value = { ...may.value, amLuong: muc, tatTieng: may.value.tatTieng && !muc }
  if (!(await lam(() => guiMuc(muc)))) taiMay()
}
const doiTatTieng = () =>
  lam(async () => {
    await gui('am-luong', { tatTieng: !may.value.tatTieng })
    await taiMay()
  })
</script>

<template>
  <section v-if="may" class="ks">
    <div class="kd">
      <b>Âm lượng</b>
      <button class="kl" @click="$emit('tung-ung-dung')">Từng ứng dụng<Icon ten="chevron-right" /></button>
    </div>
    <ThanhTruot
      v-if="may.thietBiAm"
      :hinh="im ? 'volume-x' : 'volume-2'"
      :ten="may.thietBiAm"
      :muc="may.amLuong"
      :nut="may.tatTieng ? 'Bật tiếng' : 'Tắt tiếng'"
      @doi="doi"
      @bam="doiTatTieng"
    />
    <p v-else>Máy chưa có loa hay tai nghe nào.</p>
  </section>
</template>

<style scoped src="./khay.css"></style>
