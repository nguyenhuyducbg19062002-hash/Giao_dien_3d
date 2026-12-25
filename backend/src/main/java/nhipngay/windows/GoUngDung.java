package nhipngay.windows;

import java.io.IOException;
import java.nio.file.Path;

/** Gỡ một ứng dụng đã liệt kê. Chỉ báo đã gỡ khi mục của nó biến mất khỏi Windows. */
public final class GoUngDung {
    private static final int NHIP_MS = 400;
    private static final int GIAO_VIEC_MS = 5_000;
    private static final int MSI_HUY = 1602;
    private static final int MSI_DANG_BAN = 1618;
    private static final int MSI_CAN_KHOI_DONG_LAI = 3010;

    private final UngDungDaCai daCai;
    private final GoiStore store;
    private final HangViec hang;
    /** Trình gỡ đóng rồi thì đợi thêm bấy lâu cho registry kịp đổi; và lâu hơn khi nó chuyển việc cho chương trình khác (Steam). */
    private final long choThem;
    private final long choGiaoViec;

    public GoUngDung(UngDungDaCai daCai, GoiStore store, HangViec hang) {
        this(daCai, store, hang, 15_000, 300_000);
    }

    GoUngDung(UngDungDaCai daCai, GoiStore store, HangViec hang, long choThem, long choGiaoViec) {
        this.daCai = daCai;
        this.store = store;
        this.hang = hang;
        this.choThem = choThem;
        this.choGiaoViec = choGiaoViec;
    }

    public HangViec.Viec go(String id) throws IOException {
        if (id.startsWith("s:")) {
            GoiStore.Goi g = store.tim(id);
            if (g == null) throw daMat();
            return hang.them("go", id, g.ten(), t -> store.go(g, t));
        }
        UngDungDaCai.Khoa k = daCai.tim(id);
        if (k == null) throw daMat();
        String khongGo = UngDungDaCai.khongGo(k);
        if (khongGo != null) throw new LoiCaiGo(khongGo);
        return hang.them("go", id, k.chu("DisplayName"), t -> goThuong(k, t));
    }

    private static LoiCaiGo daMat() {
        return new LoiCaiGo("Không còn thấy ứng dụng này. Hãy tải lại danh sách.");
    }

    private HangViec.KetQua goThuong(UngDungDaCai.Khoa cu, HangViec.TheoDoi t) throws InterruptedException {
        String ten = cu.chu("DisplayName");
        UngDungDaCai.Khoa k = UngDungDaCai.docLai(cu);
        if (k == null) return new HangViec.KetQua("xong", ten + " đã được gỡ từ trước.");
        String msi = k.maMsi();
        DongLenh d = msi != null ? new DongLenh(DongLenh.heThong("msiexec.exe"), "/x " + msi) : DongLenh.tach(k.chu("UninstallString"));
        if (d == null) throw new LoiCaiGo("Không tìm thấy trình gỡ của " + ten + ". Có thể thư mục của nó đã bị xóa.");
        t.bao("Đang mở trình gỡ của " + ten + ". Windows có thể hỏi quyền quản trị.", false);
        try (ChuongTrinhMo p = ChuongTrinhMo.mo(d.chuongTrinh(), d.thamSo(), Path.of(d.chuongTrinh()).getParent().toString())) {
            return cho(p, k, ten, msi != null, t);
        } catch (ChuongTrinhMo.DaTuChoi e) {
            return new HangViec.KetQua("huy", "Bạn đã không cho quyền, " + ten + " vẫn còn nguyên.");
        }
    }

    private HangViec.KetQua cho(ChuongTrinhMo p, UngDungDaCai.Khoa k, String ten, boolean msi, HangViec.TheoDoi t) throws InterruptedException {
        long mo = System.currentTimeMillis();
        long dong = 0;
        while (true) {
            boolean chay = p.conChay();
            if (!k.conDo()) return new HangViec.KetQua("xong", "Đã gỡ " + ten + "." + (msi && !chay && p.maThoat() == MSI_CAN_KHOI_DONG_LAI ? " Khởi động lại máy để dọn nốt." : ""));
            if (t.daDung()) return new HangViec.KetQua("chua-ro", "Đã thôi chờ. Trình gỡ của " + ten + " có thể vẫn đang mở.");
            long gio = System.currentTimeMillis();
            if (chay) {
                dong = 0;
                t.bao("Đang chờ trình gỡ của " + ten, true);
            } else {
                if (dong == 0) dong = gio;
                int ma = p.maThoat();
                if (msi && ma == MSI_HUY) return new HangViec.KetQua("huy", "Bạn đã hủy, " + ten + " vẫn còn nguyên.");
                if (msi && ma == MSI_DANG_BAN) return new HangViec.KetQua("loi", "Windows đang cài hoặc gỡ ứng dụng khác. Đợi xong rồi thử lại.");
                boolean giaoViec = !msi && ma == 0 && !p.coTienTrinhCon() && dong - mo < GIAO_VIEC_MS;
                if (gio - dong > (giaoViec ? choGiaoViec : choThem))
                    return new HangViec.KetQua("chua-ro", "Trình gỡ đã đóng nhưng " + ten + " vẫn còn trong máy. Có thể bạn đã bấm hủy.");
                t.bao(giaoViec ? "Trình gỡ của " + ten + " đã chuyển sang cửa sổ khác. Đang đợi gỡ xong" : "Đang kiểm tra " + ten + " đã được gỡ chưa", true);
            }
            Thread.sleep(NHIP_MS);
        }
    }
}
