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
