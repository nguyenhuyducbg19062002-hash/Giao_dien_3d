package nhipngay.windows;

import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LPARAM;
import com.sun.jna.platform.win32.WinDef.WPARAM;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.ptr.IntByReference;
import java.util.HashSet;
import java.util.Set;

/** Tiến trình nào đang có cửa sổ mà người dùng thấy (kể cả đang thu nhỏ hoặc ở màn hình ảo khác). */
final class CuaSoHien {
    private static final int BI_GIAU = 14;
    private static final int UNG_DUNG_TU_GIAU = 1;
    private static final String KHUNG_STORE = "ApplicationFrameWindow";
    private static final String LOI_STORE = "Windows.UI.Core.CoreWindow";
    private static final Set<String> NEN = Set.of("Progman", "WorkerW", "Shell_TrayWnd", "Shell_SecondaryTrayWnd");

    private CuaSoHien() {}

    static Set<Integer> pid() {
        Set<Integer> ra = new HashSet<>();
        User32.INSTANCE.EnumWindows((h, d) -> {
            if (!User32.INSTANCE.IsWindowVisible(h)) return true;
            String lop = CuaSoKhac.lop(h);
            if (lop.equals(KHUNG_STORE)) themLoiStore(h, ra);
            else if (laCuaSo(h, lop)) ra.add(pid(h));
            return true;
        }, null);
        return ra;
    }

    /** Khung của ứng dụng Store do Windows vẽ, ứng dụng thật là cửa sổ con. */
    private static void themLoiStore(HWND khung, Set<Integer> ra) {
        User32.INSTANCE.EnumChildWindows(khung, (c, d) -> {
            if (CuaSoKhac.lop(c).equals(LOI_STORE)) ra.add(pid(c));
            return true;
        }, null);
    }

    private static boolean laCuaSo(HWND h, String lop) {
        if (NEN.contains(lop) || lop.equals(LOI_STORE) || User32.INSTANCE.GetWindowTextLength(h) == 0) return false;
        int kieu = User32.INSTANCE.GetWindowLong(h, WinUser.GWL_EXSTYLE);
        if ((kieu & 0x80) != 0 && (kieu & 0x40000) == 0) return false;
        // Windows giấu (2) là đang ở màn hình ảo khác, vẫn là đang mở
        IntByReference giau = new IntByReference();
        WinHeThong.Dwmapi.GOI.DwmGetWindowAttribute(h, BI_GIAU, giau, 4);
        return (giau.getValue() & UNG_DUNG_TU_GIAU) == 0;
    }

    static void bamDong(Set<Integer> pid) {
        User32.INSTANCE.EnumWindows((h, d) -> {
            if (pid.contains(pid(h))) User32.INSTANCE.PostMessage(h, WinUser.WM_CLOSE, new WPARAM(0), new LPARAM(0));
            return true;
        }, null);
    }

    private static int pid(HWND h) {
        IntByReference p = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(h, p);
        return p.getValue();
    }
}
