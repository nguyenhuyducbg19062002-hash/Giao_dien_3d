package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.platform.win32.WinDef.HDC;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/** Hàm Windows của phần Hệ thống mà jna-platform chưa có. */
final class WinHeThong {
    private WinHeThong() {}

    interface User32 extends StdCallLibrary {
        User32 GOI = Native.load("user32", User32.class, W32APIOptions.UNICODE_OPTIONS);

        boolean EnumDisplayDevices(String thietBi, int so, ManHinhWin ra, int co);

        boolean SendNotifyMessage(HWND h, int tin, Pointer w, Pointer l);
    }

    interface Gdi32 extends StdCallLibrary {
        Gdi32 GOI = Native.load("gdi32", Gdi32.class, W32APIOptions.UNICODE_OPTIONS);

        HDC CreateDC(String loai, String thietBi, String cong, Pointer cheDo);

        boolean DeleteDC(HDC h);

        boolean GetDeviceGammaRamp(HDC h, short[] bang);

        boolean SetDeviceGammaRamp(HDC h, short[] bang);
    }

    interface Kernel32 extends StdCallLibrary {
        Kernel32 GOI = Native.load("kernel32", Kernel32.class, W32APIOptions.UNICODE_OPTIONS);

        boolean GetSystemPowerStatus(Pin ra);

        boolean K32GetProcessMemoryInfo(HANDLE h, Pointer ra, int co);

        int GetLocaleInfo(int vung, int loai, char[] ra, int co);
    }

    interface Powrprof extends StdCallLibrary {
        Powrprof GOI = Native.load("powrprof", Powrprof.class);

        byte GetPwrCapabilities(Pointer ra);

        byte SetSuspendState(byte nguDong, byte batBuoc, byte khongHenThuc);
    }

    interface Iphlpapi extends StdCallLibrary {
        Iphlpapi GOI = Native.load("iphlpapi", Iphlpapi.class);

        int GetIfTable2(PointerByReference bang);

        void FreeMibTable(Pointer bang);
    }

    interface Dwmapi extends StdCallLibrary {
        Dwmapi GOI = Native.load("dwmapi", Dwmapi.class);

        int DwmGetWindowAttribute(HWND h, int thuocTinh, IntByReference ra, int co);
    }

    @Structure.FieldOrder({"cb", "ten", "moTa", "co", "ma", "khoa"})
    public static class ManHinhWin extends Structure {
        public int cb;
        public char[] ten = new char[32];
        public char[] moTa = new char[128];
        public int co;
        public char[] ma = new char[128];
        public char[] khoa = new char[128];

        public ManHinhWin() {
            cb = size();
        }
    }

    @Structure.FieldOrder({"dienLuoi", "co", "phanTram", "tietKiem", "conLai", "conLaiKhiDay"})
    public static class Pin extends Structure {
        public byte dienLuoi;
        public byte co;
        public byte phanTram;
        public byte tietKiem;
        public int conLai;
        public int conLaiKhiDay;
    }
}
