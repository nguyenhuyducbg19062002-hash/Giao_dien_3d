package nhipngay.windows;

import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.POINT;
import com.sun.jna.platform.win32.WinUser;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Chia màn hình chính cho nhiều ứng dụng: ứng dụng chưa mở thì mở, rồi đặt từng cửa sổ vào ô. */
public final class XepCuaSo {
    /** Một ô theo phần của vùng làm việc. Có đúng một trong hai: ungDung (mục cần mở) hoặc cuaSo (đang mở sẵn). */
    public record O(UngDung.Muc ungDung, CuaSoDangMo.CuaSo cuaSo, double x, double y, double w, double h) {
        String ten() {
            return ungDung != null ? ungDung.ten() : cuaSo.ten();
        }
    }

    private static final class ViTri {
        final O o;
        final Rectangle cho;
        long tay;
        long lucDat;

        ViTri(O o, Rectangle cho) {
            this.o = o;
            this.cho = cho;
        }
    }

    private static final long CHO_MO = 15_000;
    /** Nhiều ứng dụng hiện màn chào hoặc tự về chỗ cũ ngay sau khi mở, nên canh thêm một lúc. */
    private static final long CANH = 1500;
    private static final long NHAN_BIET_DPI = -4;
    private final UngDung ungDung;
    private final CuaSoDangMo dangMo;

    public XepCuaSo(UngDung ungDung, CuaSoDangMo dangMo) {
        this.ungDung = ungDung;
        this.dangMo = dangMo;
    }

    /** Trả về tên những ứng dụng không mở hoặc không xếp được. Chờ tối đa khoảng 15 giây. */
    public synchronized List<String> xep(List<O> cacO) {
        long cu = HamCuaSo.SetThreadDpiAwarenessContext(NHAN_BIET_DPI);
        try {
            return xepTheoDiemAnh(cacO);
        } finally {
            if (cu != 0) HamCuaSo.SetThreadDpiAwarenessContext(cu);
        }
    }

    private List<String> xepTheoDiemAnh(List<O> cacO) {
        Rectangle vung = vungLamViec();
        List<ViTri> ds = new ArrayList<>();
        Set<Long> daDung = new HashSet<>();
        for (O o : cacO) {
            ViTri v = new ViTri(o, oDiemAnh(vung, o));
            if (o.cuaSo != null) v.tay = o.cuaSo.tay();
            if (v.tay != 0) daDung.add(v.tay);
            ds.add(v);
        }
        List<CuaSoDangMo.CuaSo> sanCo = dangMo.danhSach();
        for (ViTri v : ds) if (v.tay == 0) nhanCuaSo(v, sanCo, daDung);
        List<ViTri> moi = ds.stream().filter(v -> v.tay == 0).toList();
        for (ViTri v : ds) if (v.tay != 0) dat(v.tay, v.cho);
        List<ViTri> choMo = new ArrayList<>(moi);
        choMo.removeIf(v -> !ungDung.mo(v.o.ungDung));
        choVaDat(choMo, daDung);
        // ô đầu tiên lên sau cùng để nhận bàn phím
        for (int i = ds.size() - 1; i >= 0; i--) if (ds.get(i).tay != 0) DieuKhienCuaSo.hien(ds.get(i).tay);
        List<String> hong = new ArrayList<>();
        for (ViTri v : ds) if (v.tay == 0 || !dungCho(v.tay, v.cho)) hong.add(v.o.ten());
        return hong;
    }

    private void choVaDat(List<ViTri> moi, Set<Long> daDung) {
        long het = System.currentTimeMillis() + CHO_MO;
        while (System.currentTimeMillis() < het && moi.stream().anyMatch(v -> !yen(v))) {
            DieuKhienCuaSo.ngu(120);
            List<CuaSoDangMo.CuaSo> nay = dangMo.danhSach();
            for (ViTri v : moi) {
                if (v.tay != 0 && nay.stream().noneMatch(c -> c.tay() == v.tay)) v.tay = 0;
                boolean vuaThay = v.tay == 0 && nhanCuaSo(v, nay, daDung);
                if (vuaThay) v.lucDat = System.currentTimeMillis();
                if (vuaThay || v.tay != 0 && !yen(v) && !dungCho(v.tay, v.cho)) dat(v.tay, v.cho);
            }
        }
    }

    private static boolean yen(ViTri v) {
        return v.tay != 0 && System.currentTimeMillis() - v.lucDat > CANH;
    }

    private static boolean nhanCuaSo(ViTri v, List<CuaSoDangMo.CuaSo> ds, Set<Long> daDung) {
        for (CuaSoDangMo.CuaSo c : ds)
            if (v.o.ungDung.id().equals(c.ungDung()) && daDung.add(c.tay())) {
                v.tay = c.tay();
                return true;
            }
        return false;
    }

    /** Làm tròn theo mép chứ không theo bề rộng, để hai ô cạnh nhau chung đúng một đường. */
    static Rectangle oDiemAnh(Rectangle v, O o) {
        int trai = (int) Math.round(v.x + o.x * v.width);
        int tren = (int) Math.round(v.y + o.y * v.height);
        int phai = (int) Math.round(v.x + Math.min(1, o.x + o.w) * v.width);
        int duoi = (int) Math.round(v.y + Math.min(1, o.y + o.h) * v.height);
        return new Rectangle(trai, tren, phai - trai, duoi - tren);
    }

    private static Rectangle vungLamViec() {
        WinUser.MONITORINFO i = new WinUser.MONITORINFO();
        User32.INSTANCE.GetMonitorInfo(User32.INSTANCE.MonitorFromPoint(new POINT.ByValue(0, 0), WinUser.MONITOR_DEFAULTTOPRIMARY), i);
        return i.rcWork.toRectangle();
    }

    private static void dat(long h, Rectangle cho) {
        if (HamCuaSo.IsIconic(h) || HamCuaSo.IsZoomed(h)) {
            HamCuaSo.ShowWindowAsync(h, HamCuaSo.KHOI_PHUC);
            // thu nhỏ từ lúc đang phóng to thì khôi phục lần đầu ra lại phóng to
            if (DieuKhienCuaSo.cho(() -> !HamCuaSo.IsIconic(h), 800) && HamCuaSo.IsZoomed(h)) HamCuaSo.ShowWindowAsync(h, HamCuaSo.KHOI_PHUC);
            DieuKhienCuaSo.cho(() -> !HamCuaSo.IsZoomed(h), 800);
        }
        // sang màn hình có tỷ lệ phóng khác thì viền đổi theo, nên đo lại rồi đặt lần nữa
        for (int lan = 0; lan < 3; lan++) {
            int[] n = HamCuaSo.khung(h);
            int[] t = HamCuaSo.khungThat(h);
            if (n == null || t == null) return;
            Rectangle r = buVien(vuaCo(h, cho, t), n, t);
            HamCuaSo.SetWindowPos(h, 0, r.x, r.y, r.width, r.height, Win.GIU_THU_TU | Win.KHONG_KICH_HOAT | HamCuaSo.KHONG_CHO);
            if (DieuKhienCuaSo.cho(() -> dungCho(h, cho), 250)) return;
        }
    }

    /** Khung ngoài cần đặt để phần mắt thấy nằm đúng ô; mỗi mảng là {trái, trên, phải, dưới}. */
    static Rectangle buVien(Rectangle o, int[] ngoai, int[] that) {
        int trai = that[0] - ngoai[0];
        int tren = that[1] - ngoai[1];
        return new Rectangle(o.x - trai, o.y - tren, o.width + trai + ngoai[2] - that[2], o.height + tren + ngoai[3] - that[3]);
    }

    /** Cửa sổ không cho đổi cỡ thì giữ cỡ, đặt giữa ô. */
    private static Rectangle vuaCo(long h, Rectangle o, int[] that) {
        if (doiCoDuoc(h)) return o;
        int w = that[2] - that[0];
        int c = that[3] - that[1];
        return new Rectangle(o.x + Math.max(0, (o.width - w) / 2), o.y + Math.max(0, (o.height - c) / 2), w, c);
    }

    private static boolean doiCoDuoc(long h) {
        return (HamCuaSo.kieu(h, HamCuaSo.KIEU) & HamCuaSo.KEO_GIAN) != 0;
    }

    /** Cho lệch cỡ khi ứng dụng có cỡ nhỏ nhất lớn hơn ô, nhưng góc trên trái phải đúng. */
    private static boolean dungCho(long h, Rectangle cho) {
        int[] t = HamCuaSo.khungThat(h);
        if (t == null || HamCuaSo.IsIconic(h) || HamCuaSo.IsZoomed(h)) return false;
        if (!doiCoDuoc(h)) return cho.contains(t[0], t[1]);
        return Math.abs(t[0] - cho.x) <= 1 && Math.abs(t[1] - cho.y) <= 1 && t[2] - t[0] >= cho.width - 1 && t[3] - t[1] >= cho.height - 1;
    }
}
