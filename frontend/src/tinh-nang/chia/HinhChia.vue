<script setup>
/* Hình thu nhỏ của một cách chia. Ô có thể chứa nội dung qua slot. */
defineProps({ o: { type: Array, required: true } })
const phan = (n) => n * 100 + '%'
</script>

<template>
  <span class="hinh-chia">
    <span
      v-for="(c, i) in o"
      :key="i"
      class="o"
      :style="{ left: phan(c.x), top: phan(c.y), width: phan(c.w), height: phan(c.h) }"
    >
      <slot :o="c" :i="i"><i /></slot>
    </span>
  </span>
</template>

<style scoped>
.hinh-chia {
  position: relative;
  display: block;
  aspect-ratio: 16/10;
}
.o {
  position: absolute;
  padding: 2px;
}
i {
  display: block;
  height: 100%;
  border-radius: 5px;
  background: color-mix(in srgb, var(--soft) 42%, var(--dac));
}
</style>
