package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LPARAM;
import com.sun.jna.platform.win32.WinDef.WPARAM;
import com.sun.jna.platform.win32.WinReg;
import com.sun.jna.ptr.IntByReference;

/**
 * Ứng dụng Spotify trên máy. Tài khoản miễn phí không dùng được API của Spotify nên đọc tên bài ở tiêu đề
 * cửa sổ ("Nghệ sĩ - Bài" khi đang phát) và gửi lệnh thẳng vào cửa sổ đó, không đụng trình phát khác.
 */
public final class PhuongTien {
    public record TrangThai(boolean dangMo, boolean dangPhat, String baiHat, String ngheSi) {
        static final TrangThai DONG = new TrangThai(false, false, null, null);
    }

    public enum Viec {
        SAU(11), TRUOC(12), PHAT(14);

        private final int ma;

        Viec(int ma) { this.ma = ma; }
    }

    private static final int WM_APPCOMMAND = 0x0319;
    private final String tenTienTrinh;
    private final String lopCuaSo;
    private HWND cuaSo;
    private int tienTrinh;
    private TrangThai truoc = TrangThai.DONG;

    public PhuongTien() {
        this("Spotify.exe", "Chrome_WidgetWin_1");
    }

    PhuongTien(String tenTienTrinh, String lopCuaSo) {
        this.tenTienTrinh = tenTienTrinh;
        this.lopCuaSo = lopCuaSo;
    }

    public synchronized TrangThai doc() {
        truoc = timCuaSo() ? tuTieuDe(tieuDe(cuaSo), truoc) : TrangThai.DONG;
        return truoc;
    }

    /** false: Spotify chưa mở. */
    public synchronized boolean lam(Viec v) {
        if (!timCuaSo()) return false;
        User32.INSTANCE.PostMessage(cuaSo, WM_APPCOMMAND, new WPARAM(Pointer.nativeValue(cuaSo.getPointer())), new LPARAM((long) v.ma << 16));
        return true;
    }

    public static boolean daCai() {
        return Advapi32Util.registryKeyExists(WinReg.HKEY_CLASSES_ROOT, "spotify");
    }

    /** Lúc dừng, tiêu đề chỉ còn "Spotify Free": giữ tên bài vừa nghe. */
    static TrangThai tuTieuDe(String tieuDe, TrangThai truoc) {
        String t = tieuDe.trim();
        if (t.equalsIgnoreCase("Advertisement") || t.equalsIgnoreCase("Quảng cáo")) return new TrangThai(true, true, "Quảng cáo", null);
        int i = t.indexOf(" - ");
        if (i > 0) return new TrangThai(true, true, t.substring(i + 3).trim(), t.substring(0, i).trim());
        boolean quangCao = truoc.ngheSi() == null;
        return new TrangThai(true, false, quangCao ? null : truoc.baiHat(), truoc.ngheSi());
    }

    private boolean timCuaSo() {
        if (cuaSo != null && User32.INSTANCE.IsWindow(cuaSo) && maTienTrinh(cuaSo) == tienTrinh && !tieuDe(cuaSo).isEmpty()) return true;
        cuaSo = null;
        // Spotify thu xuống khay thì cửa sổ ẩn đi nhưng vẫn nhận lệnh; có cửa sổ đang hiện thì ưu tiên nó
        for (HWND h = ke(null); h != null; h = ke(h)) {
            boolean hien = User32.INSTANCE.IsWindowVisible(h);
            if ((cuaSo != null && !hien) || tieuDe(h).isEmpty() || !TienTrinhCon.laTep(Integer.toUnsignedLong(maTienTrinh(h)), tenTienTrinh)) continue;
            cuaSo = h;
            tienTrinh = maTienTrinh(h);
            if (hien) break;
        }
        return cuaSo != null;
    }

    /** Để Windows lọc theo lớp cửa sổ: việc này chạy mỗi giây, duyệt mọi cửa sổ thì tốn. */
    private HWND ke(HWND sau) {
        return User32.INSTANCE.FindWindowEx(null, sau, lopCuaSo, null);
    }

    private static int maTienTrinh(HWND h) {
        IntByReference p = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(h, p);
        return p.getValue();
    }

    private static String tieuDe(HWND h) {
        char[] c = new char[512];
        User32.INSTANCE.GetWindowText(h, c, c.length);
        return Native.toString(c);
    }
}
