<script setup>
import { computed } from 'vue'
import Icon from '@/chung/Icon.vue'

const props = defineProps({ spotify: { type: Object, required: true } })
defineEmits(['lam'])

const dong1 = computed(() => {
  if (!props.spotify.dangMo) return 'Spotify chưa mở'
  return props.spotify.baiHat ?? 'Chưa phát bài nào'
})
const dong2 = computed(() => {
  const s = props.spotify
  if (!s.dangMo) return 'Mở để nghe và điều khiển ngay tại đây'
  if (!s.baiHat) return 'Bấm phát, hoặc chọn nhạc trong Spotify'
  return [s.ngheSi, s.dangPhat ? '' : 'Đang dừng'].filter(Boolean).join(' · ')
})
</script>

<template>
  <section class="bf" aria-label="Ứng dụng Spotify trên máy">
    <div class="bai">
      <span class="bi"><Icon ten="music" /></span>
      <div class="chu" aria-live="polite">
        <b :title="dong1">{{ dong1 }}</b>
        <small :title="dong2">{{ dong2 }}</small>
      </div>
    </div>
    <div v-if="spotify.dangMo" class="nut">
      <button class="wb" aria-label="Bài trước" @click="$emit('lam', 'truoc')">
        <Icon ten="skip-back" />
      </button>
      <button class="phat" :aria-label="spotify.dangPhat ? 'Dừng' : 'Phát'" @click="$emit('lam', 'phat')">
        <Icon :ten="spotify.dangPhat ? 'pause' : 'play'" />
      </button>
      <button class="wb" aria-label="Bài sau" @click="$emit('lam', 'sau')">
        <Icon ten="skip-forward" />
      </button>
    </div>
    <button class="sec" @click="$emit('lam', 'mo')">
      <Icon ten="external-link" />{{ spotify.dangMo ? 'Hiện Spotify' : 'Mở Spotify' }}
    </button>
  </section>
</template>

<style scoped>
.bf {
  gap: 14px;
}
.bai {
  display: flex;
  align-items: center;
  gap: 14px;
}
.bi {
  width: 52px;
  height: 52px;
  border-radius: 16px;
}
.chu {
  min-width: 0;
  flex: 1;
}
.chu > * {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.chu b {
  font-size: 17px;
}
small {
  color: var(--soft);
  font-size: 13.5px;
}
.nut {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
}
.nut .wb {
  width: 42px;
  height: 42px;
}
.phat {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--acc);
  color: var(--at);
  transition: scale 0.14s var(--ease);
}
.phat:active {
  scale: 0.94;
}
.phat :deep(.i) {
  width: 24px;
  height: 24px;
  fill: currentColor;
}
.sec {
  align-self: center;
}
</style>
