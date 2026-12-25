package nhipngay.windows;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Shell32;
import com.sun.jna.platform.win32.ShellAPI.SHELLEXECUTEINFO;
import com.sun.jna.platform.win32.WinDef.HWND;

/** Mở thứ gì đó như bấm đúp trong Explorer: hộp xin quyền quản trị hiện đúng, cửa sổ mới được lên trước. */
final class MoBangVo {
    static final int NGUOI_DUNG_TU_CHOI = 1223;
    private static final int KHONG_HIEN_LOI = 0x400;
    private static final int CHO_XONG = 0x100;

    private MoBangVo() {}

    /** 0 khi mở được, không thì mã lỗi của Windows. thamSo có thể null. */
    static int mo(String tep, String thamSo) {
        return ComVo.chay(() -> {
            SHELLEXECUTEINFO i = new SHELLEXECUTEINFO();
            i.fMask = KHONG_HIEN_LOI | CHO_XONG;
            i.lpFile = tep;
            i.lpParameters = thamSo;
            i.lpDirectory = System.getProperty("user.home");
            i.nShow = 1;
            // không gắn với cửa sổ đang dùng thì hộp xin quyền chỉ nhấp nháy ở thanh tác vụ, mà thanh đó đang ẩn
            long truoc = HamCuaSo.GetForegroundWindow();
            if (truoc != 0 && HamCuaSo.pid(truoc) == ProcessHandle.current().pid()) i.hwnd = new HWND(new Pointer(truoc));
            HamCuaSo.AllowSetForegroundWindow(-1);
            return Shell32.INSTANCE.ShellExecuteEx(i) ? 0 : Math.max(1, Kernel32.INSTANCE.GetLastError());
        });
    }
}
