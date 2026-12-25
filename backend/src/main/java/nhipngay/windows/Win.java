package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.RECT;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/** Các hàm Windows mà jna-platform chưa có. */
public final class Win {
    private Win() {}

    public interface Shell32 extends StdCallLibrary {
        Shell32 GOI = Native.load("shell32", Shell32.class, W32APIOptions.DEFAULT_OPTIONS);

        long SHAppBarMessage(int lenh, AppBar d);
    }

    public interface User32 extends StdCallLibrary {
        User32 GOI = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);

        boolean SystemParametersInfo(int viec, int so, String chu, int co);

        boolean SetWindowPos(HWND h, HWND sau, int x, int y, int rong, int cao, int co);

        Pointer SetWindowLongPtr(HWND h, int viTri, Pointer giaTri);
    }

    @Structure.FieldOrder({"cbSize", "hWnd", "uCallbackMessage", "uEdge", "rc", "lParam"})
    public static class AppBar extends Structure {
        public int cbSize;
        public HWND hWnd;
        public int uCallbackMessage;
        public int uEdge;
        public RECT rc = new RECT();
        public Pointer lParam;

        public AppBar(HWND h) {
            hWnd = h;
            cbSize = size();
        }
    }

    public static final HWND DUOI_CUNG = new HWND(Pointer.createConstant(1));
    public static final HWND TREN_CUNG = new HWND(Pointer.createConstant(-1));
    public static final int GIU_CO = 0x1;
    public static final int GIU_CHO = 0x2;
    public static final int GIU_THU_TU = 0x4;
    public static final int KHONG_KICH_HOAT = 0x10;
    public static final int HIEN = 0x40;
}
