package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.Test;

class GomLenhTest {
    private final Deque<Runnable> luong = new ArrayDeque<>();
    private final List<Integer> daGhi = new ArrayList<>();

    @Test void keoNhanhChiGhiGiaTriMoiNhat() {
        GomLenh<Integer> g = new GomLenh<>(luong::add, daGhi::add);
        CompletableFuture<Void> dau = g.dat(10);
        g.dat(20);
        g.dat(30);
        assertEquals(1, luong.size());
        luong.poll().run();
        assertEquals(List.of(30), daGhi);
        dau.join();
    }

    @Test void giaTriDenTrongLucDangGhiKhongBiMat() {
        List<GomLenh<Integer>> g = new ArrayList<>();
        g.add(new GomLenh<>(luong::add, m -> {
            daGhi.add(m);
            if (m == 10) g.get(0).dat(50);
        }));
        g.get(0).dat(10);
        while (!luong.isEmpty()) luong.poll().run();
        assertEquals(List.of(10, 50), daGhi);
    }

    @Test void ghiHongThiNguoiGoiBiet() {
        GomLenh<Integer> g = new GomLenh<>(Runnable::run, m -> { throw new LoiWindows("hỏng"); });
        assertThrows(CompletionException.class, () -> g.dat(1).join());
    }
}
