package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.Dxva2;
import com.sun.jna.platform.win32.PhysicalMonitorEnumerationAPI.PHYSICAL_MONITOR;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.DWORDByReference;
import com.sun.jna.platform.win32.WinDef.LPARAM;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.platform.win32.WinReg;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.platform.win32.WinUser.HMONITOR;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/** Độ sáng màn hình cắm ngoài, qua cáp hình (DDC/CI). Mỗi lệnh mất vài chục mili giây và không gọi chồng nhau được. */
final class DoSangManRoi {
    record Doc(String ma, String ten, int muc) {}

    private record Khoang(int thap, int nay, int cao) {}

    private static final int LAY_MA_THIET_BI = 1;

    private DoSangManRoi() {}

    static synchronized List<Doc> doc(Set<String> boQua) {
        List<Doc> ra = new ArrayList<>();
        duyet((ma, tay) -> {
            Khoang k = boQua.contains(ma) ? null : khoang(tay);
            if (k != null) ra.add(new Doc(ma, ten(ma), phanTram(k.thap, k.nay, k.cao)));
        });
        return ra;
    }

    static synchronized void dat(String ma, int muc) {
        boolean[] thay = {false};
        boolean[] duoc = {false};
        duyet((m, tay) -> {
            if (!m.equals(ma) || thay[0]) return;
            thay[0] = true;
            // đường DDC hay nhiễu: hỏng một lần là thường, thử lại
            for (int i = 0; i < 3 && !duoc[0]; i++) {
                Khoang k = khoang(tay);
                duoc[0] = k != null && Dxva2.INSTANCE.SetMonitorBrightness(tay, giaTri(k.thap, k.cao, muc)).booleanValue();
            }
        });
        if (!thay[0]) throw new LoiWindows("Không còn thấy màn hình này, có thể vừa rút dây");
        if (!duoc[0]) throw new LoiWindows("Màn hình rời không nhận lệnh chỉnh độ sáng");
    }

    static int phanTram(int thap, int nay, int cao) {
        return Math.max(0, Math.min(100, Math.round((nay - thap) * 100f / (cao - thap))));
    }

    static int giaTri(int thap, int cao, int phanTram) {
        return thap + Math.round((cao - thap) * phanTram / 100f);
    }

    private static Khoang khoang(HANDLE tay) {
        DWORDByReference a = new DWORDByReference();
        DWORDByReference b = new DWORDByReference();
        DWORDByReference c = new DWORDByReference();
        if (!Dxva2.INSTANCE.GetMonitorBrightness(tay, a, b, c).booleanValue()) return null;
        Khoang k = new Khoang(a.getValue().intValue(), b.getValue().intValue(), c.getValue().intValue());
        return k.cao > k.thap ? k : null;
    }

    private static void duyet(BiConsumer<String, HANDLE> viec) {
        List<HMONITOR> man = new ArrayList<>();
        User32.INSTANCE.EnumDisplayMonitors(null, null, (m, dc, r, d) -> {
            man.add(m);
            return 1;
        }, new LPARAM(0));
        for (HMONITOR m : man) {
            WinUser.MONITORINFOEX tt = new WinUser.MONITORINFOEX();
            DWORDByReference so = new DWORDByReference();
            if (!User32.INSTANCE.GetMonitorInfo(m, tt).booleanValue()) continue;
            if (!Dxva2.INSTANCE.GetNumberOfPhysicalMonitorsFromHMONITOR(m, so).booleanValue()) continue;
            int n = so.getValue().intValue();
            PHYSICAL_MONITOR[] ds = new PHYSICAL_MONITOR[n];
            if (n == 0 || !Dxva2.INSTANCE.GetPhysicalMonitorsFromHMONITOR(m, n, ds).booleanValue()) continue;
            try {
                for (int i = 0; i < n; i++) viec.accept(ma(Native.toString(tt.szDevice), i), ds[i].hPhysicalMonitor);
            } finally {
                Dxva2.INSTANCE.DestroyPhysicalMonitors(n, ds);
            }
        }
    }

    private static String ma(String cong, int thu) {
        WinHeThong.ManHinhWin d = new WinHeThong.ManHinhWin();
        return WinHeThong.User32.GOI.EnumDisplayDevices(cong, thu, d, LAY_MA_THIET_BI) ? maTuDuong(Native.toString(d.ma)) : cong + "/" + thu;
    }

    /** Đường thiết bị dạng ?#DISPLAY#HGC2400#5&339f2063&0&UID4352#{...}: lấy hai phần sau DISPLAY. */
    static String maTuDuong(String duong) {
        String[] p = duong.split("#");
        return p.length < 3 ? duong : p[1] + "\\" + p[2];
    }

    private static String ten(String ma) {
        try {
            return tenTrongEdid(Advapi32Util.registryGetBinaryValue(WinReg.HKEY_LOCAL_MACHINE, "SYSTEM\\CurrentControlSet\\Enum\\DISPLAY\\" + ma + "\\Device Parameters", "EDID"));
        } catch (RuntimeException e) {
            return "";
        }
    }

    /** Bốn khối 18 byte từ byte 54; khối tên bắt đầu bằng 00 00 00 FC 00. */
    static String tenTrongEdid(byte[] e) {
        for (int i = 54; i + 18 <= Math.min(e.length, 126); i += 18)
            if (e[i] == 0 && e[i + 1] == 0 && (e[i + 3] & 0xff) == 0xfc) return new String(e, i + 5, 13, StandardCharsets.US_ASCII).split("\n")[0].strip();
        return "";
    }
}
