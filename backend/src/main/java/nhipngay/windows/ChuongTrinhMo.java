package nhipngay.windows;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.Shell32;
import com.sun.jna.platform.win32.ShellAPI.SHELLEXECUTEINFO;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinError;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.ptr.IntByReference;
import java.util.HashSet;
import java.util.Set;

/** Chương trình mở bằng ShellExecuteEx (để Windows tự hỏi quyền quản trị và SmartScreen), theo dõi cả tiến trình con nó sinh ra. */
final class ChuongTrinhMo implements AutoCloseable {
    private static final int GIU_TAY = 0x40;
    private static final int CHO_MO_XONG = 0x100;
    private static final int KHONG_CO_TRINH_MO = 1155;

    /** Người dùng bấm Không ở hộp hỏi của Windows. */
    static final class DaTuChoi extends Exception {}

    private final HANDLE tay;
    private final Set<ProcessHandle> ho = new HashSet<>();
    private final ProcessHandle goc;

    private ChuongTrinhMo(HANDLE tay) {
        this.tay = tay;
        goc = tay == null ? null : ProcessHandle.of(Kernel32.INSTANCE.GetProcessId(tay)).orElse(null);
    }

    static ChuongTrinhMo mo(String tep, String thamSo, String thuMuc) throws DaTuChoi {
        boolean com = Ole32.INSTANCE.CoInitializeEx(null, Ole32.COINIT_APARTMENTTHREADED).intValue() >= 0;
        try {
            SHELLEXECUTEINFO i = new SHELLEXECUTEINFO();
            i.fMask = GIU_TAY | CHO_MO_XONG;
            i.hwnd = cuaSoCuaApp();
            i.lpFile = tep;
            i.lpParameters = thamSo;
            i.lpDirectory = thuMuc;
            i.nShow = WinUser.SW_SHOWNORMAL;
            if (Shell32.INSTANCE.ShellExecuteEx(i)) return new ChuongTrinhMo(i.hProcess);
            int loi = Kernel32.INSTANCE.GetLastError();
            if (loi == WinError.ERROR_CANCELLED) throw new DaTuChoi();
            if (loi == KHONG_CO_TRINH_MO) throw new LoiCaiGo("Máy chưa có chương trình mở loại tệp này.");
            throw new LoiCaiGo("Windows không mở được (mã " + loi + ").");
        } finally {
            if (com) Ole32.INSTANCE.CoUninitialize();
        }
    }

    /** Hộp xin quyền gắn vào cửa sổ đang ở trước thì hiện ngay, không nằm im dưới thanh tác vụ. */
    private static HWND cuaSoCuaApp() {
        HWND h = User32.INSTANCE.GetForegroundWindow();
        if (h == null) return null;
        IntByReference pid = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(h, pid);
        return pid.getValue() == Kernel32.INSTANCE.GetCurrentProcessId() ? h : null;
    }

    /** Windows giao tệp cho chương trình đang chạy sẵn thì không có tiến trình để theo dõi. */
    boolean theoDoiDuoc() {
        return tay != null;
    }

    boolean conChay() {
        if (tay == null) return false;
        if (goc != null) goc.descendants().forEach(ho::add);
        for (ProcessHandle p : Set.copyOf(ho)) p.descendants().forEach(ho::add);
        return Kernel32.INSTANCE.WaitForSingleObject(tay, 0) == WinError.WAIT_TIMEOUT || ho.stream().anyMatch(ProcessHandle::isAlive);
    }

    boolean coTienTrinhCon() {
        return !ho.isEmpty();
    }

    int maThoat() {
        IntByReference ma = new IntByReference();
        return tay != null && Kernel32.INSTANCE.GetExitCodeProcess(tay, ma) ? ma.getValue() : 0;
    }

    @Override
    public void close() {
        if (tay != null) Kernel32.INSTANCE.CloseHandle(tay);
    }
}
