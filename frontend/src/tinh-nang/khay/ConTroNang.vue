<script setup>
import Icon from '@/chung/Icon.vue'
import { TRO_NANG } from './nut.js'
import { mo } from './trang-thai.js'
import TrangCon from './TrangCon.vue'

defineEmits(['ve'])
</script>

<template>
  <TrangCon ten="Trợ năng" trang="easeofaccess" @ve="$emit('ve')">
    <button v-for="[ten, trang] in TRO_NANG" :key="trang" class="kr nut" @click="mo('ms-settings:' + trang)">
      <span class="bi"><Icon ten="accessibility" /></span>
      <div>
        <b>{{ ten }}</b><small>Mở trong Cài đặt Windows</small>
      </div>
    </button>
  </TrangCon>
</template>

<style scoped src="./khay.css"></style>
<style scoped src="./dong-bam.css"></style>
