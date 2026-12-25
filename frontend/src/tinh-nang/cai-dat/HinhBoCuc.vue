<script setup>
/* Hình thu nhỏ của một bố cục. trongSuot: đặt chồng lên ảnh hình nền. */
defineProps({ bo: { type: Object, required: true }, trongSuot: { type: Boolean, default: false } })
</script>

<template>
  <span class="mini" :class="['d-' + bo.dock, { trong: trongSuot }]" aria-hidden="true">
    <i v-if="bo.dock !== 'thanh' && !bo.anTren" class="mt" />
    <i class="mw" :class="bo.wid" />
    <i v-if="bo.icon !== 'an'" class="mi" :class="bo.icon" />
    <i class="md" />
  </span>
</template>

<style scoped>
.mini {
  position: relative;
  display: block;
  aspect-ratio: 16/10;
  border-radius: 13px;
  overflow: hidden;
  background: linear-gradient(#5b57a8, #d98aa9 62%, #f3bd97);
}
.mini.trong {
  background: none;
}
i {
  position: absolute;
  background: #fff;
  border-radius: 3px;
}
.mt {
  left: 0;
  right: 0;
  top: 0;
  height: 5%;
  opacity: 0.55;
  border-radius: 0;
}
.mw {
  top: 13%;
  width: 23%;
  height: 27%;
  opacity: 0.9;
}
.mw.phai {
  right: 6%;
}
.mw.trai {
  left: 6%;
}
.mw.giua {
  left: 38.5%;
}
.mi {
  top: 14%;
  width: 6%;
  height: 36%;
  opacity: 0.7;
}
.mi.trai {
  left: 5%;
}
.mi.phai {
  right: 5%;
}
.md {
  opacity: 0.95;
  border-radius: 5px;
}
.d-duoi .md {
  left: 32%;
  right: 32%;
  bottom: 5%;
  height: 11%;
}
.d-thanh .md {
  inset: auto 0 0;
  height: 11%;
  border-radius: 0;
}
.d-trai .md,
.d-phai .md {
  top: 24%;
  bottom: 24%;
  width: 7%;
}
.d-trai .md {
  left: 3%;
}
.d-phai .md {
  right: 3%;
}
.d-trai .mi.trai,
.d-trai .mw.trai {
  left: 14%;
}
.d-phai .mi.phai,
.d-phai .mw.phai {
  right: 15%;
}
</style>
