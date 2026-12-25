<script setup>
import { cauHinh, dat } from '@/chung/cau-hinh.js'
import Icon from '@/chung/Icon.vue'
import OUngDung from '@/chung/OUngDung.vue'
import { NHOM, boGhim, ghim } from '@/chung/ung-dung.js'

defineProps({
  ten: { type: String, default: '' },
  ds: { type: Array, required: true },
  sapXep: { type: Boolean, default: false },
  dangChon: { type: String, default: null },
  laMoi: { type: Function, required: true },
})
const emit = defineEmits(['mo', 'menu'])

const daGhim = (a) => cauHinh.dock.includes(a.id)
const doiGhim = (a) => (daGhim(a) ? boGhim(a.id) : ghim(a.id))
const doiNhom = (a, nhom) => dat('nhomUngDung', { [a.id]: nhom })
</script>

<template>
  <section :class="{ rong: ds.length > 9 || !ten }">
    <h2 v-if="ten">{{ ten }}</h2>
    <div class="luoi">
      <div v-for="a in ds" :key="a.id" class="ap">
        <button
          data-o
          class="mo"
          :class="{ chon: a.id === dangChon }"
          :title="a.ten"
          @contextmenu.prevent.stop="emit('menu', { ungDung: a, x: $event.clientX, y: $event.clientY })"
          @click="sapXep ? doiGhim(a) : emit('mo', a)"
        >
          <OUngDung :ung-dung="a" /><span class="ten">{{ a.ten }}</span>
          <em v-if="laMoi(a.id)">Mới</em>
        </button>
        <template v-if="sapXep">
          <select :value="a.nhom" :aria-label="'Nhóm của ' + a.ten" @change="doiNhom(a, $event.target.value)">
            <option v-for="n in NHOM" :key="n">{{ n }}</option>
          </select>
          <button class="pn" :class="{ on: daGhim(a) }" :aria-pressed="daGhim(a)" @click="doiGhim(a)">
            <Icon ten="pin" />{{ daGhim(a) ? 'Đã ghim' : 'Ghim' }}
          </button>
        </template>
      </div>
    </div>
  </section>
</template>

<style scoped>
section {
  background: #ffffff1c;
  border-radius: 28px;
  padding: 16px 18px;
}
.rong {
  grid-column: 1/-1;
}
h2 {
  font-size: 16px;
  font-weight: 800;
  margin-bottom: 10px;
}
.luoi {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(94px, 1fr));
  gap: 12px 6px;
}
.ap {
  text-align: center;
  font-size: 13px;
  min-width: 0;
}
.mo {
  position: relative;
  width: 100%;
  padding: 8px 2px;
  border-radius: 18px;
  line-height: 1.2;
}
.mo:hover,
.chon {
  background: #ffffff33;
}
.chon {
  box-shadow: inset 0 0 0 2px #ffffffb0;
}
em {
  position: absolute;
  top: 2px;
  left: calc(50% + 12px);
  padding: 1px 8px;
  border-radius: 99px;
  background: #ffc24a;
  color: #2b2a4c;
  font-size: 11.5px;
  font-style: normal;
  font-weight: 800;
}
.ten {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  overflow-wrap: anywhere;
}
.mo :deep(.ai) {
  --z: 58px;
  margin: 0 auto 7px;
}
select {
  width: 100%;
  border: 0;
  border-radius: 9px;
  padding: 3px;
  background: #fff;
  color: #2b2a4c;
  font-size: 12.5px;
}
.pn {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  margin-top: 5px;
  padding: 3px 9px;
  border-radius: 99px;
  background: #ffffff26;
  font-size: 12.5px;
}
.pn .i {
  width: 13px;
  height: 13px;
}
.pn.on {
  background: #fff;
  color: #2b2a4c;
}
</style>
