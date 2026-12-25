package nhipngay.windows;

import com.sun.jna.Memory;
import java.util.function.BooleanSupplier;

/** Đưa ra trước, thu nhỏ, đóng cửa sổ của ứng dụng khác. Người gọi chỉ đưa vào cửa sổ lấy từ CuaSoDangMo. */
public final class DieuKhienCuaSo {
    private static final int DONG = 0x10;
    private static final int CO_INPUT = 40;

    private DieuKhienCuaSo() {}

    /** true khi cửa sổ thật sự đã ở trước. */
    public static boolean hien(CuaSoDangMo.CuaSo c) {
        return hien(c.tay());
    }

    static boolean hien(long h) {
        if (HamCuaSo.IsIconic(h)) {
            HamCuaSo.ShowWindowAsync(h, HamCuaSo.KHOI_PHUC);
            cho(() -> !HamCuaSo.IsIconic(h), 600);
        }
        long dich = HamCuaSo.GetLastActivePopup(h);
        if (dich == 0 || !HamCuaSo.IsWindowVisible(dich)) dich = h;
        long d = dich;
        // cửa sổ quyền quản trị không nghe lệnh khôi phục ở trên, phải nhờ SwitchToThisWindow ở dưới
        BooleanSupplier xong = () -> oTruoc(h, d) && !HamCuaSo.IsIconic(h);
        // Windows chỉ cho tiến trình vừa nhận thao tác chuột phím đổi cửa sổ trước; một thao tác chuột rỗng là đủ và không tác dụng phụ
        Memory chuot = new Memory(CO_INPUT);
        chuot.clear();
        HamCuaSo.SendInput(1, chuot, CO_INPUT);
        HamCuaSo.SetForegroundWindow(d);
        if (cho(xong, 200)) return true;
        nhoLuongDangDung(d);
        if (cho(xong, 200)) return true;
        HamCuaSo.SwitchToThisWindow(d, true);
        return cho(xong, 300);
    }

    private static boolean oTruoc(long h, long hopThoai) {
        long t = HamCuaSo.GetForegroundWindow();
        return t == h || t == hopThoai || t != 0 && HamCuaSo.GetAncestor(t, HamCuaSo.GOC_CHU) == h;
    }

    /** Ghép tạm với luồng đang giữ bàn phím để mượn quyền đổi cửa sổ trước. */
    private static void nhoLuongDangDung(long h) {
        long truoc = HamCuaSo.GetForegroundWindow();
        int kia = truoc == 0 ? 0 : HamCuaSo.luong(truoc);
        int nay = ChuTienTrinh.GetCurrentThreadId();
        boolean ghep = kia != 0 && kia != nay && HamCuaSo.AttachThreadInput(nay, kia, true);
        try {
            HamCuaSo.BringWindowToTop(h);
            HamCuaSo.SetForegroundWindow(h);
        } finally {
            if (ghep) HamCuaSo.AttachThreadInput(nay, kia, false);
        }
    }

    /** false khi Windows không cho, thường là ứng dụng chạy quyền quản trị. */
    public static boolean thu(CuaSoDangMo.CuaSo c) {
        HamCuaSo.ShowWindowAsync(c.tay(), HamCuaSo.THU_NHO);
        return cho(() -> HamCuaSo.IsIconic(c.tay()), 800);
    }

    /** Như bấm nút X: ứng dụng vẫn được hỏi lưu. false khi Windows không cho gửi. */
    public static boolean dong(CuaSoDangMo.CuaSo c) {
        return HamCuaSo.PostMessageW(c.tay(), DONG, 0, 0);
    }

    static boolean cho(BooleanSupplier xong, long toiDa) {
        long het = System.nanoTime() + toiDa * 1_000_000;
        while (!xong.getAsBoolean()) {
            if (System.nanoTime() > het) return false;
            ngu(15);
        }
        return true;
    }

    static void ngu(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Bị dừng giữa chừng", e);
        }
    }
}
