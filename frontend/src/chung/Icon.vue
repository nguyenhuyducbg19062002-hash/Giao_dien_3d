<script setup>
defineProps({ ten: { type: String, required: true } })
</script>

<template>
  <svg class="i" aria-hidden="true"><use :href="'/bieu-tuong.svg#i-' + ten" /></svg>
</template>
