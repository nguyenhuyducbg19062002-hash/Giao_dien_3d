<script setup>
import { nextTick, onMounted, ref } from 'vue'
import Icon from '@/chung/Icon.vue'

const props = defineProps({
  x: { type: Number, required: true },
  y: { type: Number, required: true },
  dong: { type: Array, required: true },
})
const emit = defineEmits(['chon', 'thoi'])
const bang = ref(null)
const cho = ref({ left: props.x + 'px', top: props.y + 'px' })

onMounted(async () => {
  const { width, height } = bang.value.getBoundingClientRect()
  const vua = (v, dai, het) => Math.max(8, Math.min(v, het - dai - 8)) + 'px'
  cho.value = { left: vua(props.x, width, innerWidth), top: vua(props.y, height, innerHeight) }
  await nextTick()
  bang.value.focus()
})
function phim(v) {
  const nut = [...bang.value.children].filter((e) => e.tagName === 'BUTTON')
  const i = nut.indexOf(v.target)
  if (v.key === 'Escape' || v.key === 'Tab') emit('thoi')
  else if (v.key === 'ArrowDown') nut[(i + 1) % nut.length].focus()
  else if (v.key === 'ArrowUp') nut[(i <= 0 ? nut.length : i) - 1].focus()
  else return
  v.preventDefault()
}
</script>

<template>
  <div class="phu" @pointerdown.self="emit('thoi')" @contextmenu.prevent="emit('thoi')">
    <div ref="bang" class="menu" role="menu" tabindex="-1" :style="cho" @keydown.stop="phim">
      <template v-for="(d, i) in dong" :key="i">
        <button v-if="d" role="menuitem" @click="emit('chon', d.viec)">
          <Icon :ten="d.hinh" />{{ d.ten }}
        </button>
        <hr v-else />
      </template>
    </div>
  </div>
</template>

<style scoped>
.phu {
  position: fixed;
  inset: 0;
  z-index: 30;
}
.menu {
  position: absolute;
  min-width: 216px;
  max-height: calc(100vh - 16px);
  overflow: auto;
  scrollbar-width: thin;
  background: var(--dac);
  border-radius: 18px;
  padding: 7px;
  box-shadow:
    0 0 0 1px color-mix(in srgb, var(--soft) 22%, transparent),
    0 14px 40px #0d082a50;
  outline: none;
}
button {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 7px 12px;
  border-radius: 12px;
  text-align: left;
}
button:hover,
button:focus-visible {
  background: var(--field);
  outline: none;
}
.i {
  width: 17px;
  height: 17px;
  color: var(--soft);
}
hr {
  border: 0;
  height: 1px;
  background: var(--field);
  margin: 5px 10px;
}
</style>
