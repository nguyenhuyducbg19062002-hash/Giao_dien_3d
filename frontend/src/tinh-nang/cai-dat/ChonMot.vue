<script setup>
/* chon: [[giá trị, chữ hiện], ...] */
defineProps({ ten: { type: String, required: true }, chon: { type: Array, required: true } })
const giaTri = defineModel({ type: [String, Number], required: true })
</script>

<template>
  <div class="r2" role="group" :aria-label="ten">
    <span>{{ ten }}</span>
    <div class="chips">
      <button
        v-for="[v, chu] in chon"
        :key="v"
        :class="{ on: v === giaTri }"
        :aria-pressed="v === giaTri"
        @click="giaTri = v"
      >
        {{ chu }}
      </button>
    </div>
  </div>
</template>
