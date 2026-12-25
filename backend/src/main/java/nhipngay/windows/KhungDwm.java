package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

/** Tô màu thanh tiêu đề thật của Windows theo giao diện. Windows 10 bỏ qua các thuộc tính này. */
public final class KhungDwm {
    private static final int NEN_TOI = 20;
    private static final int MAU_TIEU_DE = 35;

    private interface Dwm extends StdCallLibrary {
        Dwm GOI = Native.load("dwmapi", Dwm.class);

        int DwmSetWindowAttribute(HWND h, int thuocTinh, IntByReference giaTri, int dai);
    }

    private KhungDwm() {}

    public static void toMau(HWND h, int rgb, boolean toi) {
        int bgr = (rgb & 0xff) << 16 | rgb & 0xff00 | rgb >> 16 & 0xff;
        Dwm.GOI.DwmSetWindowAttribute(h, NEN_TOI, new IntByReference(toi ? 1 : 0), 4);
        Dwm.GOI.DwmSetWindowAttribute(h, MAU_TIEU_DE, new IntByReference(bgr), 4);
    }
}
