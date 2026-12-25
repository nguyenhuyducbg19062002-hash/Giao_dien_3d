package nhipngay.windows;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinUser.LASTINPUTINFO;

/** Người dùng đã rời bàn phím và chuột bao lâu. */
public final class NghiMay {
    private NghiMay() {}

    public static long giay() {
        LASTINPUTINFO l = new LASTINPUTINFO();
        if (!User32.INSTANCE.GetLastInputInfo(l)) return 0;
        return giua(l.dwTime, Kernel32.INSTANCE.GetTickCount()) / 1000;
    }

    /** Bộ đếm 32 bit của Windows quay về 0 sau 49,7 ngày. */
    static long giua(int truoc, int nay) {
        return Integer.toUnsignedLong(nay - truoc);
    }
}
