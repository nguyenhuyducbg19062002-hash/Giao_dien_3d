package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.RECT;
import java.awt.Rectangle;
import java.util.Set;
import java.util.function.Predicate;

/** Thông tin về cửa sổ của ứng dụng khác. */
public final class CuaSoKhac {
    private static final Set<String> NEN_GOC = Set.of("Progman", "WorkerW", "Shell_TrayWnd", "");

    private CuaSoKhac() {}

    /** Cửa sổ đang dùng có phủ gần kín màn hình (tọa độ điểm ảnh thật) hay không. */
    public static Predicate<Rectangle> phuKin() {
        HWND h = User32.INSTANCE.GetForegroundWindow();
        if (h == null || NEN_GOC.contains(lop(h)) || cuaApp(h)) return m -> false;
        RECT r = new RECT();
        User32.INSTANCE.GetWindowRect(h, r);
        Rectangle c = new Rectangle(r.left, r.top, r.right - r.left, r.bottom - r.top);
        return m -> {
            Rectangle g = c.intersection(m);
            return !g.isEmpty() && (long) g.width * g.height >= 0.86 * m.width * m.height;
        };
    }

    /**
     * Luật của Alt + Tab, cộng thêm cửa sổ trang của app và hộp thoại đứng một mình (trình cài đặt hay dùng):
     * thanh tác vụ đang ẩn nên không có trong danh sách là người dùng không còn cách tìm ra. Bỏ lớp nền, thanh và bảng của app.
     */
    static boolean trongAltTab(long h, long pidApp) {
        if (!HamCuaSo.IsWindowVisible(h) || !duocHien(h)) return false;
        boolean epHien = (HamCuaSo.kieu(h, HamCuaSo.KIEU_THEM) & HamCuaSo.HIEN_TREN_THANH) != 0;
        if (!epHien && dauNhom(h) != h) return false;
        if (HamCuaSo.biChe(h)) return false;
        return HamCuaSo.pid(h) != pidApp || coTieuDe(h);
    }

    private static boolean duocHien(long h) {
        int them = HamCuaSo.kieu(h, HamCuaSo.KIEU_THEM);
        if ((them & HamCuaSo.HIEN_TREN_THANH) != 0) return true;
        if ((them & HamCuaSo.KHONG_KICH_HOAT) != 0) return false;
        return (them & HamCuaSo.CUA_SO_PHU) == 0 || (them & HamCuaSo.VIEN_HOP_THOAI) != 0 && coTieuDe(h);
    }

    private static boolean coTieuDe(long h) {
        return (HamCuaSo.kieu(h, HamCuaSo.KIEU) & HamCuaSo.CO_TIEU_DE) == HamCuaSo.CO_TIEU_DE;
    }

    /** Cửa sổ đại diện của nhóm chủ - hộp thoại: cửa sổ con đang hiện được dùng gần nhất, không kể bảng công cụ. */
    private static long dauNhom(long h) {
        long g = HamCuaSo.GetAncestor(h, HamCuaSo.GOC_CHU);
        for (long truoc = 0; g != truoc; ) {
            truoc = g;
            long con = HamCuaSo.GetLastActivePopup(g);
            if (HamCuaSo.IsWindowVisible(con)) return duocHien(con) || !HamCuaSo.IsWindowVisible(g) ? con : g;
            g = con;
        }
        return h;
    }

    static String lop(HWND h) {
        char[] ten = new char[128];
        User32.INSTANCE.GetClassName(h, ten, ten.length);
        return Native.toString(ten);
    }

    static boolean cuaApp(HWND h) {
        com.sun.jna.ptr.IntByReference p = new com.sun.jna.ptr.IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(h, p);
        return p.getValue() == ProcessHandle.current().pid();
    }
}
