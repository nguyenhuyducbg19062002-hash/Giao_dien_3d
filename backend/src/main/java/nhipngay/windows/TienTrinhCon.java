package nhipngay.windows;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Các tiến trình do một phiên dòng lệnh mở ra. */
public final class TienTrinhCon {
    private TienTrinhCon() {}

    /**
     * Con cháu chạy trong dòng lệnh. Bỏ qua ứng dụng có cửa sổ (Notepad, VS Code... mở từ terminal) vì
     * tắt chúng có thể mất việc chưa lưu, và bỏ qua conhost vì tắt nó là tắt luôn cả phiên.
     */
    public static List<ProcessHandle> trongDongLenh(ProcessHandle goc) {
        List<ProcessHandle> ra = new ArrayList<>();
        them(goc, coCuaSo(), ra);
        return ra;
    }

    private static void them(ProcessHandle cha, Set<Long> coCuaSo, List<ProcessHandle> ra) {
        cha.children().forEach(c -> {
            if (coCuaSo.contains(c.pid()) || laTep(c.pid(), "conhost.exe")) return;
            ra.add(c);
            them(c, coCuaSo, ra);
        });
    }

    /** Nhanh hơn ProcessHandle.info() nhiều lần vì không tra tên tài khoản, gọi mỗi giây được. */
    static boolean laTep(long pid, String tenTep) {
        HANDLE h = Kernel32.INSTANCE.OpenProcess(WinNT.PROCESS_QUERY_LIMITED_INFORMATION, false, (int) pid);
        if (h == null) return false;
        try {
            char[] c = new char[1024];
            IntByReference dai = new IntByReference(c.length);
            return Kernel32.INSTANCE.QueryFullProcessImageName(h, 0, c, dai)
                    && new String(c, 0, dai.getValue()).toLowerCase(Locale.ROOT).endsWith("\\" + tenTep.toLowerCase(Locale.ROOT));
        } finally {
            Kernel32.INSTANCE.CloseHandle(h);
        }
    }

    private static Set<Long> coCuaSo() {
        Set<Long> ra = new HashSet<>();
        IntByReference p = new IntByReference();
        User32.INSTANCE.EnumWindows((h, d) -> {
            if (User32.INSTANCE.IsWindowVisible(h)) {
                User32.INSTANCE.GetWindowThreadProcessId(h, p);
                ra.add(Integer.toUnsignedLong(p.getValue()));
            }
            return true;
        }, null);
        return ra;
    }
}
