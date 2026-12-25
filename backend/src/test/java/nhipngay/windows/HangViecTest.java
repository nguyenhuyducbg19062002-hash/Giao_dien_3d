package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class HangViecTest {
    private final List<HangViec.Viec> tin = new CopyOnWriteArrayList<>();
    private final HangViec hang = new HangViec(tin::add);

    private void doi(String ma, String trangThai) throws InterruptedException {
        while (tin.stream().noneMatch(v -> v.viec().equals(ma) && v.trangThai().equals(trangThai))) Thread.sleep(10);
    }

    @Test void viecSauDoiViecTruoc() throws Exception {
        CountDownLatch mo = new CountDownLatch(1);
        AtomicBoolean chayHai = new AtomicBoolean();
        String a = hang.them("go", "a", "A", t -> {
            mo.await();
            return new HangViec.KetQua("xong", "x");
        }).viec();
        HangViec.Viec b = hang.them("go", "b", "B", t -> {
            chayHai.set(true);
            return new HangViec.KetQua("xong", "x");
        });
        assertEquals("cho", b.trangThai());
        doi(a, "dang-chay");
        assertFalse(chayHai.get());
        assertThrows(LoiCaiGo.class, () -> hang.them("go", "a", "A", t -> null));
        mo.countDown();
        doi(b.viec(), "xong");
    }

    @Test void boViecDangChoThiKhongChay() throws Exception {
        CountDownLatch mo = new CountDownLatch(1);
        AtomicBoolean chayHai = new AtomicBoolean();
        String a = hang.them("go", "a", "A", t -> {
            mo.await();
            return new HangViec.KetQua("xong", "x");
        }).viec();
        String b = hang.them("go", "b", "B", t -> {
            chayHai.set(true);
            return new HangViec.KetQua("xong", "x");
        }).viec();
        hang.dung(b);
        doi(b, "huy");
        doi(a, "dang-chay");
        assertThrows(LoiCaiGo.class, () -> hang.dung(a));
        mo.countDown();
        String c = hang.them("go", "c", "C", t -> new HangViec.KetQua("xong", "x")).viec();
        doi(c, "xong");
        assertFalse(chayHai.get());
    }

    @Test void loiBatNgoKhongLamKetHang() throws Exception {
        doi(hang.them("go", "a", "A", t -> { throw new LoiCaiGo("câu"); }).viec(), "loi");
        doi(hang.them("go", "b", "B", t -> new HangViec.KetQua("xong", "x")).viec(), "xong");
        assertEquals("câu", hang.tatCa().get(0).chu());
    }
}
