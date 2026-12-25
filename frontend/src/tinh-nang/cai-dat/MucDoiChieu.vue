<script setup>
import { DOI_CHIEU } from './doi-chieu.js'
</script>

<template>
  <p>
    Nhịp Ngày chỉ thay phần nhìn, Windows bên dưới giữ nguyên. Đây là chỗ của từng thứ trên thanh tác vụ và
    menu Windows.
  </p>
  <template v-for="n in DOI_CHIEU" :key="n.ten">
    <h3>{{ n.ten }}</h3>
    <dl>
      <div v-for="[ten, cho] in n.ds" :key="ten">
        <dt>{{ ten }}</dt>
        <dd>{{ cho }}</dd>
      </div>
    </dl>
  </template>
</template>

<style scoped>
h3 {
  font-size: 16px;
  font-weight: 800;
  margin-top: 6px;
}
dl {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 7px;
}
dl div {
  background: var(--field);
  border-radius: 14px;
  padding: 9px 13px;
}
dt {
  font-weight: 800;
}
dd {
  margin: 0;
  color: var(--soft);
  font-size: 13px;
}
@container (max-width: 760px) {
  dl {
    grid-template-columns: 1fr;
  }
}
</style>
