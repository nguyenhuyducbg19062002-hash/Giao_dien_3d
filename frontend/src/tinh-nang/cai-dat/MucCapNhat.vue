<script setup>
import { computed, onMounted, ref } from 'vue'
import { doc, gui } from '@/api.js'
import { donDuong, laTepCai, soBan } from './cap-nhat.js'
import { dungLam } from '@/chung/lam.js'

const NHAN = { moi: 'Mới hơn', nay: 'Bản đang dùng', cu: 'Cũ hơn bản đang dùng' }
const phienBan = ref('')
const ds = ref(null)
const duong = ref('')
const dangCai = ref('')
const { loi, dangLam, lam } = dungLam()
const { loi: loiTim, dangLam: dangTim, lam: lamTim } = dungLam()

const duongSach = computed(() => donDuong(duong.value))
const tim = () => lamTim(async () => (ds.value = (await doc('cap-nhat/tim')) ?? []))
const capNhat = (d) =>
  lam(async () => {
    const r = await gui('cap-nhat', { duong: d })
    dangCai.value = r?.phienBan || 'mới'
  })

onMounted(() => {
  lam(async () => (phienBan.value = (await doc('che-do')).phienBan))
  tim()
})
</script>

<template>
  <p class="ban">
    Phiên bản đang dùng: <b>{{ phienBan }}</b>
  </p>
  <p v-if="dangCai" class="xong" role="status">
    Đang cài bản {{ dangCai }}. Nhịp Ngày sẽ tự tắt rồi mở lại, bạn không cần làm gì.
  </p>
  <template v-else>
    <h3>Tệp cài trong thư mục Tải xuống</h3>
    <ul v-if="ds?.length">
      <li v-for="t in ds" :key="t.duong">
        <div>
          <b>{{ t.ten }}</b>
          <small>{{ NHAN[soBan(t.phienBan, phienBan)] ?? 'Bản ' + t.phienBan }}</small>
        </div>
        <button class="pri" :disabled="dangLam" @click="capNhat(t.duong)">
          {{ soBan(t.phienBan, phienBan) === 'nay' ? 'Cài lại' : 'Cập nhật' }}
        </button>
      </li>
    </ul>
    <p v-else-if="ds">Không thấy tệp NhipNgay-Setup nào trong Tải xuống.</p>
    <p v-if="loiTim" class="loi" role="alert">{{ loiTim }}</p>
    <button class="sec" :disabled="dangTim" @click="tim">Tìm lại</button>

    <h3>Hoặc dán đường dẫn tới tệp</h3>
    <form class="r1 bf" @submit.prevent="capNhat(duongSach)">
      <input
        v-model="duong"
        type="text"
        placeholder="D:\NhipNgay-Setup-0.2.0.exe"
        aria-label="Đường dẫn tệp cài"
        spellcheck="false"
      />
      <button class="pri" :disabled="dangLam || !laTepCai(duongSach)">Cập nhật</button>
    </form>
    <p v-if="duongSach && !laTepCai(duongSach)">Tệp cài phải có tên dạng NhipNgay-Setup-số bản.exe.</p>
    <p v-else>Trong Explorer, bấm chuột phải vào tệp, chọn Sao chép dưới dạng đường dẫn, rồi dán vào đây.</p>
    <p v-if="loi" class="loi" role="alert">{{ loi }}</p>
  </template>
  <p class="giu">
    <b>Lịch, báo thức, giao diện và mọi cài đặt được giữ lại.</b> Bản cũ của chương trình được xóa sạch rồi
    mới chép bản mới.
  </p>
</template>

<style scoped>
h3 {
  font-size: 16px;
  font-weight: 800;
  margin-top: 4px;
}
.ban b,
.giu b {
  color: var(--ink);
}
ul {
  list-style: none;
  padding: 0;
  display: grid;
  gap: 7px;
}
li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px 10px 16px;
  border-radius: 18px;
  background: var(--field);
}
li div {
  min-width: 0;
  overflow-wrap: anywhere;
}
small {
  display: block;
  color: var(--soft);
}
.pri {
  flex: none;
  padding: 9px 20px;
}
form.bf {
  flex-direction: row;
  padding: 10px;
}
form input {
  flex: 1;
  min-width: 0;
}
.xong,
.giu {
  padding: 13px 16px;
  border-radius: 18px;
  background: var(--field);
}
</style>
