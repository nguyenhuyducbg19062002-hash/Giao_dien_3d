package nhipngay.windows;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Mỗi lúc chỉ một việc cài hoặc gỡ, việc sau xếp hàng. */
public final class HangViec {
    private static final int GIU_VIEC_CU = 20;

    /** trangThai: cho, dang-chay, xong, loi, huy, chua-ro. loai: go, cai, cap-nhat, tep. dungDuoc: lúc này bấm Dừng được. */
    public record Viec(String viec, String loai, String id, String ten, String trangThai, String chu, boolean dungDuoc) {
        public boolean dangLam() {
            return trangThai.equals("cho") || trangThai.equals("dang-chay");
        }
    }

    record KetQua(String trangThai, String chu) {}

    @FunctionalInterface
    interface CongViec {
        KetQua chay(TheoDoi t) throws Exception;
    }

    /** Cách một việc đang chạy báo tiến độ và biết người dùng đã bấm Dừng. */
    final class TheoDoi {
        private final String viec;
        private volatile boolean dung;

        private TheoDoi(String viec) {
            this.viec = viec;
        }

        void bao(String chu, boolean dungDuoc) {
            doi(viec, "dang-chay", chu, dungDuoc);
        }

        boolean daDung() {
            return dung;
        }
    }

    private final Map<String, Viec> viec = new LinkedHashMap<>();
    private final Map<String, TheoDoi> theoDoi = new LinkedHashMap<>();
    private final Consumer<Viec> nghe;
    private final ExecutorService luong = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "cai-go-ung-dung");
        t.setDaemon(true);
        return t;
    });
    private int so;

    public HangViec(Consumer<Viec> nghe) {
        this.nghe = nghe;
    }

    public synchronized List<Viec> tatCa() {
        return new ArrayList<>(viec.values());
    }

    synchronized Viec them(String loai, String id, String ten, CongViec c) {
        if (viec.values().stream().anyMatch(v -> v.id().equals(id) && v.dangLam())) throw new LoiCaiGo(ten + " đang được xử lý rồi.");
        String ma = "v" + ++so;
        boolean ban = viec.values().stream().anyMatch(Viec::dangLam);
        Viec v = new Viec(ma, loai, id, ten, "cho", ban ? "Đang đợi việc trước xong" : "Đang chuẩn bị", true);
        viec.put(ma, v);
        viec.values().stream().filter(x -> !x.dangLam()).map(Viec::viec).limit(Math.max(0, viec.size() - GIU_VIEC_CU)).toList().forEach(viec::remove);
        theoDoi.put(ma, new TheoDoi(ma));
        nghe.accept(v);
        luong.execute(() -> lam(ma, c));
        return v;
    }

    public synchronized void dung(String ma) {
        Viec v = viec.get(ma);
        if (v == null || !v.dangLam()) return;
        if (v.trangThai().equals("cho")) {
            theoDoi.remove(ma);
            doi(ma, "huy", "Đã bỏ, chưa làm gì với " + v.ten() + ".", false);
        } else if (v.dungDuoc()) theoDoi.get(ma).dung = true;
        else throw new LoiCaiGo("Đang cài dở, dừng lúc này dễ làm hỏng ứng dụng. Nếu trình cài có cửa sổ riêng, hãy bấm Hủy ở đó.");
    }

    private void lam(String ma, CongViec c) {
        TheoDoi t;
        synchronized (this) {
            t = theoDoi.get(ma);
            if (t == null) return;
            doi(ma, "dang-chay", "Đang chuẩn bị", false);
        }
        KetQua k;
        try {
            k = c.chay(t);
        } catch (LoiCaiGo e) {
            k = new KetQua("loi", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            k = new KetQua("loi", "Có lỗi khi làm việc này: " + e.getMessage());
        }
        synchronized (this) {
            theoDoi.remove(ma);
            doi(ma, k.trangThai(), k.chu(), false);
        }
    }

    private synchronized void doi(String ma, String trangThai, String chu, boolean dungDuoc) {
        Viec cu = viec.get(ma);
        Viec moi = new Viec(ma, cu.loai(), cu.id(), cu.ten(), trangThai, chu, dungDuoc);
        if (moi.equals(cu)) return;
        viec.put(ma, moi);
        nghe.accept(moi);
    }
}
