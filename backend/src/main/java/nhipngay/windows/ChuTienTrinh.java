package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;

/** Tệp exe và mã ứng dụng của một tiến trình; đọc được cả tiến trình chạy quyền quản trị. */
final class ChuTienTrinh {
    record Cua(String exe, String aumid) {}

    private static final int DOC_IT = 0x1000;

    static {
        Native.register(ChuTienTrinh.class, "kernel32");
    }

    private ChuTienTrinh() {}

    private static native long OpenProcess(int quyen, boolean keThua, int pid);
    private static native boolean CloseHandle(long h);
    private static native boolean QueryFullProcessImageNameW(long h, int co, char[] ra, IntByReference dai);
    private static native int GetApplicationUserModelId(long h, IntByReference dai, char[] ra);
    static native int GetCurrentThreadId();

    /** Hai trường là null khi không đọc được; aumid chỉ có ở ứng dụng Store. */
    static Cua cua(int pid) {
        long h = OpenProcess(DOC_IT, false, pid);
        if (h == 0) return new Cua(null, null);
        try {
            char[] c = new char[32768];
            IntByReference n = new IntByReference(c.length);
            String exe = QueryFullProcessImageNameW(h, 0, c, n) ? new String(c, 0, n.getValue()) : null;
            n.setValue(c.length);
            String aumid = GetApplicationUserModelId(h, n, c) == 0 ? new String(c, 0, n.getValue() - 1) : null;
            return new Cua(exe, aumid);
        } finally {
            CloseHandle(h);
        }
    }
}
