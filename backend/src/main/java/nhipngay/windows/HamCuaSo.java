package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

/**
 * Hàm user32, dwmapi về cửa sổ. Nối thẳng (Native.register) và dùng long làm tay cầm
 * vì danh sách cửa sổ được soát vài lần mỗi giây.
 */
final class HamCuaSo {
    static final int KIEU = -16;
    static final int KIEU_THEM = -20;
    static final int CO_TIEU_DE = 0xC00000;
    static final int KEO_GIAN = 0x40000;
    static final int VIEN_HOP_THOAI = 0x1;
    static final int CUA_SO_PHU = 0x80;
    static final int HIEN_TREN_THANH = 0x40000;
    static final int KHONG_KICH_HOAT = 0x8000000;
    static final int GOC_CHU = 3;
    static final int KHOI_PHUC = 9;
    static final int THU_NHO = 6;
    static final int KHONG_CHO = 0x4000;
    private static final int KHUNG_THAT = 9;
    private static final int BI_CHE = 14;

    interface Duyet extends StdCallLibrary.StdCallCallback {
        boolean goi(long tay, long them);
    }

    private interface Dwm extends StdCallLibrary {
        Dwm GOI = Native.load("dwmapi", Dwm.class);

        int DwmGetWindowAttribute(long h, int thuocTinh, Pointer ra, int dai);
    }

    static {
        Native.register(HamCuaSo.class, "user32");
    }

    private HamCuaSo() {}

    static native boolean EnumWindows(Duyet d, long them);
    static native boolean IsWindow(long h);
    static native boolean IsWindowVisible(long h);
    static native boolean IsIconic(long h);
    static native boolean IsZoomed(long h);
    static native long GetAncestor(long h, int kieu);
    static native long GetLastActivePopup(long h);
    static native long GetForegroundWindow();
    static native boolean SetForegroundWindow(long h);
    static native boolean AllowSetForegroundWindow(int pid);
    static native boolean BringWindowToTop(long h);
    static native void SwitchToThisWindow(long h, boolean altTab);
    static native boolean ShowWindowAsync(long h, int lenh);
    static native boolean PostMessageW(long h, int tin, long w, long l);
    static native boolean SetWindowPos(long h, long sau, int x, int y, int rong, int cao, int co);
    static native int SendInput(int so, Pointer vao, int co);
    static native boolean AttachThreadInput(int tu, int den, boolean noi);
    static native boolean RegisterShellHookWindow(long h);
    static native long SetThreadDpiAwarenessContext(long kieu);
    private static native int GetWindowLongW(long h, int viTri);
    private static native int GetWindowThreadProcessId(long h, IntByReference pid);
    private static native int GetWindowTextW(long h, char[] ra, int dai);
    private static native int GetClassNameW(long h, char[] ra, int dai);
    private static native long FindWindowExW(long cha, long sau, char[] lop, Pointer ten);
    private static native boolean GetWindowRect(long h, Pointer r);

    static int kieu(long h, int viTri) {
        return GetWindowLongW(h, viTri);
    }

    static int pid(long h) {
        IntByReference p = new IntByReference();
        GetWindowThreadProcessId(h, p);
        return p.getValue();
    }

    static int luong(long h) {
        return GetWindowThreadProcessId(h, new IntByReference());
    }

    static String ten(long h) {
        char[] c = new char[512];
        return new String(c, 0, GetWindowTextW(h, c, c.length));
    }

    static String lop(long h) {
        char[] c = new char[256];
        return new String(c, 0, GetClassNameW(h, c, c.length));
    }

    static long con(long cha, String lop) {
        return FindWindowExW(cha, 0, Native.toCharArray(lop), null);
    }

    /** Windows giấu cửa sổ mà không bỏ cờ hiện: ứng dụng Store đang ngủ, cửa sổ ở màn hình ảo khác. */
    static boolean biChe(long h) {
        Memory m = new Memory(4);
        return Dwm.GOI.DwmGetWindowAttribute(h, BI_CHE, m, 4) == 0 && m.getInt(0) != 0;
    }

    /** {trái, trên, phải, dưới} gồm cả viền trong suốt. */
    static int[] khung(long h) {
        Memory m = new Memory(16);
        return GetWindowRect(h, m) ? m.getIntArray(0, 4) : null;
    }

    /** Như khung() nhưng chỉ phần mắt thấy. */
    static int[] khungThat(long h) {
        Memory m = new Memory(16);
        return Dwm.GOI.DwmGetWindowAttribute(h, KHUNG_THAT, m, 16) == 0 ? m.getIntArray(0, 4) : khung(h);
    }
}
