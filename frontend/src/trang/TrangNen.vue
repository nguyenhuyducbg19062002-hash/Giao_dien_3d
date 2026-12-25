<script setup>
import LopNen from '@/tinh-nang/man-hinh-chinh/LopNen.vue'
import BieuTuongManHinh from '@/tinh-nang/man-hinh-chinh/BieuTuongManHinh.vue'
import GioVaLich from '@/tinh-nang/man-hinh-chinh/GioVaLich.vue'
import { tuDoiGiaoDien } from '@/tinh-nang/giao-dien/tu-doi.js'
import { guiHinhNenTinh } from '@/tinh-nang/man-hinh-chinh/hinh-nen-tinh.js'

guiHinhNenTinh()
tuDoiGiaoDien()
</script>

<template>
  <LopNen>
    <BieuTuongManHinh />
    <GioVaLich />
  </LopNen>
</template>
