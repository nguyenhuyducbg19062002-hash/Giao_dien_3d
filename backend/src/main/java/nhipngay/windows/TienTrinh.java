package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Tlhelp32;
import com.sun.jna.platform.win32.WinBase.FILETIME;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Một tiến trình của phiên đăng nhập này. batDau dùng để không nhận nhầm cha khi Windows dùng lại số pid. */
record TienTrinh(int pid, int cha, String duong, long batDau, long byteDung) {
    private static final int XEM_IT = 0x1000;
    private static final int CO_BO_NHO = 96;
    private static final int VI_TRI_RIENG = 80;
    private static final int VI_TRI_DANG_DUNG = 16;
    /** Nơi Windows mở hộ ứng dụng: cha của chúng không phải là cùng một ứng dụng. */
    private static final Set<String> MO_HO = Set.of("explorer.exe", "svchost.exe", "services.exe", "sihost.exe", "userinit.exe", "winlogon.exe",
            "taskhostw.exe", "wininit.exe", "runtimebroker.exe", "shellhost.exe", "startmenuexperiencehost.exe");

    String tenTep() {
        return duong.substring(duong.lastIndexOf('\\') + 1).toLowerCase(Locale.ROOT);
    }

    /** Tiến trình không xem được đường dẫn là của Windows hoặc tài khoản khác nên bỏ qua. */
    static Map<Integer, TienTrinh> chup() {
        Map<Integer, TienTrinh> ra = new HashMap<>();
        Kernel32 k = Kernel32.INSTANCE;
        int phien = phien((int) ProcessHandle.current().pid());
        HANDLE anh = k.CreateToolhelp32Snapshot(Tlhelp32.TH32CS_SNAPPROCESS, new DWORD(0));
        try {
            Tlhelp32.PROCESSENTRY32 p = new Tlhelp32.PROCESSENTRY32();
            for (boolean co = k.Process32First(anh, p); co; co = k.Process32Next(anh, p)) {
                int pid = p.th32ProcessID.intValue();
                if (pid == 0 || phien(pid) != phien) continue;
                TienTrinh t = doc(pid, p.th32ParentProcessID.intValue());
                if (t != null) ra.put(pid, t);
            }
        } finally {
            k.CloseHandle(anh);
        }
        return ra;
    }

    private static int phien(int pid) {
        IntByReference s = new IntByReference(-1);
        return Kernel32.INSTANCE.ProcessIdToSessionId(pid, s) ? s.getValue() : -1;
    }

    private static TienTrinh doc(int pid, int cha) {
        HANDLE h = Kernel32.INSTANCE.OpenProcess(XEM_IT, false, pid);
        if (h == null) return null;
        try {
            char[] ten = new char[1024];
            if (!Kernel32.INSTANCE.QueryFullProcessImageName(h, 0, ten, new IntByReference(ten.length))) return null;
            FILETIME bat = new FILETIME();
            FILETIME bo = new FILETIME();
            Kernel32.INSTANCE.GetProcessTimes(h, bat, bo, bo, bo);
            return new TienTrinh(pid, cha, Native.toString(ten), bat.toTime(), boNho(h));
        } finally {
            Kernel32.INSTANCE.CloseHandle(h);
        }
    }

    /** Phần bộ nhớ riêng như Task Manager; Windows cũ không có thì lấy phần đang dùng. */
    private static long boNho(HANDLE h) {
        try (Memory m = new Memory(CO_BO_NHO)) {
            m.clear();
            if (WinHeThong.Kernel32.GOI.K32GetProcessMemoryInfo(h, m, CO_BO_NHO)) return m.getLong(VI_TRI_RIENG);
            return WinHeThong.Kernel32.GOI.K32GetProcessMemoryInfo(h, m, VI_TRI_RIENG) ? m.getLong(VI_TRI_DANG_DUNG) : 0;
        }
    }

    /** Leo lên tới tiến trình đầu tiên của ứng dụng. */
    static TienTrinh goc(TienTrinh t, Map<Integer, TienTrinh> may) {
        TienTrinh c = cha(t, may);
        return c == null || MO_HO.contains(c.tenTep()) ? t : goc(c, may);
    }

    static boolean laConChau(TienTrinh t, long pid, Map<Integer, TienTrinh> may) {
        for (TienTrinh x = t; x != null; x = cha(x, may)) if (x.pid == pid) return true;
        return false;
    }

    private static TienTrinh cha(TienTrinh t, Map<Integer, TienTrinh> may) {
        TienTrinh c = may.get(t.cha);
        return c != null && c.pid != t.pid && c.batDau <= t.batDau ? c : null;
    }
}
