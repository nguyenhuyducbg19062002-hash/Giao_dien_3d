package nhipngay.windows;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import java.nio.file.Path;

/** Chạy cùng Windows cho tài khoản này. Người dùng thấy và tắt được trong Task Manager, mục Startup. */
public final class TuChay {
    private static final String REG = "Software\\Microsoft\\Windows\\CurrentVersion\\Run";
    private static final String TEN = "NhipNgay";

    private TuChay() {}

    /** Tệp exe đang chạy, hoặc null khi chạy bằng java lúc phát triển. */
    public static Path tepExe() {
        String s = System.getProperty("jpackage.app-path");
        return s == null ? null : Path.of(s);
    }

    public static boolean dangBat() {
        return Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, REG, TEN);
    }

    public static void dat(boolean bat) {
        if (bat && tepExe() != null) Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, REG, TEN, "\"" + tepExe() + "\" --tu-chay");
        else if (!bat && dangBat()) Advapi32Util.registryDeleteValue(WinReg.HKEY_CURRENT_USER, REG, TEN);
    }
}
