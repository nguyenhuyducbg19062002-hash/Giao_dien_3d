<script setup>
import ThanhUngDung from '@/tinh-nang/thanh/ThanhUngDung.vue'
import { taiUngDung, theoDoiDangMo } from '@/chung/ung-dung.js'
import { theoDoiBoCuc } from '@/tinh-nang/thanh/dong-bo-cuc.js'

taiUngDung()
theoDoiDangMo()
theoDoiBoCuc()
</script>

<template><ThanhUngDung /></template>
