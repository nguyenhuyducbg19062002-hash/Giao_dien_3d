<script setup>
defineProps({ ten: { type: String, required: true }, moTa: { type: String, default: '' } })
const bat = defineModel({ type: Boolean, required: true })
</script>

<template>
  <label class="cg">
    <span
      ><b>{{ ten }}</b
      ><small>{{ moTa }}</small></span
    >
    <input v-model="bat" type="checkbox" class="sw" />
  </label>
</template>

<style scoped>
.cg {
  padding: 2px 6px;
}
small {
  display: block;
  color: var(--soft);
  font-size: 12.5px;
}
</style>
